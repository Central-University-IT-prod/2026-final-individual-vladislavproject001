use std::{collections::HashSet, sync::Arc};

use async_trait::async_trait;
use chrono::{Duration, Utc};
use jsonwebtoken::{Algorithm, EncodingKey, Header, encode};
use reqwest::Client;
use serde::{Deserialize, Serialize};
use sqlx::PgPool;
use tokio::sync::RwLock;

use crate::{
    common::{config::Config, error::AppError},
    domains::notification::{
        domain::{
            model::CachedAccessToken, repository::NotificationRepository,
            service::NotificationServiceTrait,
        },
        dto::notification_dto::{
            FcmTokenActionResultDto, RegisterFcmTokenDto, RemoveFcmTokenDto, SendNotificationDto,
            SendNotificationFailureDto, SendNotificationResultDto,
        },
        infra::impl_repository::NotificationRepo,
    },
};

const GOOGLE_TOKEN_URL: &str = "https://oauth2.googleapis.com/token";
const FCM_SCOPE: &str = "https://www.googleapis.com/auth/firebase.messaging";

#[derive(Debug, Clone)]
struct FcmCredentials {
    project_id: String,
    client_email: String,
    private_key: String,
}

#[derive(Clone)]
pub struct NotificationService {
    pool: PgPool,
    repo: Arc<dyn NotificationRepository + Send + Sync>,
    http_client: Client,
    fcm_credentials: Option<FcmCredentials>,
    admin_user_ids: HashSet<String>,
    access_token_cache: Arc<RwLock<Option<CachedAccessToken>>>,
}

#[derive(Debug, Serialize)]
struct GoogleServiceAccountClaims {
    iss: String,
    scope: String,
    aud: String,
    exp: usize,
    iat: usize,
}

#[derive(Debug, Deserialize)]
struct GoogleTokenResponse {
    access_token: String,
    expires_in: i64,
}

#[async_trait]
impl NotificationServiceTrait for NotificationService {
    fn create_service(pool: PgPool, config: Config) -> Arc<dyn NotificationServiceTrait> {
        let fcm_credentials = match (
            config.fcm_project_id.clone(),
            config.fcm_client_email.clone(),
            config.fcm_private_key.clone(),
        ) {
            (Some(project_id), Some(client_email), Some(private_key))
                if !project_id.is_empty()
                    && !client_email.is_empty()
                    && !private_key.is_empty() =>
            {
                Some(FcmCredentials {
                    project_id,
                    client_email,
                    private_key,
                })
            }
            _ => None,
        };

        Arc::new(Self {
            pool,
            repo: Arc::new(NotificationRepo {}),
            http_client: Client::new(),
            fcm_credentials,
            admin_user_ids: config.fcm_admin_user_ids.into_iter().collect(),
            access_token_cache: Arc::new(RwLock::new(None)),
        })
    }

    async fn register_fcm_token(
        &self,
        user_id: &str,
        input: RegisterFcmTokenDto,
    ) -> Result<FcmTokenActionResultDto, AppError> {
        let platform = input
            .platform
            .unwrap_or_else(|| "android".to_string())
            .trim()
            .to_ascii_lowercase();

        self.repo
            .upsert_user_fcm_token(&self.pool, user_id, input.token.trim(), &platform)
            .await
            .map_err(AppError::DatabaseError)?;

        Ok(FcmTokenActionResultDto {
            success: true,
            message: "FCM token saved".to_string(),
        })
    }

    async fn remove_fcm_token(
        &self,
        user_id: &str,
        input: RemoveFcmTokenDto,
    ) -> Result<FcmTokenActionResultDto, AppError> {
        let is_removed = self
            .repo
            .deactivate_user_fcm_token(&self.pool, user_id, input.token.trim())
            .await
            .map_err(AppError::DatabaseError)?;

        Ok(FcmTokenActionResultDto {
            success: is_removed,
            message: if is_removed {
                "FCM token deactivated".to_string()
            } else {
                "No active token found".to_string()
            },
        })
    }

    async fn send_notification(
        &self,
        sender_user_id: &str,
        input: SendNotificationDto,
    ) -> Result<SendNotificationResultDto, AppError> {
        self.ensure_sender_can_send(sender_user_id).await?;
        self.dispatch_notification(input).await
    }

    async fn send_system_notification(
        &self,
        input: SendNotificationDto,
    ) -> Result<SendNotificationResultDto, AppError> {
        self.dispatch_notification(input).await
    }
}

impl NotificationService {
    async fn dispatch_notification(
        &self,
        input: SendNotificationDto,
    ) -> Result<SendNotificationResultDto, AppError> {
        let mut target_user_ids = input.target_user_ids;
        target_user_ids.sort();
        target_user_ids.dedup();

        if target_user_ids.is_empty() {
            return Err(AppError::ValidationError(
                "At least one target user is required".to_string(),
            ));
        }

        let fcm_credentials = self.fcm_credentials.as_ref().ok_or_else(|| {
            AppError::ConfigurationError("FCM credentials are not configured".to_string())
        })?;

        let user_tokens = self
            .repo
            .get_active_tokens_by_user_ids(&self.pool, &target_user_ids)
            .await
            .map_err(AppError::DatabaseError)?;

        if user_tokens.is_empty() {
            return Ok(SendNotificationResultDto {
                requested_users: target_user_ids.len(),
                resolved_tokens: 0,
                success_count: 0,
                failure_count: 0,
                failures: vec![],
            });
        }

        let access_token = self.get_google_access_token(fcm_credentials).await?;
        let data = input.data.unwrap_or_default();

        let mut success_count = 0usize;
        let mut failures: Vec<SendNotificationFailureDto> = Vec::new();

        for token in user_tokens.iter() {
            if let Err(err) = self
                .send_single_notification(
                    fcm_credentials,
                    &access_token,
                    token,
                    &input.title,
                    &input.body,
                    &data,
                )
                .await
            {
                if is_unregistered_token_error(&err) {
                    if let Err(db_err) =
                        self.repo.deactivate_token_globally(&self.pool, token).await
                    {
                        tracing::warn!("Failed to deactivate stale FCM token: {db_err}");
                    }
                }

                failures.push(SendNotificationFailureDto {
                    token: token.clone(),
                    error: err,
                });
                continue;
            }

            success_count += 1;
        }

        Ok(SendNotificationResultDto {
            requested_users: target_user_ids.len(),
            resolved_tokens: user_tokens.len(),
            success_count,
            failure_count: failures.len(),
            failures,
        })
    }
    async fn ensure_sender_can_send(&self, sender_user_id: &str) -> Result<(), AppError> {
        let exists = self
            .repo
            .user_exists(&self.pool, sender_user_id)
            .await
            .map_err(AppError::DatabaseError)?;

        if !exists {
            return Err(AppError::UserNotFound);
        }

        if !self.admin_user_ids.contains(sender_user_id) {
            return Err(AppError::Forbidden(
                "User is not allowed to send notifications".to_string(),
            ));
        }

        Ok(())
    }

    async fn get_google_access_token(
        &self,
        fcm_credentials: &FcmCredentials,
    ) -> Result<String, AppError> {
        {
            let cache_guard = self.access_token_cache.read().await;
            if let Some(cache) = cache_guard.as_ref() {
                if cache.expires_at > Utc::now() + Duration::seconds(30) {
                    return Ok(cache.access_token.clone());
                }
            }
        }

        let mut cache_guard = self.access_token_cache.write().await;
        if let Some(cache) = cache_guard.as_ref() {
            if cache.expires_at > Utc::now() + Duration::seconds(30) {
                return Ok(cache.access_token.clone());
            }
        }

        let new_token = self.request_google_access_token(fcm_credentials).await?;
        let token = new_token.access_token.clone();
        *cache_guard = Some(new_token);
        Ok(token)
    }

    async fn request_google_access_token(
        &self,
        fcm_credentials: &FcmCredentials,
    ) -> Result<CachedAccessToken, AppError> {
        let iat = Utc::now().timestamp() as usize;
        let exp = (Utc::now() + Duration::minutes(55)).timestamp() as usize;

        let claims = GoogleServiceAccountClaims {
            iss: fcm_credentials.client_email.clone(),
            scope: FCM_SCOPE.to_string(),
            aud: GOOGLE_TOKEN_URL.to_string(),
            exp,
            iat,
        };

        let header = Header::new(Algorithm::RS256);
        let encoding_key = EncodingKey::from_rsa_pem(fcm_credentials.private_key.as_bytes())
            .map_err(|e| AppError::ConfigurationError(format!("Invalid FCM private key: {e}")))?;

        let jwt = encode(&header, &claims, &encoding_key)
            .map_err(|e| AppError::ConfigurationError(format!("Cannot sign Google JWT: {e}")))?;

        let response = self
            .http_client
            .post(GOOGLE_TOKEN_URL)
            .form(&[
                ("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer"),
                ("assertion", jwt.as_str()),
            ])
            .send()
            .await
            .map_err(|e| {
                AppError::ExternalServiceError(format!("Google OAuth request failed: {e}"))
            })?;

        if !response.status().is_success() {
            let status = response.status();
            let body = response.text().await.unwrap_or_default();
            return Err(AppError::ExternalServiceError(format!(
                "Google OAuth failed with status {status}: {body}"
            )));
        }

        let payload = response.json::<GoogleTokenResponse>().await.map_err(|e| {
            AppError::ExternalServiceError(format!("Invalid Google OAuth response: {e}"))
        })?;

        Ok(CachedAccessToken {
            access_token: payload.access_token,
            expires_at: Utc::now() + Duration::seconds(payload.expires_in.max(30)),
        })
    }

    async fn send_single_notification(
        &self,
        fcm_credentials: &FcmCredentials,
        access_token: &str,
        token: &str,
        title: &str,
        body: &str,
        data: &std::collections::HashMap<String, String>,
    ) -> Result<(), String> {
        let endpoint = format!(
            "https://fcm.googleapis.com/v1/projects/{}/messages:send",
            fcm_credentials.project_id
        );

        let request_body = serde_json::json!({
            "message": {
                "token": token,
                "notification": {
                    "title": title,
                    "body": body
                },
                "data": data
            }
        });

        let response = self
            .http_client
            .post(endpoint)
            .bearer_auth(access_token)
            .json(&request_body)
            .send()
            .await
            .map_err(|e| format!("FCM request failed: {e}"))?;

        if response.status().is_success() {
            return Ok(());
        }

        let status = response.status();
        let body = response.text().await.unwrap_or_default();
        Err(format!("FCM status {status}: {body}"))
    }
}

fn is_unregistered_token_error(error: &str) -> bool {
    let upper = error.to_ascii_uppercase();
    upper.contains("UNREGISTERED")
        || upper.contains("NOT A VALID FCM REGISTRATION TOKEN")
        || upper.contains("REGISTRATION TOKEN IS NOT VALID")
}
