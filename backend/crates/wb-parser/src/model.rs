use serde::{Deserialize, Serialize};

#[derive(Debug, Serialize, Deserialize, Clone)]
pub struct WbProduct {
    pub id: u64,

    #[serde(default)]
    pub root: u64,

    #[serde(rename = "kindId", default)]
    pub kind_id: u64,

    #[serde(default)]
    pub name: String,

    #[serde(default)]
    pub brand: String,

    #[serde(rename = "brandId", default)]
    pub brand_id: u64,

    #[serde(rename = "siteBrandId", default)]
    pub site_brand_id: u64,

    #[serde(rename = "salePriceU", default)]
    pub price_u: u64,

    #[serde(rename = "subjectId", default)]
    pub subject_id: u64,

    #[serde(rename = "subjectParentId", default)]
    pub subject_parent_id: u64,

    #[serde(rename = "time1", default)]
    pub time1: u32,

    #[serde(rename = "time2", default)]
    pub time2: u32,

    #[serde(rename = "wh", default)]
    pub wh: u64,

    #[serde(rename = "dtype", default)]
    pub dtype: u64,

    #[serde(rename = "dist", default)]
    pub dist: u32,

    #[serde(default)]
    pub rating: u32,

    #[serde(rename = "reviewRating", default)]
    pub review_rating: f32,

    #[serde(default)]
    pub pics: u32,

    #[serde(rename = "feedbacks", default)]
    pub feedbacks: u32,

    #[serde(default)]
    pub volume: u32,

    #[serde(rename = "viewFlags", default)]
    pub view_flags: u64,

    #[serde(default)]
    pub sizes: Vec<WbSize>,
}

#[derive(Debug, Serialize, Deserialize, Clone)]
pub struct WbSize {
    #[serde(default)]
    pub name: String,

    #[serde(rename = "origName", default)]
    pub orig_name: String,

    #[serde(default)]
    pub rank: u32,

    #[serde(rename = "optionId", default)]
    pub option_id: u64,

    #[serde(default)]
    pub price: Option<WbPrice>,
}

#[derive(Debug, Serialize, Deserialize, Clone)]
pub struct WbPrice {
    #[serde(default)]
    pub basic: u64,
    #[serde(default)]
    pub product: u64,
    #[serde(default)]
    pub logistics: u64,
    #[serde(default)]
    pub r#return: u64,
}
#[derive(Debug, Deserialize)]
pub struct WbDataPayload {
    #[serde(default)]
    pub products: Vec<WbProduct>,
}

#[derive(Debug, Deserialize)]
pub struct WbSearchResponse {
    #[serde(default)]
    pub products: Option<Vec<WbProduct>>,
    pub data: Option<WbDataPayload>,
}

impl WbSearchResponse {
    pub fn get_products(&self) -> Vec<WbProduct> {
        if let Some(products) = &self.products {
            if !products.is_empty() {
                return products.clone();
            }
        }
        if let Some(data) = &self.data {
            return data.products.clone();
        }
        Vec::new()
    }
}

#[derive(Clone, Debug)]
pub struct LocationConfig {
    pub dest: &'static str,
    pub locale: &'static str,
    pub curr: &'static str,
    pub site_locale: &'static str,
}
