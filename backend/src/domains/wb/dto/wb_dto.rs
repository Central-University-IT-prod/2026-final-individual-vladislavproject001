use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use wb_parser::model::{WbProduct, WbSize};

#[derive(Debug, Deserialize, ToSchema)]
pub struct WbSearchQueryDto {
    #[schema(example = "куртка")]
    pub query: String,
    #[schema(example = 25, minimum = 1, maximum = 1000)]
    pub limit: Option<usize>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct WbSearchApiResponseDto {
    #[schema(example = 200)]
    pub status: u16,
    #[schema(example = "success")]
    pub message: String,
    pub data: Option<Vec<WbProductCardDto>>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct WbProductCardDto {
    #[schema(example = 604381440)]
    pub id: u64,
    #[schema(example = "Утеплённая зимняя куртка с искусственным мехом")]
    pub name: String,
    #[schema(example = "СИН Sinsay")]
    pub brand: String,
    #[schema(example = 63400)]
    pub current_price_u: Option<u64>,
    #[schema(example = 399900)]
    pub basic_price_u: Option<u64>,
    pub placeholder: WbCardPlaceholderDto,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct WbCardPlaceholderDto {
    #[schema(example = "https://www.wildberries.ru/catalog/604381440/detail.aspx")]
    pub product_url: String,
    #[schema(
        example = "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
    )]
    pub image_url: String,
    #[schema(
        example = "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/c246x328/1.webp"
    )]
    pub thumb_url: String,
    #[schema(
        example = "https://mns-basket-cdn-02.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
    )]
    pub fallback_image_url: String,
}

impl From<WbProduct> for WbProductCardDto {
    fn from(product: WbProduct) -> Self {
        let (current_price_u, basic_price_u) = extract_price_summary_from_sizes(&product.sizes);

        Self {
            id: product.id,
            name: product.name,
            brand: product.brand,
            current_price_u,
            basic_price_u,
            placeholder: build_placeholder(product.id),
        }
    }
}

fn extract_price_summary_from_sizes(sizes: &[WbSize]) -> (Option<u64>, Option<u64>) {
    let mut min_product_price: Option<u64> = None;
    let mut min_basic_price: Option<u64> = None;

    for size in sizes {
        if let Some(price) = &size.price {
            min_product_price = Some(match min_product_price {
                Some(current) => current.min(price.product),
                None => price.product,
            });
            min_basic_price = Some(match min_basic_price {
                Some(current) => current.min(price.basic),
                None => price.basic,
            });
        }
    }

    (min_product_price, min_basic_price)
}

fn build_placeholder(id: u64) -> WbCardPlaceholderDto {
    let primary_shard = wb_geo_basket_cdn_shard(id);
    let fallback_shard = if primary_shard == 2 { 5 } else { 2 };

    WbCardPlaceholderDto {
        product_url: format!("https://www.wildberries.ru/catalog/{id}/detail.aspx"),
        image_url: wb_geo_basket_image_url(id, primary_shard, "big", 1, "webp"),
        thumb_url: wb_geo_basket_image_url(id, primary_shard, "c246x328", 1, "webp"),
        fallback_image_url: wb_geo_basket_image_url(id, fallback_shard, "big", 1, "webp"),
    }
}

fn wb_geo_basket_cdn_shard(nm_id: u64) -> u8 {
    // Working shards observed in production are 02..06.
    2 + (nm_id % 5) as u8
}

fn wb_geo_basket_image_url(nm_id: u64, shard: u8, size: &str, number: u8, format: &str) -> String {
    let vol = nm_id / 100_000;
    let part = nm_id / 1_000;
    format!(
        "https://mns-basket-cdn-{shard:02}.geobasket.net/vol{vol}/part{part}/{nm_id}/images/{size}/{number}.{format}"
    )
}

#[cfg(test)]
mod tests {
    use super::{build_placeholder, wb_geo_basket_cdn_shard, wb_geo_basket_image_url};

    #[test]
    fn wb_geo_shard_is_in_supported_range() {
        assert!((2..=6).contains(&wb_geo_basket_cdn_shard(1)));
        assert!((2..=6).contains(&wb_geo_basket_cdn_shard(604381440)));
        assert!((2..=6).contains(&wb_geo_basket_cdn_shard(766684662)));
    }

    #[test]
    fn wb_geo_basket_image_url_has_expected_structure() {
        let url = wb_geo_basket_image_url(604381440, 5, "big", 1, "webp");
        assert_eq!(
            url,
            "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
        );
    }

    #[test]
    fn placeholder_uses_compact_contract() {
        let placeholder = build_placeholder(604381440);
        assert_eq!(
            placeholder.image_url,
            "https://mns-basket-cdn-02.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
        );
        assert_eq!(
            placeholder.thumb_url,
            "https://mns-basket-cdn-02.geobasket.net/vol6043/part604381/604381440/images/c246x328/1.webp"
        );
        assert_eq!(
            placeholder.fallback_image_url,
            "https://mns-basket-cdn-05.geobasket.net/vol6043/part604381/604381440/images/big/1.webp"
        );
    }
}
