use async_trait::async_trait;
use sqlx::PgPool;

use crate::domains::notification::domain::{
    model::UserFcmToken, repository::NotificationRepository,
};

pub struct NotificationRepo;

#[async_trait]
impl NotificationRepository for NotificationRepo {
    async fn upsert_user_fcm_token(
        &self,
        pool: &PgPool,
        user_id: &str,
        token: &str,
        platform: &str,
    ) -> Result<(), sqlx::Error> {
        sqlx::query(
            r#"
            INSERT INTO user_fcm_tokens (user_id, token, platform, is_active, updated_at, last_seen_at)
            VALUES ($1, $2, $3, true, now(), now())
            ON CONFLICT (token) DO UPDATE
              SET user_id = EXCLUDED.user_id,
                  platform = EXCLUDED.platform,
                  is_active = true,
                  updated_at = now(),
                  last_seen_at = now()
            "#,
        )
        .bind(user_id)
        .bind(token)
        .bind(platform)
        .execute(pool)
        .await?;

        Ok(())
    }

    async fn deactivate_user_fcm_token(
        &self,
        pool: &PgPool,
        user_id: &str,
        token: &str,
    ) -> Result<bool, sqlx::Error> {
        let result = sqlx::query(
            r#"
            UPDATE user_fcm_tokens
            SET is_active = false,
                updated_at = now()
            WHERE user_id = $1
              AND token = $2
              AND is_active = true
            "#,
        )
        .bind(user_id)
        .bind(token)
        .execute(pool)
        .await?;

        Ok(result.rows_affected() > 0)
    }

    async fn deactivate_token_globally(
        &self,
        pool: &PgPool,
        token: &str,
    ) -> Result<(), sqlx::Error> {
        sqlx::query(
            r#"
            UPDATE user_fcm_tokens
            SET is_active = false,
                updated_at = now()
            WHERE token = $1
            "#,
        )
        .bind(token)
        .execute(pool)
        .await?;

        Ok(())
    }

    async fn get_active_tokens_by_user_ids(
        &self,
        pool: &PgPool,
        user_ids: &[String],
    ) -> Result<Vec<String>, sqlx::Error> {
        let rows = sqlx::query_as::<_, UserFcmToken>(
            r#"
            SELECT DISTINCT token
            FROM user_fcm_tokens
            WHERE is_active = true
              AND user_id = ANY($1)
            "#,
        )
        .bind(user_ids)
        .fetch_all(pool)
        .await?;

        Ok(rows.into_iter().map(|row| row.token).collect())
    }

    async fn user_exists(&self, pool: &PgPool, user_id: &str) -> Result<bool, sqlx::Error> {
        sqlx::query_scalar::<_, bool>(
            r#"
            SELECT EXISTS(
                SELECT 1
                FROM users
                WHERE id = $1
            )
            "#,
        )
        .bind(user_id)
        .fetch_one(pool)
        .await
    }
}
