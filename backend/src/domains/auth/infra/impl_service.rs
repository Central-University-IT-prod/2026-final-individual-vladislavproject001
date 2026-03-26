use std::sync::Arc;

use sqlx::PgPool;
use uuid::Uuid;

use crate::{
    common::{
        error::AppError,
        hash_util,
        jwt::{AuthBody, AuthPayload, make_jwt_token},
    },
    domains::auth::{
        domain::{
            model::{CreateUserAuth, CreateUserGuest, UserLoginKind},
            repository::UserAuthRepository,
            service::AuthServiceTrait,
        },
        dto::auth_dto::AuthUserDto,
        infra::impl_repository::UserAuthRepo,
    },
};

/// Service implementation for authentication workflows.
#[derive(Clone)]
pub struct AuthService {
    pool: PgPool,
    repo: Arc<dyn UserAuthRepository + Send + Sync>,
}

#[async_trait::async_trait]
impl AuthServiceTrait for AuthService {
    fn create_service(pool: PgPool) -> Arc<dyn AuthServiceTrait> {
        Arc::new(Self {
            pool,
            repo: Arc::new(UserAuthRepo {}),
        })
    }

    async fn create_user_auth(&self, auth_user: AuthUserDto) -> Result<AuthBody, AppError> {
        let mut tx = self.pool.begin().await?;

        let password_hash =
            hash_util::hash_password(&auth_user.password).map_err(|_| AppError::InternalError)?;

        let user_auth = CreateUserAuth {
            username: auth_user.username,
            password_hash,
        };

        let user_id = self
            .repo
            .create_user(&mut tx, user_auth)
            .await
            .map_err(AppError::DatabaseError)?;

        tx.commit().await?;

        let token = make_jwt_token(&user_id).map_err(|_| AppError::InternalError)?;
        Ok(AuthBody::new(token))
    }

    async fn create_guest_auth(&self) -> Result<AuthBody, AppError> {
        let mut tx = self.pool.begin().await?;

        let guest_auth = CreateUserGuest {
            username: format!("guest_{}", Uuid::new_v4()),
        };

        let guest_id = self
            .repo
            .create_guest(&mut tx, guest_auth)
            .await
            .map_err(AppError::DatabaseError)?;

        tx.commit().await?;

        let token = make_jwt_token(&guest_id).map_err(|_| AppError::InternalError)?;
        Ok(AuthBody::new(token))
    }

    async fn login_user(&self, auth_payload: AuthPayload) -> Result<AuthBody, AppError> {
        if auth_payload.username.is_empty() || auth_payload.password.is_empty() {
            return Err(AppError::MissingCredentials);
        }

        let user = self
            .repo
            .find_by_username(self.pool.clone(), auth_payload.username)
            .await
            .map_err(AppError::DatabaseError)?
            .ok_or(AppError::UserNotFound)?;

        match user {
            UserLoginKind::Auth(user_auth) => {
                if !hash_util::verify_password(&user_auth.password_hash, &auth_payload.password) {
                    return Err(AppError::WrongCredentials);
                }

                let token = make_jwt_token(&user_auth.id).map_err(|_| AppError::InternalError)?;
                Ok(AuthBody::new(token))
            }
            UserLoginKind::Guest(_) => Err(AppError::WrongCredentials),
        }
    }
}
