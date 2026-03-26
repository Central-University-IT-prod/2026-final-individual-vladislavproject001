use std::sync::Arc;

use async_trait::async_trait;
use sqlx::PgPool;

use crate::{
    common::error::AppError,
    domains::user::{
        domain::{repository::UserRepository, service::UserServiceTrait},
        dto::user_dto::UserDto,
        infra::impl_repository::UserRepo,
    },
};

/// Service implementation for user operations.
#[derive(Clone)]
pub struct UserService {
    pub pool: PgPool,
    pub repo: Arc<dyn UserRepository + Send + Sync>,
}

#[async_trait]
impl UserServiceTrait for UserService {
    fn create_service(pool: PgPool) -> Arc<dyn UserServiceTrait> {
        Arc::new(Self {
            pool,
            repo: Arc::new(UserRepo {}),
        })
    }

    async fn get_user_by_id(&self, id: String) -> Result<UserDto, AppError> {
        let user = self
            .repo
            .find_by_id(self.pool.clone(), id)
            .await
            .map_err(AppError::DatabaseError)?
            .ok_or_else(|| AppError::NotFound("User not found".to_string()))?;

        Ok(UserDto::from(user))
    }
}
