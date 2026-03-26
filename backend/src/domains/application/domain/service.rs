use std::sync::Arc;

use async_trait::async_trait;
use sqlx::PgPool;

use crate::{
    common::error::AppError,
    domains::{application::dto::application_dto::*, notification::NotificationServiceTrait},
};

/// Application service contract.
#[async_trait]
pub trait ApplicationServiceTrait: Send + Sync {
    /// Creates a new application service instance.
    fn create_service(
        pool: PgPool,
        notification_service: Arc<dyn NotificationServiceTrait>,
    ) -> Arc<dyn ApplicationServiceTrait>
    where
        Self: Sized;

    /// Creates a submitted application.
    async fn create_application(
        &self,
        owner_user_id: &str,
        request: CreateApplicationRequestDto,
    ) -> Result<ApplicationDto, AppError>;

    /// Gets an application by id for a specific owner.
    async fn get_by_id(&self, owner_user_id: &str, id: &str) -> Result<ApplicationDto, AppError>;

    /// Lists all applications for an owner.
    async fn list_by_owner(
        &self,
        owner_user_id: &str,
    ) -> Result<ListApplicationsResponseDto, AppError>;

    /// Lists applications across all users.
    async fn list_all(&self) -> Result<ListApplicationsResponseDto, AppError>;

    /// Upserts a submitted application by client-provided id.
    async fn upsert_submitted_by_id(
        &self,
        owner_user_id: &str,
        id: &str,
        request: CreateApplicationRequestDto,
    ) -> Result<ApplicationDto, AppError>;

    /// Deletes an application owned by the user.
    async fn delete_application(&self, owner_user_id: &str, id: &str) -> Result<(), AppError>;

    /// Approves an application.
    async fn confirm_application(
        &self,
        actor_user_id: &str,
        id: &str,
    ) -> Result<ApplicationDto, AppError>;
}
