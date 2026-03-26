use anyhow::{Context, Result};
use scrypt::{Params, scrypt};
use std::time::{SystemTime, UNIX_EPOCH};

#[derive(Debug)]
struct ChallengeParams {
    n: u8,
    r: u32,
    p: u32,
    target: u64,
}

pub fn solve_challenge(device_id: &str, raw_header: &str) -> Result<String> {
    let challenge_clean = extract_challenge_from_header(raw_header)?;

    let params = parse_challenge(challenge_clean)?;

    let timestamp = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .unwrap_or_default()
        .as_secs();

    let output_len = 10;
    let scrypt_params = Params::new(params.n, params.r, params.p, output_len)
        .map_err(|e| anyhow::anyhow!("Invalid scrypt params: {:?}", e))?;

    let version = "2";
    let salt = &[];
    let mut output = [0u8; 32];

    let mut counter: u64 = 0;
    let max_iterations = 10_000_000;

    loop {
        let token_string = format!(
            "{}|{}|{}|{}|{}",
            version, device_id, timestamp, challenge_clean, counter
        );

        scrypt(token_string.as_bytes(), salt, &scrypt_params, &mut output)
            .map_err(|e| anyhow::anyhow!("Scrypt error: {:?}", e))?;

        let first_8_bytes: [u8; 8] = output[0..8].try_into().unwrap();
        let hash_value = u64::from_le_bytes(first_8_bytes);

        if hash_value < params.target {
            return Ok(token_string);
        }

        if counter >= max_iterations {
            return Err(anyhow::anyhow!("Solution not found within limit"));
        }
        counter += 1;
    }
}

fn extract_challenge_from_header(header: &str) -> Result<&str> {
    if header.chars().next().map_or(false, |c| c.is_numeric()) {
        return Ok(header);
    }

    if let Some(pos) = header.find("challenge=") {
        let start = pos + 10;
        let rest = &header[start..];

        if let Some(end) = rest.find(';') {
            return Ok(&rest[..end]);
        } else {
            return Ok(rest);
        }
    }

    Err(anyhow::anyhow!(
        "Header does not contain 'challenge=' field"
    ))
}

fn parse_challenge(challenge: &str) -> Result<ChallengeParams> {
    let parts: Vec<&str> = challenge.split(',').collect();

    if parts.len() < 4 {
        return Err(anyhow::anyhow!("Challenge string too short"));
    }

    let n: u8 = parts[0].parse().context("Failed to parse n")?;
    let r: u32 = parts[1].parse().context("Failed to parse r")?;
    let p: u32 = parts[2].parse().context("Failed to parse p")?;

    let target_hex = parts[3];
    let target = u64::from_str_radix(target_hex, 16)
        .context(format!("Failed to parse hex target: {}", target_hex))?;

    Ok(ChallengeParams { n, r, p, target })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_parsing() {
        let raw = "8,8,1,28f5c28f5c28f5c,other_stuff...";
        let p = parse_challenge(raw).unwrap();
        assert_eq!(p.n, 8);
        assert_eq!(p.r, 8);
        assert_eq!(p.p, 1);
        assert!(p.target > 0);
    }

    #[test]
    fn test_solve() {
        let challenge = "8,8,1,28f5c28f5c28f5c,aedb8098-6f71-4e7c-a84d-2997fd9c4b42,1fb5d407-633a-4f5b-b3ea-9d4f03b35266,1770227302,1,FHuZjTIh4E7EBsaO6zc28sBdjshAT2ixuUGPSP5UMxs=,2839da5ff2d7ba4a24a0596ea0963838252af4645423a30c707270e42f2407aadb683382003eeb78dccc0f33af4f5fc88cfc8c5be9af9826ff154545e78f7830";
        let device_id = "test_device_id";

        let result = solve_challenge(device_id, challenge).unwrap();
        println!("Generated Token: {}", result);

        assert!(result.starts_with("2|test_device_id|"));
        assert!(result.contains(challenge));
    }
}
