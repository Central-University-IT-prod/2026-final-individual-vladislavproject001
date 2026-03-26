use axum::{
    extract::State,
    response::IntoResponse,
    Json,
};
use validator::Validate;

use crate::{
    common::{
        app_state::AppState,
        dto::RestApiResponse,
        error::AppError,
        jwt::{AuthBody, AuthPayload},
    },
    domains::auth::dto::auth_dto::AuthUserDto,
};

/// Registers a new authenticated user.
#[utoipa::path(
    post,
    path = "/auth/register",
    request_body = AuthUserDto,
    responses((status = 200, description = "Create user authentication", body = AuthBody)),
    tag = "UserAuth"
)]
pub async fn create_user_auth(
    State(state): State<AppState>,
    Json(auth_user): Json<AuthUserDto>,
) -> Result<impl IntoResponse, AppError> {
    auth_user
        .validate()
        .map_err(|err| AppError::ValidationError(format!("Invalid input: {err}")))?;

    let auth_body = state.auth_service.create_user_auth(auth_user).await?;
    Ok(RestApiResponse::success(auth_body))
}

/// Authenticates an existing user.
#[utoipa::path(
    post,
    path = "/auth/login",
    request_body = AuthPayload,
    responses((status = 200, description = "Login user", body = AuthBody)),
    tag = "UserAuth"
)]
pub async fn login_user(
    State(state): State<AppState>,
    Json(payload): Json<AuthPayload>,
) -> Result<impl IntoResponse, AppError> {
    let auth_body = state.auth_service.login_user(payload).await?;
    Ok(RestApiResponse::success(auth_body))
}

/// Registers a guest account.
#[utoipa::path(
    post,
    path = "/auth/register-guest",
    responses((status = 200, description = "Create guest authentication", body = AuthBody)),
    tag = "GuestAuth"
)]
pub async fn create_guest_auth(
    State(state): State<AppState>,
) -> Result<impl IntoResponse, AppError> {
    let auth_body = state.auth_service.create_guest_auth().await?;
    Ok(RestApiResponse::success(auth_body))
}
