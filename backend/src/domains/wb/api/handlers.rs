use axum::{
    extract::{Query, State},
    response::IntoResponse,
};

use crate::{
    common::{app_state::AppState, dto::RestApiResponse, error::AppError},
    domains::wb::dto::wb_dto::{WbProductCardDto, WbSearchApiResponseDto, WbSearchQueryDto},
};

#[utoipa::path(
    get,
    path = "/wb/search",
    params(
        ("query" = String, Query, description = "Search phrase for WB catalog"),
        ("limit" = Option<usize>, Query, description = "Maximum number of cards to return (1..=1000)")
    ),
    responses(
        (
            status = 200,
            description = "WB cards fetched successfully",
            body = WbSearchApiResponseDto,
            example = json!({
                "status": 200,
                "message": "success",
                "data": [
                    {
                        "id": 604381440,
                        "name": "Утеплённая зимняя куртка с искусственным мехом",
                        "brand": "СИН Sinsay",
                        "current_price_u": 63400,
                        "basic_price_u": 399900,
                        "placeholder": {
                            "product_url": "https://www.wildberries.ru/catalog/604381440/detail.aspx",
                            "image_url": "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/big/1.webp",
                            "thumb_url": "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/c246x328/1.webp",
                            "fallback_image_url": "https://mns-basket-cdn-02.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
                        }
                    }
                ]
            })
        )
    ),
    security(
        ("bearer_auth" = [])
    ),
    tag = "WB Parser"
)]
pub async fn search_wb_products(
    State(state): State<AppState>,
    Query(params): Query<WbSearchQueryDto>,
) -> Result<impl IntoResponse, AppError> {
    let query = params.query.trim();
    if query.is_empty() {
        return Err(AppError::ValidationError(
            "Query parameter `query` is required".to_string(),
        ));
    }

    let limit = params.limit.unwrap_or(250).clamp(1, 1000);

    let cards = state
        .wb_parser
        .search(query, limit)
        .await
        .map_err(|error| AppError::ExternalServiceError(error.to_string()))?;

    let cards: Vec<WbProductCardDto> = cards.into_iter().map(WbProductCardDto::from).collect();

    Ok(RestApiResponse::success(cards))
}
