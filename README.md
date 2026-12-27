# Distributed Rate Limiter

Spring Boot + Redis token bucket, shared across app instances.

## How it works
- A filter checks every `/api/**` request
- A Lua script refills and takes tokens atomically in Redis
- Returns 429 with `Retry-After` when the bucket is empty
- Fails open if Redis is unavailable
- Prometheus metrics for allowed, blocked and fail-open requests

## Run
    ./mvnw spring-boot:run

## Test (needs Docker)
    ./mvnw test

## Known limitation
API keys are not validated, so a new key gets a new bucket.