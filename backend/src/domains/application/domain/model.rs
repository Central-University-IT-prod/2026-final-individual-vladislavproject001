use chrono::{DateTime, Utc};
use serde_json::Value;
use sqlx::FromRow;

#[derive(Debug, Clone, FromRow)]
pub struct ApplicationRow {
    pub id: String,
    pub owner_user_id: String,
    pub app_type: String,
    pub status: String,
    pub created_at: DateTime<Utc>,
    pub payload: Value,
}
