FROM rust:1.88-bookworm AS builder
WORKDIR /app
COPY . .
RUN cargo build --release

FROM rust:1.88-bookworm AS runtime
WORKDIR /app
COPY --from=builder /app/target/release/backend /usr/local/bin/backend
RUN mkdir -p /app/assets/public /app/assets/private
EXPOSE 8081
CMD ["backend"]
