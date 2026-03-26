use async_trait::async_trait;
use serde_json::Value;
use sqlx::PgPool;

use crate::domains::application::domain::{
    model::ApplicationRow,
    repository::ApplicationRepository,
};

/// SQLx implementation of `ApplicationRepository`.
pub struct ApplicationRepo;

#[async_trait]
impl ApplicationRepository for ApplicationRepo {
    async fn create_submitted(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        app_type: &str,
        payload: &Value,
    ) -> Result<ApplicationRow, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            INSERT INTO applications (owner_user_id, app_type, status, payload)
            VALUES ($1, $2, 'SUBMITTED', $3)
            RETURNING id, owner_user_id, app_type, status, created_at, payload
            "#,
        )
        .bind(owner_user_id)
        .bind(app_type)
        .bind(payload)
        .fetch_one(pool)
        .await
    }

    async fn find_by_id_for_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            SELECT id, owner_user_id, app_type, status, created_at, payload
            FROM applications
            WHERE id = $1
              AND owner_user_id = $2
            "#,
        )
        .bind(id)
        .bind(owner_user_id)
        .fetch_optional(pool)
        .await
    }

    async fn list_by_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
    ) -> Result<Vec<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            SELECT id, owner_user_id, app_type, status, created_at, payload
            FROM applications
            WHERE owner_user_id = $1
            ORDER BY created_at DESC
            "#,
        )
        .bind(owner_user_id)
        .fetch_all(pool)
        .await
    }

    async fn list_all(&self, pool: &PgPool) -> Result<Vec<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            SELECT id, owner_user_id, app_type, status, created_at, payload
            FROM applications
            ORDER BY created_at DESC
            "#,
        )
        .fetch_all(pool)
        .await
    }

    async fn find_by_id(
        &self,
        pool: &PgPool,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            SELECT id, owner_user_id, app_type, status, created_at, payload
            FROM applications
            WHERE id = $1
            "#,
        )
        .bind(id)
        .fetch_optional(pool)
        .await
    }

    async fn upsert_submitted_by_id(
        &self,
        pool: &PgPool,
        id: &str,
        owner_user_id: &str,
        app_type: &str,
        payload: &Value,
    ) -> Result<Option<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            INSERT INTO applications (id, owner_user_id, app_type, status, payload)
            VALUES ($1, $2, $3, 'SUBMITTED', $4)
            ON CONFLICT (id) DO UPDATE
            SET app_type = EXCLUDED.app_type,
                payload = EXCLUDED.payload,
                status = CASE
                    WHEN applications.status = 'APPROVED' THEN applications.status
                    ELSE 'SUBMITTED'
                END,
                updated_at = now()
            WHERE applications.owner_user_id = EXCLUDED.owner_user_id
            RETURNING id, owner_user_id, app_type, status, created_at, payload
            "#,
        )
        .bind(id)
        .bind(owner_user_id)
        .bind(app_type)
        .bind(payload)
        .fetch_optional(pool)
        .await
    }

    async fn delete_by_id_for_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        id: &str,
    ) -> Result<bool, sqlx::Error> {
        let result = sqlx::query(
            r#"
            DELETE FROM applications
            WHERE id = $1
              AND owner_user_id = $2
            "#,
        )
        .bind(id)
        .bind(owner_user_id)
        .execute(pool)
        .await?;

        Ok(result.rows_affected() > 0)
    }

    async fn approve_by_id(
        &self,
        pool: &PgPool,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error> {
        sqlx::query_as::<_, ApplicationRow>(
            r#"
            UPDATE applications
            SET status = 'APPROVED',
                updated_at = now()
            WHERE id = $1
            RETURNING id, owner_user_id, app_type, status, created_at, payload
            "#,
        )
        .bind(id)
        .fetch_optional(pool)
        .await
    }
}
