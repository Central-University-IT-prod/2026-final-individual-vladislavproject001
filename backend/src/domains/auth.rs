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
    pub mod auth_dto;
}

mod infra {
    mod impl_repository;
    pub mod impl_service;
}

pub use api::routes::{AuthApiDoc, user_auth_routes};
pub use domain::service::AuthServiceTrait;
pub use infra::impl_service::AuthService;
