#[derive(Debug, Clone)]
pub struct WbAccount {
    pub device_id: String,
    pub pow_token: String,
}

impl WbAccount {
    pub fn new(device_id: String, token: String) -> Self {
        Self {
            device_id,
            pow_token: token,
        }
    }
}
