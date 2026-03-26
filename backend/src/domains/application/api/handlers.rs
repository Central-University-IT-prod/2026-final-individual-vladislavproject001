use axum::{
    extract::{Path, State},
    response::IntoResponse,
    Extension, Json,
};

use crate::{
    common::{
        app_state::AppState,
        dto::RestApiResponse,
        error::AppError,
        jwt::Claims,
    },
    domains::application::dto::application_dto::CreateApplicationRequestDto,
};

/// Creates a new submitted application.
#[utoipa::path(
    post,
    path = "/application",
    request_body = CreateApplicationRequestDto,
    responses((status = 200, description = "Create submitted application")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn create_application(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Json(payload): Json<CreateApplicationRequestDto>,
) -> Result<impl IntoResponse, AppError> {
    let response = state
        .application_service
        .create_application(&claims.sub, payload)
        .await?;
    Ok(RestApiResponse::success(response))
}

/// Lists current user applications.
#[utoipa::path(
    get,
    path = "/application",
    responses((status = 200, description = "List user applications")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn list_user_applications(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
) -> Result<impl IntoResponse, AppError> {
    let response = state.application_service.list_by_owner(&claims.sub).await?;
    Ok(RestApiResponse::success(response))
}

/// Lists applications for all users.
#[utoipa::path(
    get,
    path = "/applications/all",
    responses((status = 200, description = "List all applications")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn list_all_applications(State(state): State<AppState>) -> Result<impl IntoResponse, AppError> {
    let response = state.application_service.list_all().await?;
    Ok(RestApiResponse::success(response))
}

/// Returns application by id.
#[utoipa::path(
    get,
    path = "/application/{id}",
    responses((status = 200, description = "Get application by id")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn get_application_by_id(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Path(id): Path<String>,
) -> Result<impl IntoResponse, AppError> {
    let response = state
        .application_service
        .get_by_id(&claims.sub, &id)
        .await?;
    Ok(RestApiResponse::success(response))
}

/// Upserts a submitted application by id.
#[utoipa::path(
    put,
    path = "/applications/{id}",
    request_body = CreateApplicationRequestDto,
    responses((status = 200, description = "Upsert submitted application by client id")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn upsert_submitted_application(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Path(id): Path<String>,
    Json(payload): Json<CreateApplicationRequestDto>,
) -> Result<impl IntoResponse, AppError> {
    let response = state
        .application_service
        .upsert_submitted_by_id(&claims.sub, &id, payload)
        .await?;
    Ok(RestApiResponse::success(response))
}

/// Deletes application by id for current user.
#[utoipa::path(
    delete,
    path = "/application/{id}",
    responses((status = 200, description = "Delete application")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn delete_application(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Path(id): Path<String>,
) -> Result<impl IntoResponse, AppError> {
    state
        .application_service
        .delete_application(&claims.sub, &id)
        .await?;
    Ok(RestApiResponse::success(()))
}

/// Approves an application.
#[utoipa::path(
    post,
    path = "/application/{id}/confirm",
    responses((status = 200, description = "Confirm and approve application")),
    security(
        ("bearer_auth" = [])
    ),
    tag = "Applications"
)]
pub async fn confirm_application(
    State(state): State<AppState>,
    Extension(claims): Extension<Claims>,
    Path(id): Path<String>,
) -> Result<impl IntoResponse, AppError> {
    let response = state
        .application_service
        .confirm_application(&claims.sub, &id)
        .await?;

    Ok(RestApiResponse::success(response))
}
