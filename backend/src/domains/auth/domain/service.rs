use std::sync::Arc;

use sqlx::PgPool;

use crate::{
    common::{
        error::AppError,
        jwt::{AuthBody, AuthPayload},
    },
    domains::auth::dto::auth_dto::AuthUserDto,
};

/// Authentication service contract.
#[async_trait::async_trait]
pub trait AuthServiceTrait: Send + Sync {
    /// Creates a new auth service instance.
    fn create_service(pool: PgPool) -> Arc<dyn AuthServiceTrait>
    where
        Self: Sized;

    /// Registers a new user account and returns a JWT.
    async fn create_user_auth(&self, auth_user: AuthUserDto) -> Result<AuthBody, AppError>;

    /// Registers a guest account and returns a JWT.
    async fn create_guest_auth(&self) -> Result<AuthBody, AppError>;

    /// Authenticates a user by credentials and returns a JWT.
    async fn login_user(&self, auth_payload: AuthPayload) -> Result<AuthBody, AppError>;
}
