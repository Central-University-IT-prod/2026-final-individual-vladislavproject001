use async_trait::async_trait;
use sqlx::{PgPool, Postgres, Transaction};

use crate::domains::auth::domain::model::{CreateUserAuth, CreateUserGuest, UserLoginKind};

#[async_trait]
pub trait UserAuthRepository: Send + Sync {
    async fn find_by_username(
        &self,
        pool: PgPool,
        user_name: String,
    ) -> Result<Option<UserLoginKind>, sqlx::Error>;

    /// Returns the id of the created user
    async fn create_user(
        &self,
        tx: &mut Transaction<'_, Postgres>,
        user_auth: CreateUserAuth,
    ) -> Result<String, sqlx::Error>;

    /// Returns the id of the created guest
    async fn create_guest(
        &self,
        tx: &mut Transaction<'_, Postgres>,
        guest_auth: CreateUserGuest,
    ) -> Result<String, sqlx::Error>;
}
