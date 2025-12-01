# Demo Application

A demonstration application showing how to integrate with the Feature Flag Service.

## Features

- **Home Page**: Shows different content based on feature flags
  - Dark mode toggle
  - AI recommendations vs regular recommendations

- **Checkout**: Different checkout flows based on flags
  - v1.0: Legacy checkout (slower, has convenience fee)
  - v2.0: New checkout (faster, no fee, more features)

- **Features Endpoint**: See all features enabled for a user

## Running

1. Make sure Feature Flag Service is running on port 8080
2. Make sure PostgreSQL is running (docker-compose up -d)
3. Run this app: `mvn spring-boot:run` or run in IntelliJ
4. Access at http://localhost:8081

## API Endpoints

### GET /?userId=xxx
Home page with feature-based content

### POST /checkout?userId=xxx&amount=99.99
Process checkout (new or old flow based on flag)

### GET /features?userId=xxx
Get all features for a user

### GET /features/check?userId=xxx&flagName=xxx
Check specific feature with details

## Testing
```bash
# Test different users
curl "http://localhost:8081/?userId=alice"
curl "http://localhost:8081/?userId=bob"
curl "http://localhost:8081/?userId=charlie"

# Test checkout
curl -X POST "http://localhost:8081/checkout?userId=alice&amount=99.99"

# Get all features
curl "http://localhost:8081/features?userId=alice"
```

## Architecture
```
Demo App → REST API → Feature Flag Service → PostgreSQL
```

Demo App asks "Is feature X enabled for user Y?"
Flag Service calculates and responds yes/no
Demo App shows appropriate UI/behavior