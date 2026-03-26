use axum::{routing::get, Router};
use utoipa::{
    openapi::security::{HttpAuthScheme, HttpBuilder, SecurityScheme},
    OpenApi,
};

use crate::{common::app_state::AppState, domains::user::dto::user_dto::UserDto};

use super::handlers::*;

/// OpenAPI documentation for user endpoints.
#[derive(OpenApi)]
#[openapi(
    paths(
        get_user_by_id,
    ),
    components(schemas(UserDto)),
    tags(
        (name = "Users", description = "User management endpoints")
    ),
    security(
        ("bearer_auth" = [])
    ),
    modifiers(&UserApiDoc)
)]
pub struct UserApiDoc;

impl utoipa::Modify for UserApiDoc {
    fn modify(&self, openapi: &mut utoipa::openapi::OpenApi) {
        if let Some(components) = openapi.components.as_mut() {
            components.add_security_scheme(
                "bearer_auth",
                SecurityScheme::Http(
                    HttpBuilder::new()
                        .scheme(HttpAuthScheme::Bearer)
                        .bearer_format("JWT")
                        .description(Some("Input `<your-jwt>`"))
                        .build(),
                ),
            );
        }
    }
}

/// Creates user routes.
pub fn user_routes() -> Router<AppState> {
    Router::new().route("/{id}", get(get_user_by_id))
}
