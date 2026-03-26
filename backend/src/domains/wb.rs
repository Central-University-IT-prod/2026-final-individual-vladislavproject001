mod api {
    mod handlers;
    pub mod routes;
}

pub mod dto {
    pub mod wb_dto;
}

pub use api::routes::{WbApiDoc, wb_routes};
