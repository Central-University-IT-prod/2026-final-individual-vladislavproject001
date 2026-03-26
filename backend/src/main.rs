use backend::{
    app::create_router,
    common::{
        bootstrap::{build_app_state, setup_tracing, shutdown_signal},
        config::{Config, setup_database},
    },
};
use tracing::info;

/// Main entry point for the application.
/// It sets up the database connection, initializes the server, and starts listening for requests.
/// It also sets up the Swagger UI for API documentation.
///
/// # Errors
/// Returns an error if the database connection fails or if the server fails to start.
/// # Panics
/// Panics if the environment variables are not set correctly or if the server fails to start.
#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error + Send + Sync>> {
    setup_tracing();

    info!("Starting application");
    info!("Loading configuration");
    let config = Config::from_env()?;
    info!("Setting up database");
    let pool = setup_database(&config).await?;
    info!("Building application state");
    let state = build_app_state(pool, config.clone());
    info!("Creating router");
    let app = create_router(state);

    let addr = format!("{}:{}", config.service_host, config.service_port);

    info!("Server running at {addr}");

    let listener = tokio::net::TcpListener::bind(&addr).await?;

    axum::serve(listener, app)
        .with_graceful_shutdown(shutdown_signal())
        .await?;

    Ok(())
}
