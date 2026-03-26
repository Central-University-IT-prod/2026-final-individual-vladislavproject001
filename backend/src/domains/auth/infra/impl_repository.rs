use async_trait::async_trait;
use sqlx::{PgPool, Postgres, Transaction};

use crate::domains::auth::domain::{
    model::{CreateUserAuth, CreateUserGuest, UserAuth, UserGuest, UserLoginKind, UserRow},
    repository::UserAuthRepository,
};

/// SQLx implementation of `UserAuthRepository`.
pub struct UserAuthRepo;

#[async_trait]
impl UserAuthRepository for UserAuthRepo {
    async fn find_by_username(
        &self,
        pool: PgPool,
        username: String,
    ) -> Result<Option<UserLoginKind>, sqlx::Error> {
        let row = sqlx::query_as::<_, UserRow>(
            r#"
            SELECT
              id,
              username,
              name,
              is_guest,
              password_hash
            FROM users
            WHERE username = $1
            "#,
        )
        .bind(username)
        .fetch_optional(&pool)
        .await?;

        let Some(row) = row else {
            return Ok(None);
        };

        if row.is_guest {
            return Ok(Some(UserLoginKind::Guest(UserGuest {
                id: row.id,
                username: row.username,
            })));
        }

        let Some(password_hash) = row.password_hash else {
            return Err(sqlx::Error::Protocol(
                "password_hash must exist for non-guest users".to_string(),
            ));
        };

        Ok(Some(UserLoginKind::Auth(UserAuth {
            id: row.id,
            username: row.username,
            password_hash,
        })))
    }

    async fn create_user(
        &self,
        tx: &mut Transaction<'_, Postgres>,
        user_auth: CreateUserAuth,
    ) -> Result<String, sqlx::Error> {
        let row: (String,) = sqlx::query_as(
            r#"
            INSERT INTO users (username, is_guest, password_hash)
            VALUES ($1, false, $2)
            RETURNING id
            "#,
        )
        .bind(&user_auth.username)
        .bind(&user_auth.password_hash)
        .fetch_one(&mut **tx)
        .await?;

        Ok(row.0)
    }

    async fn create_guest(
        &self,
        tx: &mut Transaction<'_, Postgres>,
        guest_auth: CreateUserGuest,
    ) -> Result<String, sqlx::Error> {
        let row: (String,) = sqlx::query_as(
            r#"
            INSERT INTO users (username, is_guest, password_hash)
            VALUES ($1, true, NULL)
            RETURNING id
            "#,
        )
        .bind(&guest_auth.username)
        .fetch_one(&mut **tx)
        .await?;

        Ok(row.0)
    }
}
