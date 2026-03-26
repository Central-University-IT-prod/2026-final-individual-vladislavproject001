use axum::{routing::get, Router};
use utoipa::{
    openapi::security::{HttpAuthScheme, HttpBuilder, SecurityScheme},
    OpenApi,
};

use crate::{
    common::app_state::AppState,
    domains::application::dto::application_dto::{
        ApplicationDto,
        CreateApplicationRequestDto,
        ListApplicationsResponseDto,
    },
};

use super::handlers::*;

/// OpenAPI documentation for application endpoints.
#[derive(OpenApi)]
#[openapi(
    paths(
        create_application,
        list_user_applications,
        list_all_applications,
        get_application_by_id,
        upsert_submitted_application,
        delete_application,
        confirm_application,
    ),
    components(schemas(
        ApplicationDto,
        CreateApplicationRequestDto,
        ListApplicationsResponseDto,
    )),
    tags(
        (name = "Applications", description = "Application endpoints")
    ),
    security(
        ("bearer_auth" = [])
    ),
    modifiers(&ApplicationApiDoc)
)]
pub struct ApplicationApiDoc;

impl utoipa::Modify for ApplicationApiDoc {
    fn modify(&self, openapi: &mut utoipa::openapi::OpenApi) {
        if let Some(components) = openapi.components.as_mut() {
            components.add_security_scheme(
                "bearer_auth",
                SecurityScheme::Http(
                    HttpBuilder::new()
                        .scheme(HttpAuthScheme::Bearer)
                        .bearer_format("JWT")
                        .description(Some("Input your `<your-jwt>`"))
                        .build(),
                ),
            );
        }
    }
}

/// Creates application routes.
pub fn application_routes() -> Router<AppState> {
    Router::new()
        .route("/", get(list_user_applications).post(create_application))
        .route("/all", get(list_all_applications))
        .route(
            "/{id}",
            get(get_application_by_id)
                .put(upsert_submitted_application)
                .delete(delete_application),
        )
        .route("/{id}/confirm", axum::routing::post(confirm_application))
}
