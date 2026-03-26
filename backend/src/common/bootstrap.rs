use std::sync::Arc;

use sqlx::PgPool;
use tracing_subscriber::{layer::SubscriberExt, util::SubscriberInitExt};
use wb_parser::WbParser;

use crate::{
    common::{app_state::AppState, config::Config},
    domains::{
        application::{ApplicationService, ApplicationServiceTrait},
        auth::{AuthService, AuthServiceTrait},
        notification::{NotificationService, NotificationServiceTrait},
        user::{UserService, UserServiceTrait},
    },
};

/// Constructs and wires all application services and returns a configured `AppState`.
pub fn build_app_state(pool: PgPool, config: Config) -> AppState {
    let auth_service: Arc<dyn AuthServiceTrait> = AuthService::create_service(pool.clone());
    let user_service: Arc<dyn UserServiceTrait> = UserService::create_service(pool.clone());
    let notification_service: Arc<dyn NotificationServiceTrait> =
        NotificationService::create_service(pool.clone(), config.clone());
    let application_service: Arc<dyn ApplicationServiceTrait> =
        ApplicationService::create_service(pool.clone(), Arc::clone(&notification_service));

    let wb_accounts = std::env::var("WB_PARSER_ACCOUNTS")
        .ok()
        .and_then(|value| value.parse::<usize>().ok())
        .filter(|value| *value > 0)
        .unwrap_or(3);
    let wb_parser = Arc::new(WbParser::new_generated(wb_accounts));

    AppState::new(
        config,
        auth_service,
        user_service,
        notification_service,
        application_service,
        wb_parser,
    )
}

/// Sets up tracing subscribers for the application.
pub fn setup_tracing() {
    dotenvy::dotenv().ok();

    tracing_subscriber::registry()
        .with(
            tracing_subscriber::EnvFilter::try_from_default_env()
                .unwrap_or_else(|_| "info,sqlx=info,tower_http=info,axum::rejection=trace".into()),
        )
        .with(
            tracing_subscriber::fmt::layer()
                .with_file(true)
                .with_line_number(true)
                .with_thread_ids(true)
                .with_thread_names(true)
                .with_target(true)
                .with_span_events(tracing_subscriber::fmt::format::FmtSpan::CLOSE),
        )
        .init();
}

/// Waits for a shutdown signal (CTRL+C).
pub async fn shutdown_signal() {
    if let Err(error) = tokio::signal::ctrl_c().await {
        tracing::error!(%error, "Failed to install CTRL+C signal handler");
    }
}
