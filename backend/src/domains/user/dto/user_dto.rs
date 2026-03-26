use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use simple_dto_mapper_derive::DtoFrom;
use utoipa::ToSchema;

use crate::domains::user::domain::model::User;

/// API DTO for user information.
#[derive(Debug, Clone, Serialize, Deserialize, ToSchema, DtoFrom)]
#[dto(from = User)]
pub struct UserDto {
    pub id: String,
    pub username: Option<String>,
    pub created_by: Option<String>,
    #[serde(with = "crate::common::ts_format")]
    pub created_at: DateTime<Utc>,
    pub modified_by: Option<String>,
    #[serde(with = "crate::common::ts_format::option")]
    pub modified_at: Option<DateTime<Utc>>,
}
