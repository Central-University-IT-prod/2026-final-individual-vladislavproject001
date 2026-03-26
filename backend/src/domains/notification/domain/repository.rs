use async_trait::async_trait;
use sqlx::PgPool;

#[async_trait]
pub trait NotificationRepository: Send + Sync {
    async fn upsert_user_fcm_token(
        &self,
        pool: &PgPool,
        user_id: &str,
        token: &str,
        platform: &str,
    ) -> Result<(), sqlx::Error>;

    async fn deactivate_user_fcm_token(
        &self,
        pool: &PgPool,
        user_id: &str,
        token: &str,
    ) -> Result<bool, sqlx::Error>;

    async fn deactivate_token_globally(
        &self,
        pool: &PgPool,
        token: &str,
    ) -> Result<(), sqlx::Error>;

    async fn get_active_tokens_by_user_ids(
        &self,
        pool: &PgPool,
        user_ids: &[String],
    ) -> Result<Vec<String>, sqlx::Error>;

    async fn user_exists(&self, pool: &PgPool, user_id: &str) -> Result<bool, sqlx::Error>;
}
