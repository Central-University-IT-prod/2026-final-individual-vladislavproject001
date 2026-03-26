use std::{env, time::Duration};

use sqlx::{PgPool, postgres::PgPoolOptions};
use tokio::time::sleep;

/// Runtime configuration loaded from environment variables.
#[derive(Clone, Debug)]
pub struct Config {
    pub database_url: String,
    pub database_max_connections: u32,
    pub database_min_connections: u32,
    pub service_host: String,
    pub service_port: String,
    pub assets_public_path: String,
    pub assets_public_url: String,
    pub assets_private_path: String,
    pub assets_private_url: String,
    pub fcm_project_id: Option<String>,
    pub fcm_client_email: Option<String>,
    pub fcm_private_key: Option<String>,
    pub fcm_admin_user_ids: Vec<String>,
}

impl Config {
    /// Builds a `Config` from environment variables.
    pub fn from_env() -> Result<Self, env::VarError> {
        dotenvy::dotenv().ok();

        Ok(Self {
            database_url: env::var("DATABASE_URL")?,
            database_max_connections: env::var("DATABASE_MAX_CONNECTIONS")
                .ok()
                .and_then(|s| s.parse::<u32>().ok())
                .unwrap_or(5),
            database_min_connections: env::var("DATABASE_MIN_CONNECTIONS")
                .ok()
                .and_then(|s| s.parse::<u32>().ok())
                .unwrap_or(1),
            service_host: env::var("SERVICE_HOST")?,
            service_port: env::var("SERVICE_PORT")?,
            assets_public_path: env::var("ASSETS_PUBLIC_PATH")?,
            assets_public_url: env::var("ASSETS_PUBLIC_URL")?,
            assets_private_path: env::var("ASSETS_PRIVATE_PATH")?,
            assets_private_url: env::var("ASSETS_PRIVATE_URL")?,
            fcm_project_id: env::var("FCM_PROJECT_ID")
                .ok()
                .map(|v| v.trim().to_string())
                .filter(|v| !v.is_empty()),
            fcm_client_email: env::var("FCM_CLIENT_EMAIL")
                .ok()
                .map(|v| v.trim().to_string())
                .filter(|v| !v.is_empty()),
            fcm_private_key: env::var("FCM_PRIVATE_KEY")
                .ok()
                .map(|v| v.replace("\\n", "\n"))
                .map(|v| v.trim().to_string())
                .filter(|v| !v.is_empty()),
            fcm_admin_user_ids: env::var("FCM_ADMIN_USER_IDS")
                .unwrap_or_default()
                .split(',')
                .map(str::trim)
                .filter(|v| !v.is_empty())
                .map(ToString::to_string)
                .collect(),
        })
    }
}

/// Initializes the PostgreSQL pool and runs migrations.
pub async fn setup_database(config: &Config) -> Result<PgPool, sqlx::Error> {
    let mut attempts = 0;

    let pool = loop {
        attempts += 1;

        match PgPoolOptions::new()
            .max_connections(config.database_max_connections)
            .min_connections(config.database_min_connections)
            .connect(&config.database_url)
            .await
        {
            Ok(pool) => {
                sqlx::migrate!().run(&pool).await?;
                break pool;
            }
            Err(err) => {
                if attempts >= 3 {
                    return Err(err);
                }

                tracing::warn!(
                    ?err,
                    attempt = attempts,
                    "Postgres not ready yet, retrying in 1 second"
                );
                sleep(Duration::from_secs(1)).await;
            }
        }
    };

    Ok(pool)
}
