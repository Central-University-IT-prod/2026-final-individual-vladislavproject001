use async_trait::async_trait;
use sqlx::PgPool;

use crate::domains::user::domain::{model::User, repository::UserRepository};

/// SQLx implementation of user repository.
pub struct UserRepo;

const FIND_USER_INFO_QUERY: &str = r#"
    SELECT
        id,
        username,
        created_by,
        created_at,
        modified_by,
        modified_at
    FROM users
    WHERE id = $1
    "#;

#[async_trait]
impl UserRepository for UserRepo {
    async fn find_by_id(&self, pool: PgPool, id: String) -> Result<Option<User>, sqlx::Error> {
        let user = sqlx::query_as::<_, User>(FIND_USER_INFO_QUERY)
            .bind(id)
            .fetch_optional(&pool)
            .await?;

        Ok(user)
    }
}
