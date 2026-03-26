use axum::{
    Json,
    extract::{Extension, State},
    response::IntoResponse,
};
use validator::Validate;

use crate::{
    common::{app_state::AppState, dto::RestApiResponse, error::AppError, jwt::Claims},
    domains::notification::dto::notification_dto::{
        RegisterFcmTokenDto, RemoveFcmTokenDto, SendNotificationDto,
    },
};

#[utoipa::path(
    post,
    path = "/notification/fcm/token",
    request_body = RegisterFcmTokenDto,
    responses((status = 200, description = "Store or refresh user FCM token")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Notifications"
)]
pub async fn register_fcm_token(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Json(payload): Json<RegisterFcmTokenDto>,
) -> Result<impl IntoResponse, AppError> {
    payload
        .validate()
        .map_err(|e| AppError::ValidationError(format!("Invalid input: {e}")))?;

    let result = state
        .notification_service
        .register_fcm_token(&claims.sub, payload)
        .await?;

    Ok(RestApiResponse::success(result))
}

#[utoipa::path(
    delete,
    path = "/notification/fcm/token",
    request_body = RemoveFcmTokenDto,
    responses((status = 200, description = "Deactivate user FCM token")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Notifications"
)]
pub async fn remove_fcm_token(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Json(payload): Json<RemoveFcmTokenDto>,
) -> Result<impl IntoResponse, AppError> {
    payload
        .validate()
        .map_err(|e| AppError::ValidationError(format!("Invalid input: {e}")))?;

    let result = state
        .notification_service
        .remove_fcm_token(&claims.sub, payload)
        .await?;

    Ok(RestApiResponse::success(result))
}

#[utoipa::path(
    post,
    path = "/notification/fcm/send",
    request_body = SendNotificationDto,
    responses((status = 200, description = "Send notification through Firebase Cloud Messaging")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Notifications"
)]
pub async fn send_fcm_notification(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Json(payload): Json<SendNotificationDto>,
) -> Result<impl IntoResponse, AppError> {
    payload
        .validate()
        .map_err(|e| AppError::ValidationError(format!("Invalid input: {e}")))?;

    let result = state
        .notification_service
        .send_notification(&claims.sub, payload)
        .await?;

    Ok(RestApiResponse::success(result))
}
