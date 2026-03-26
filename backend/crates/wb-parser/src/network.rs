use crate::account::WbAccount;
use crate::model::{LocationConfig, WbProduct, WbSearchResponse};
use crate::solver;
use anyhow::{Context, Result};
use rand::Rng;
use reqwest::{Client, header};
use std::time::{Duration, SystemTime, UNIX_EPOCH};
use tokio::time::sleep;

fn get_location_config(key: &str) -> LocationConfig {
    match key {
        "spb" => LocationConfig {
            dest: "-59208",
            locale: "ru",
            curr: "rub",
            site_locale: "ru",
        },
        "ekb" => LocationConfig {
            dest: "-1216601",
            locale: "ru",
            curr: "rub",
            site_locale: "ru",
        },
        _ => LocationConfig {
            dest: "-1257786",
            locale: "ru",
            curr: "rub",
            site_locale: "ru",
        },
    }
}

pub fn choose_location_key() -> &'static str {
    let configured = std::env::var("WB_PARSER_LOCATION").ok();
    normalize_location_key(configured.as_deref().unwrap_or("msk"))
}

pub fn location_key_for_attempt(primary: &str, attempt: usize) -> &'static str {
    let primary = normalize_location_key(primary);

    match (primary, attempt) {
        ("msk", 0) => "msk",
        ("msk", 1) => "spb",
        ("msk", 2) => "ekb",
        ("spb", 0) => "spb",
        ("spb", 1) => "msk",
        ("spb", 2) => "ekb",
        ("ekb", 0) => "ekb",
        ("ekb", 1) => "msk",
        ("ekb", 2) => "spb",
        _ => primary,
    }
}

fn normalize_location_key(input: &str) -> &'static str {
    match input {
        "spb" => "spb",
        "ekb" => "ekb",
        _ => "msk",
    }
}

fn generate_qid() -> String {
    let timestamp = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .unwrap_or_default()
        .as_secs();
    let rand_part: u64 =
        rand::thread_rng().gen_range(100_000_000_000_000_000..999_999_999_999_999_999);
    format!("qid{}{}", rand_part, timestamp)
}

pub async fn search_catalog_page(
    client: &Client,
    mut account: WbAccount,
    query: &str,
    page: u32,
    location_key: &str,
) -> Result<(WbAccount, Vec<WbProduct>)> {
    let loc = get_location_config(location_key);
    let url = "https://search.wb.ru/exactmatch/sng/common/v14/search";

    loop {
        let qid = generate_qid();
        let mut headers = header::HeaderMap::new();
        headers.insert("X-Queryid", qid.parse()?);
        headers.insert("Wb-AppReferer", "CatalogSI".parse()?);
        headers.insert("Wb-AppType", "android".parse()?);
        headers.insert("Wb-AppVersion", "746".parse()?);
        headers.insert("Site-Locale", loc.site_locale.parse()?);
        headers.insert("WB-AppLanguage", "ru".parse()?);
        headers.insert(
            "devicename",
            "Android, Android SDK built for arm64".parse()?,
        );
        headers.insert("User-Agent", "okhttp/4.12.6-wb".parse()?);

        headers.insert("deviceId", account.device_id.parse()?);
        headers.insert("X-Pow", account.pow_token.parse()?);

        let params = [
            ("ab_testid", "false"),
            ("appType", "32"),
            ("curr", loc.curr),
            ("dest", loc.dest),
            ("hide_dflags", "131072"),
            ("hide_dtype", "14;11;13;9"),
            ("hide_vflags", "4563402752"),
            ("lang", "ru"),
            ("locale", loc.locale),
            ("page", &page.to_string()),
            ("query", query),
            ("resultset", "catalog"),
            ("scale", "2"),
            ("sort", "popular"),
            ("spp", "40"),
            ("suppressSpellcheck", "false"),
        ];

        let response = client
            .get(url)
            .query(&params)
            .headers(headers.clone())
            .send()
            .await
            .context("Failed to send HTTP request")?;

        let status = response.status();

        // Handle HTTP 429 (challenge flow) with retries.
        if status.as_u16() == 429 {
            println!(
                "🚧 429 detected on device {}. Entering retry loop...",
                account.device_id
            );

            let mut challenge_found = false;
            let mut current_resp = response;

            for attempt in 0..100 {
                if let Some(header_val) = current_resp
                    .headers()
                    .get("X-Pow")
                    .and_then(|h| h.to_str().ok())
                {
                    println!("✅ Challenge found on attempt {}!", attempt + 1);

                    let dev_id = account.device_id.clone();
                    let raw_header = header_val.to_string();

                    let new_token = tokio::task::spawn_blocking(move || {
                        solver::solve_challenge(&dev_id, &raw_header)
                    })
                    .await??;

                    account.pow_token = new_token;
                    challenge_found = true;
                    break;
                } else {
                    println!(
                        "❌ Attempt {}: 429 received but NO X-Pow header. Retrying WITHOUT X-Pow...",
                        attempt + 1
                    );

                    if attempt < 10 {
                        sleep(Duration::from_millis(500)).await;
                    }

                    let mut new_headers = headers.clone();
                    new_headers.insert("X-Queryid", generate_qid().parse()?);

                    new_headers.remove("X-Pow");

                    current_resp = client
                        .get(url)
                        .query(&params)
                        .headers(new_headers)
                        .send()
                        .await
                        .context("Failed to send retry request")?;

                    if current_resp.status().is_success() {
                        challenge_found = false;
                        break;
                    }
                }
            }

            if challenge_found {
                continue;
            }

            if current_resp.status().is_success() {
                let wb_resp: WbSearchResponse = current_resp.json().await?;
                return Ok((account, wb_resp.get_products()));
            }

            return Err(anyhow::anyhow!(
                "Received 429 repeatedly without a usable challenge or successful fallback response"
            ));
        }

        if !status.is_success() {
            return Err(anyhow::anyhow!("WB API Error: status {}", status));
        }

        let wb_resp: WbSearchResponse = response
            .json()
            .await
            .context("Failed to parse JSON response")?;

        return Ok((account, wb_resp.get_products()));
    }
}
