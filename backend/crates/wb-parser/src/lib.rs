pub mod account;
pub mod model;
pub mod network;
pub mod solver;

use std::time::Duration;

pub use account::WbAccount;
pub use model::WbProduct;

use anyhow::{Context, Result};
use reqwest::Client;
use tokio::time::{sleep, timeout};

#[derive(Clone)]
pub struct WbParser {
    client: Client,
    pool_tx: async_channel::Sender<WbAccount>,
    pool_rx: async_channel::Receiver<WbAccount>,
}

struct AccountGuard {
    tx: async_channel::Sender<WbAccount>,
    account: Option<WbAccount>,
}

impl AccountGuard {
    fn new(tx: async_channel::Sender<WbAccount>, account: WbAccount) -> Self {
        Self {
            tx,
            account: Some(account),
        }
    }

    fn take(&mut self) -> WbAccount {
        self.account
            .take()
            .expect("account must be present while search is running")
    }

    fn set(&mut self, account: WbAccount) {
        self.account = Some(account);
    }
}

impl Drop for AccountGuard {
    fn drop(&mut self) {
        if let Some(account) = self.account.take() {
            let _ = self.tx.try_send(account);
        }
    }
}

impl WbParser {
    pub fn new(accounts: Vec<WbAccount>) -> Self {
        let (tx, rx) = async_channel::unbounded();
        for acc in accounts {
            tx.send_blocking(acc).unwrap();
        }
        Self::build_client(tx, rx)
    }

    pub fn new_generated(count: usize) -> Self {
        let (tx, rx) = async_channel::unbounded();

        for _ in 0..count {
            let device_id = format!("{:016x}", rand::random::<u64>());

            let timestamp = std::time::SystemTime::now()
                .duration_since(std::time::UNIX_EPOCH)
                .unwrap_or_default()
                .as_secs();

            let initial_token = format!("2|{}|{}|init|0", device_id, timestamp);

            let acc = WbAccount {
                device_id,
                pow_token: initial_token,
            };

            tx.send_blocking(acc).unwrap();
        }

        Self::build_client(tx, rx)
    }

    fn build_client(
        tx: async_channel::Sender<WbAccount>,
        rx: async_channel::Receiver<WbAccount>,
    ) -> Self {
        Self {
            client: Client::builder()
                .pool_max_idle_per_host(100)
                .timeout(std::time::Duration::from_secs(30))
                .build()
                .unwrap(),
            pool_tx: tx,
            pool_rx: rx,
        }
    }
}

impl WbParser {
    pub async fn search(&self, query: &str, limit: usize) -> Result<Vec<WbProduct>> {
        let mut collected_products = Vec::with_capacity(limit);
        let mut current_page = 1;
        let primary_location_key = network::choose_location_key();

        let account = timeout(Duration::from_secs(120), self.pool_rx.recv())
            .await
            .context("Timed out waiting for WB account from pool")?
            .context("Account pool is closed or empty")?;
        let mut account_guard = AccountGuard::new(self.pool_tx.clone(), account);

        loop {
            if collected_products.len() >= limit {
                break;
            }

            let is_first_page = current_page == 1 && collected_products.is_empty();
            let mut attempts = 0usize;
            let max_attempts = if is_first_page { 3 } else { 3 };
            let mut retry_delay = Duration::from_millis(250);
            let page_result = loop {
                attempts += 1;
                let account = account_guard.take();
                let fallback_account = account.clone();
                let attempt_location = if is_first_page {
                    network::location_key_for_attempt(primary_location_key, attempts - 1)
                } else {
                    primary_location_key
                };
                let result = network::search_catalog_page(
                    &self.client,
                    account,
                    query,
                    current_page,
                    attempt_location,
                )
                .await;

                match result {
                    Ok((returned_account, products)) => {
                        if is_first_page && products.is_empty() && attempts < max_attempts {
                            account_guard.set(returned_account);
                            eprintln!(
                                "Received empty first page (attempt {}/{}), retrying...",
                                attempts, max_attempts
                            );
                            sleep(retry_delay).await;
                            retry_delay = retry_delay.saturating_mul(2);
                            continue;
                        }
                        break Ok((returned_account, products));
                    }
                    Err(error) => {
                        account_guard.set(fallback_account);
                        if attempts >= max_attempts {
                            break Err(error);
                        }
                        eprintln!(
                            "Error on page {} (attempt {}/{}): {}. Retrying...",
                            current_page, attempts, max_attempts, error
                        );
                        sleep(retry_delay).await;
                        retry_delay = retry_delay.saturating_mul(2);
                    }
                }
            };

            match page_result {
                Ok((returned_account, products)) => {
                    account_guard.set(returned_account);

                    if products.is_empty() {
                        break;
                    }
                    collected_products.extend(products);

                    current_page += 1;
                    sleep(Duration::from_millis(20)).await;
                }
                Err(e) => {
                    eprintln!("Error on page {}: {}. Aborting search.", current_page, e);
                    return Err(e);
                }
            }
        }

        if collected_products.len() > limit {
            collected_products.truncate(limit);
        }

        Ok(collected_products)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[tokio::test]
    async fn test_simple_request() {
        let parser = WbParser::new_generated(1);
        let products = parser.search("ноутбук", 250).await.unwrap();
        println!("Found {} products", products.len());
        assert!(products.len() > 0);
    }
}
