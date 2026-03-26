use axum::{routing::post, Router};
use utoipa::OpenApi;

use crate::common::app_state::AppState;

use super::handlers;

/// OpenAPI documentation for auth endpoints.
#[derive(OpenApi)]
#[openapi(
    paths(
        super::handlers::login_user,
        super::handlers::create_user_auth,
        super::handlers::create_guest_auth,
    ),
    components(schemas(
        crate::domains::auth::dto::auth_dto::AuthUserDto,
        crate::common::jwt::AuthPayload,
        crate::common::jwt::AuthBody,
    )),
    tags(
        (name = "UserAuth", description = "User authentication endpoints"),
        (name = "GuestAuth", description = "Guest authentication endpoints"),
    )
)]
pub struct AuthApiDoc;

/// Creates the auth routes.
pub fn user_auth_routes() -> Router<AppState> {
    Router::new()
        .route("/login", post(handlers::login_user))
        .route("/register", post(handlers::create_user_auth))
        .route("/register-guest", post(handlers::create_guest_auth))
}
