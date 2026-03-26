use std::{collections::HashMap, sync::Arc};

use async_trait::async_trait;
use chrono::SecondsFormat;
use sqlx::PgPool;

use crate::{
    common::error::AppError,
    domains::{
        application::{
            domain::{
                model::ApplicationRow,
                repository::ApplicationRepository,
                service::ApplicationServiceTrait,
            },
            dto::application_dto::*,
            infra::impl_repository::ApplicationRepo,
        },
        notification::{
            dto::notification_dto::SendNotificationDto,
            NotificationServiceTrait,
        },
    },
};

/// Service implementation for application workflows.
#[derive(Clone)]
pub struct ApplicationService {
    pool: PgPool,
    repo: Arc<dyn ApplicationRepository + Send + Sync>,
    notification_service: Arc<dyn NotificationServiceTrait>,
}

#[async_trait]
impl ApplicationServiceTrait for ApplicationService {
    fn create_service(
        pool: PgPool,
        notification_service: Arc<dyn NotificationServiceTrait>,
    ) -> Arc<dyn ApplicationServiceTrait> {
        Arc::new(Self {
            pool,
            repo: Arc::new(ApplicationRepo {}),
            notification_service,
        })
    }

    async fn create_application(
        &self,
        owner_user_id: &str,
        request: CreateApplicationRequestDto,
    ) -> Result<ApplicationDto, AppError> {
        if payload_application_type(&request.payload) != &request.app_type {
            return Err(AppError::ValidationError(
                "payload.applicationType must match type".to_string(),
            ));
        }

        let payload_json =
            serde_json::to_value(request.payload).map_err(|_| AppError::InternalError)?;

        let row = self
            .repo
            .create_submitted(
                &self.pool,
                owner_user_id,
                app_type_to_db(&request.app_type),
                &payload_json,
            )
            .await
            .map_err(AppError::DatabaseError)?;

        row_to_dto(row)
    }

    async fn get_by_id(&self, owner_user_id: &str, id: &str) -> Result<ApplicationDto, AppError> {
        let row = self
            .repo
            .find_by_id_for_owner(&self.pool, owner_user_id, id)
            .await
            .map_err(AppError::DatabaseError)?
            .ok_or_else(|| AppError::NotFound("Application not found".to_string()))?;

        row_to_dto(row)
    }

    async fn list_by_owner(
        &self,
        owner_user_id: &str,
    ) -> Result<ListApplicationsResponseDto, AppError> {
        let rows = self
            .repo
            .list_by_owner(&self.pool, owner_user_id)
            .await
            .map_err(AppError::DatabaseError)?;

        let items = rows
            .into_iter()
            .map(row_to_dto)
            .collect::<Result<Vec<_>, _>>()?;

        Ok(ListApplicationsResponseDto { items })
    }

    async fn list_all(&self) -> Result<ListApplicationsResponseDto, AppError> {
        let rows = self
            .repo
            .list_all(&self.pool)
            .await
            .map_err(AppError::DatabaseError)?;

        let items = rows
            .into_iter()
            .map(row_to_dto)
            .collect::<Result<Vec<_>, _>>()?;

        Ok(ListApplicationsResponseDto { items })
    }

    async fn upsert_submitted_by_id(
        &self,
        owner_user_id: &str,
        id: &str,
        request: CreateApplicationRequestDto,
    ) -> Result<ApplicationDto, AppError> {
        if payload_application_type(&request.payload) != &request.app_type {
            return Err(AppError::ValidationError(
                "payload.applicationType must match type".to_string(),
            ));
        }

        if let Some(existing) = self
            .repo
            .find_by_id(&self.pool, id)
            .await
            .map_err(AppError::DatabaseError)?
            && existing.owner_user_id != owner_user_id
        {
            return Err(AppError::Forbidden(
                "Application id belongs to another user".to_string(),
            ));
        }

        let payload_json =
            serde_json::to_value(request.payload).map_err(|_| AppError::InternalError)?;

        let row = self
            .repo
            .upsert_submitted_by_id(
                &self.pool,
                id,
                owner_user_id,
                app_type_to_db(&request.app_type),
                &payload_json,
            )
            .await
            .map_err(AppError::DatabaseError)?
            .ok_or_else(|| {
                AppError::Forbidden("Application id belongs to another user".to_string())
            })?;

        row_to_dto(row)
    }

    async fn delete_application(&self, owner_user_id: &str, id: &str) -> Result<(), AppError> {
        let deleted = self
            .repo
            .delete_by_id_for_owner(&self.pool, owner_user_id, id)
            .await
            .map_err(AppError::DatabaseError)?;

        if !deleted {
            return Err(AppError::NotFound("Application not found".to_string()));
        }

        Ok(())
    }

    async fn confirm_application(
        &self,
        _actor_user_id: &str,
        id: &str,
    ) -> Result<ApplicationDto, AppError> {
        let row = self
            .repo
            .approve_by_id(&self.pool, id)
            .await
            .map_err(AppError::DatabaseError)?
            .ok_or_else(|| AppError::NotFound("Application not found".to_string()))?;

        self.notification_service
            .send_system_notification(
                SendNotificationDto {
                    title: "Application approved".to_string(),
                    body: "Your application has been approved".to_string(),
                    target_user_ids: vec![row.owner_user_id.clone()],
                    data: Some(HashMap::from([
                        ("applicationId".to_string(), row.id.clone()),
                        ("status".to_string(), "APPROVED".to_string()),
                    ])),
                },
            )
            .await?;

        row_to_dto(row)
    }
}

fn row_to_dto(row: ApplicationRow) -> Result<ApplicationDto, AppError> {
    let payload = serde_json::from_value::<ApplicationPayloadDto>(row.payload)
        .map_err(|_| AppError::InternalError)?;

    Ok(ApplicationDto {
        id: row.id,
        app_type: app_type_from_db(&row.app_type)?,
        status: status_from_db(&row.status)?,
        created_at: row.created_at.to_rfc3339_opts(SecondsFormat::Secs, true),
        payload,
    })
}

fn payload_application_type(payload: &ApplicationPayloadDto) -> &ApplicationTypeDto {
    match payload {
        ApplicationPayloadDto::ConsumerCreditPayload {
            application_type, ..
        }
        | ApplicationPayloadDto::CreditCardPayload {
            application_type, ..
        }
        | ApplicationPayloadDto::MortgagePayload {
            application_type, ..
        }
        | ApplicationPayloadDto::AutoLoanPayload {
            application_type, ..
        } => application_type,
    }
}

fn app_type_to_db(value: &ApplicationTypeDto) -> &'static str {
    match value {
        ApplicationTypeDto::ConsumerCredit => "CONSUMER_CREDIT",
        ApplicationTypeDto::CreditCard => "CREDIT_CARD",
        ApplicationTypeDto::Mortgage => "MORTGAGE",
        ApplicationTypeDto::AutoLoan => "AUTO_LOAN",
    }
}

fn app_type_from_db(value: &str) -> Result<ApplicationTypeDto, AppError> {
    match value {
        "CONSUMER_CREDIT" => Ok(ApplicationTypeDto::ConsumerCredit),
        "CREDIT_CARD" => Ok(ApplicationTypeDto::CreditCard),
        "MORTGAGE" => Ok(ApplicationTypeDto::Mortgage),
        "AUTO_LOAN" => Ok(ApplicationTypeDto::AutoLoan),
        _ => Err(AppError::InternalError),
    }
}

fn status_from_db(value: &str) -> Result<ApplicationStatusDto, AppError> {
    match value {
        "SUBMITTED" => Ok(ApplicationStatusDto::Submitted),
        "APPROVED" => Ok(ApplicationStatusDto::Approved),
        _ => Err(AppError::InternalError),
    }
}
