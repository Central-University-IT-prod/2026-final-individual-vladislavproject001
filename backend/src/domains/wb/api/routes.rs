use axum::{routing::get, Router};
use utoipa::{
    openapi::security::{HttpAuthScheme, HttpBuilder, SecurityScheme},
    OpenApi,
};

use crate::{
    common::app_state::AppState,
    domains::wb::dto::wb_dto::{
        WbCardPlaceholderDto,
        WbProductCardDto,
        WbSearchApiResponseDto,
        WbSearchQueryDto,
    },
};

/// OpenAPI documentation for WB parser endpoints.
#[derive(OpenApi)]
#[openapi(
    paths(
        super::handlers::search_wb_products,
    ),
    components(schemas(
        WbSearchQueryDto,
        WbSearchApiResponseDto,
        WbProductCardDto,
        WbCardPlaceholderDto,
    )),
    tags(
        (name = "WB Parser", description = "Wildberries parsing endpoints")
    ),
    security(
        ("bearer_auth" = [])
    ),
    modifiers(&WbApiDoc)
)]
pub struct WbApiDoc;

impl utoipa::Modify for WbApiDoc {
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

/// Creates WB parser routes.
pub fn wb_routes() -> Router<AppState> {
    Router::new().route("/search", get(super::handlers::search_wb_products))
}
