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
    pub mod application_dto;
}

mod infra {
    mod impl_repository;
    pub mod impl_service;
}

pub use api::routes::{ApplicationApiDoc, application_routes};
pub use domain::service::ApplicationServiceTrait;
pub use infra::impl_service::ApplicationService;
