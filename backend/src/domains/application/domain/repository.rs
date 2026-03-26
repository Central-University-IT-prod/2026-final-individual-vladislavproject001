use async_trait::async_trait;
use serde_json::Value;
use sqlx::PgPool;

use crate::domains::application::domain::model::ApplicationRow;

/// Repository contract for application persistence.
#[async_trait]
pub trait ApplicationRepository: Send + Sync {
    /// Inserts a submitted application.
    async fn create_submitted(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        app_type: &str,
        payload: &Value,
    ) -> Result<ApplicationRow, sqlx::Error>;

    /// Finds an application by id and owner.
    async fn find_by_id_for_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error>;

    /// Lists applications for an owner.
    async fn list_by_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
    ) -> Result<Vec<ApplicationRow>, sqlx::Error>;

    /// Lists all applications across all owners.
    async fn list_all(&self, pool: &PgPool) -> Result<Vec<ApplicationRow>, sqlx::Error>;

    /// Finds an application by id.
    async fn find_by_id(
        &self,
        pool: &PgPool,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error>;

    /// Upserts a submitted application by id and owner.
    async fn upsert_submitted_by_id(
        &self,
        pool: &PgPool,
        id: &str,
        owner_user_id: &str,
        app_type: &str,
        payload: &Value,
    ) -> Result<Option<ApplicationRow>, sqlx::Error>;

    /// Deletes an application by id and owner.
    async fn delete_by_id_for_owner(
        &self,
        pool: &PgPool,
        owner_user_id: &str,
        id: &str,
    ) -> Result<bool, sqlx::Error>;

    /// Approves an application by id.
    async fn approve_by_id(
        &self,
        pool: &PgPool,
        id: &str,
    ) -> Result<Option<ApplicationRow>, sqlx::Error>;
}
