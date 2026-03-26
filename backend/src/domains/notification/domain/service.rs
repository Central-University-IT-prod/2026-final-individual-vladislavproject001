use std::sync::Arc;

use async_trait::async_trait;
use sqlx::PgPool;

use crate::{common::error::AppError, domains::notification::dto::notification_dto::*};

#[async_trait]
pub trait NotificationServiceTrait: Send + Sync {
    fn create_service(
        pool: PgPool,
        config: crate::common::config::Config,
    ) -> Arc<dyn NotificationServiceTrait>
    where
        Self: Sized;

    async fn register_fcm_token(
        &self,
        user_id: &str,
        input: RegisterFcmTokenDto,
    ) -> Result<FcmTokenActionResultDto, AppError>;

    async fn remove_fcm_token(
        &self,
        user_id: &str,
        input: RemoveFcmTokenDto,
    ) -> Result<FcmTokenActionResultDto, AppError>;

    async fn send_notification(
        &self,
        sender_user_id: &str,
        input: SendNotificationDto,
    ) -> Result<SendNotificationResultDto, AppError>;

    async fn send_system_notification(
        &self,
        input: SendNotificationDto,
    ) -> Result<SendNotificationResultDto, AppError>;
}
