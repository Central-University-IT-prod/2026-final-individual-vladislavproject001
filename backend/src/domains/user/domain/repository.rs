//! This module defines the `UserRepository` trait, which abstracts
//! the database operations related to user entities.

use super::model::User;

use async_trait::async_trait;
use sqlx::PgPool;

#[async_trait]
/// Trait representing repository-level operations for user entities.
/// Provides methods for creating, retrieving, updating, and deleting users in the database.
pub trait UserRepository: Send + Sync {
    /// Finds a user by their unique identifier.
    async fn find_by_id(&self, pool: PgPool, id: String) -> Result<Option<User>, sqlx::Error>;
}
