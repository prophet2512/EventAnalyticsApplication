# Events Analytics API

REST API for accessing campaign insights from the Events Capturing System. Built with Spring Boot and DynamoDB.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

## Features

- Real-time campaign metrics retrieval from DynamoDB
- RESTful API design
- OpenAPI 3.0 documentation with Swagger UI
- Comprehensive unit tests
- Docker support for local DynamoDB

## Tech Stack

| Technology |
|------------|
| Java |
| Spring Boot |
| AWS SDK DynamoDB |
| Gradle |
| JUnit |
| Mockito |
| SpringDoc OpenAPI |
| Log4j2 |

## Prerequisites

- Java 21+
- Docker & Docker Compose
- Gradle 8.5 (included via wrapper)


## Getting Started

### 1. Clone the repository
```bash
git clone 
cd EventsAnalyticsApplication
```

### 2. Start DynamoDB Local
```bash
docker-compose up -d
```

Verify it's running:
```bash
curl http://localhost:8000
# Expected: {"__type":"com.amazonaws.dynamodb.v20120810#MissingAuthenticationToken"}
```

### 3. Build the project
```bash
./gradlew clean build
```

### 4. Run the application

**With sample data (dev profile):**
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

**Without sample data:**
```bash
./gradlew bootRun
```

### 5. Access the application

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api-docs | OpenAPI JSON |
| http://localhost:8080/api/v1/ad/{campaignId}/clicks | Clicks API |
| http://localhost:8080/api/v1/ad/{campaignId}/impressions | Impressions API |
| http://localhost:8080/api/v1/ad/{campaignId}/clickToBasket | Click to Basket API |

## Testing

### Available test commands

| Command | Description |
|---------|-------------|
| `./gradlew test` | Run all tests |
| `./gradlew unitTest` | Run unit tests only |
| `./gradlew controllerTest` | Run controller tests |
| `./gradlew serviceTest` | Run service tests |
| `./gradlew repositoryTest` | Run repository tests |
| `./gradlew testAll` | Run unit + integration tests |

## DynamoDB Table Schema

### AdEvents Table

| Attribute | Type | Key |
|-----------|------|-----|
| PK | String | Partition Key (CAMPAIGN#{campaignId}) |
| SK | String | Sort Key ({timestamp}#{userId}) |
| campaignId | String | - |
| userId | String | - |
| eventType | String | AD_CLICK, AD_IMPRESSION, ADD_TO_CART |
| timestamp | Number | - |
| clickedAd | Boolean | - |
| productId | String | - |

## Docker Commands
```bash
# Start DynamoDB Local
docker-compose up -d

# Stop DynamoDB Local
docker-compose down

# View logs
docker-compose logs -f

# Check status
docker ps
```

## Gradle Commands
```bash
# Build
./gradlew clean build

# Run
./gradlew bootRun

# Run with profile
./gradlew bootRun --args='--spring.profiles.active=dev'

# Check dependencies
./gradlew dependencies

# Refresh dependencies
./gradlew build --refresh-dependencies
```

## Troubleshooting

### DynamoDB connection error

Ensure DynamoDB Local is running:
```bash
docker-compose up -d
curl http://localhost:8000
```

### Port already in use

Change the port in `application.yml`:
```yaml
server:
  port: 8081
```

### Gradle version issues

Use the included Gradle wrapper:
```bash
./gradlew --version
# Should show: Gradle 8.5
```
