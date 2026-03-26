use std::sync::Arc;

use async_trait::async_trait;
use sqlx::PgPool;

use crate::{common::error::AppError, domains::user::dto::user_dto::UserDto};

/// User service contract.
#[async_trait]
pub trait UserServiceTrait: Send + Sync {
    /// Creates a new user service instance.
    fn create_service(pool: PgPool) -> Arc<dyn UserServiceTrait>
    where
        Self: Sized;

    /// Retrieves a user by unique identifier.
    async fn get_user_by_id(&self, id: String) -> Result<UserDto, AppError>;
}
