use std::collections::HashMap;

use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use validator::Validate;

#[derive(Debug, Clone, Serialize, Deserialize, Validate, ToSchema)]
pub struct RegisterFcmTokenDto {
    #[validate(length(min = 16, max = 4096))]
    pub token: String,
    #[validate(length(min = 2, max = 32))]
    pub platform: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, Validate, ToSchema)]
pub struct RemoveFcmTokenDto {
    #[validate(length(min = 16, max = 4096))]
    pub token: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct FcmTokenActionResultDto {
    pub success: bool,
    pub message: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, Validate, ToSchema)]
pub struct SendNotificationDto {
    #[validate(length(min = 1, max = 120))]
    pub title: String,
    #[validate(length(min = 1, max = 1000))]
    pub body: String,
    #[validate(length(min = 1))]
    pub target_user_ids: Vec<String>,
    pub data: Option<HashMap<String, String>>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct SendNotificationFailureDto {
    pub token: String,
    pub error: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct SendNotificationResultDto {
    pub requested_users: usize,
    pub resolved_tokens: usize,
    pub success_count: usize,
    pub failure_count: usize,
    pub failures: Vec<SendNotificationFailureDto>,
}
