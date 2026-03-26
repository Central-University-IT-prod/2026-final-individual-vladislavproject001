use axum::{routing::post, Router};
use utoipa::{
    openapi::security::{HttpAuthScheme, HttpBuilder, SecurityScheme},
    OpenApi,
};

use crate::{
    common::app_state::AppState,
    domains::notification::dto::notification_dto::{
        FcmTokenActionResultDto,
        RegisterFcmTokenDto,
        RemoveFcmTokenDto,
        SendNotificationDto,
        SendNotificationFailureDto,
        SendNotificationResultDto,
    },
};

use super::handlers::*;

/// OpenAPI documentation for notification endpoints.
#[derive(OpenApi)]
#[openapi(
    paths(
        register_fcm_token,
        remove_fcm_token,
        send_fcm_notification,
    ),
    components(schemas(
        RegisterFcmTokenDto,
        RemoveFcmTokenDto,
        SendNotificationDto,
        FcmTokenActionResultDto,
        SendNotificationFailureDto,
        SendNotificationResultDto,
    )),
    tags(
        (name = "Notifications", description = "Push notification endpoints")
    ),
    security(
        ("bearer_auth" = [])
    ),
    modifiers(&NotificationApiDoc)
)]
pub struct NotificationApiDoc;

impl utoipa::Modify for NotificationApiDoc {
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

/// Creates notification routes.
pub fn notification_routes() -> Router<AppState> {
    Router::new()
        .route(
            "/fcm/token",
            post(register_fcm_token).delete(remove_fcm_token),
        )
        .route("/fcm/send", post(send_fcm_notification))
}
