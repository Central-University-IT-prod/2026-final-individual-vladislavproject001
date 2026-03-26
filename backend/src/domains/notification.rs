mod api {
    mod handlers;
    pub mod routes;
}

mod domain {
    pub mod model;
    pub mod repository;
    pub mod service;
}

pub mod dto {
    pub mod notification_dto;
}

mod infra {
    mod impl_repository;
    pub mod impl_service;
}

pub use api::routes::{NotificationApiDoc, notification_routes};
pub use domain::service::NotificationServiceTrait;
pub use infra::impl_service::NotificationService;
