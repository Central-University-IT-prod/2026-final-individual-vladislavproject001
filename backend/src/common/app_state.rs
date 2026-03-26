use std::sync::Arc;

use wb_parser::WbParser;

use crate::domains::{
    application::ApplicationServiceTrait,
    auth::AuthServiceTrait,
    notification::NotificationServiceTrait,
    user::UserServiceTrait,
};

use super::config::Config;

/// Shared application state injected into request handlers.
#[derive(Clone)]
pub struct AppState {
    /// Global application configuration.
    pub config: Config,
    /// Service handling authentication logic.
    pub auth_service: Arc<dyn AuthServiceTrait>,
    /// Service handling user logic.
    pub user_service: Arc<dyn UserServiceTrait>,
    /// Service handling push notifications.
    pub notification_service: Arc<dyn NotificationServiceTrait>,
    /// Service handling loan applications.
    pub application_service: Arc<dyn ApplicationServiceTrait>,
    /// Service handling WB product parsing.
    pub wb_parser: Arc<WbParser>,
}

impl AppState {
    /// Creates a new `AppState` with all runtime dependencies.
    pub fn new(
        config: Config,
        auth_service: Arc<dyn AuthServiceTrait>,
        user_service: Arc<dyn UserServiceTrait>,
        notification_service: Arc<dyn NotificationServiceTrait>,
        application_service: Arc<dyn ApplicationServiceTrait>,
        wb_parser: Arc<WbParser>,
    ) -> Self {
        Self {
            config,
            auth_service,
            user_service,
            notification_service,
            application_service,
            wb_parser,
        }
    }
}
