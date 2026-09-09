# url-shortner

A URL shortener built with Spring Boot to learn how backend systems are designed and built.

- Click here to see the project [design and exploration](https://eddiecwh.github.io/posts/Url-shortner/)
- Click here to see the [docker learning process](https://eddiecwh.github.io/posts/learning-docker/).

## Tech Stack
- Java 21 / Spring Boot 4.1
- PostgreSQL 17
- Redis 7
- Docker

## Features
- Shorten URLs with auto-generated or custom short codes
- Redirect via `GET /{shortCode}`
- Expiry with activity-based TTL extension
- Visit tracking and analytics (clicks per day, most popular URLs)
- Redis caching with custom TTL strategy

## API Endpoints

```
POST /urls                                    Submit a long URL and receive a short URL
GET  /{shortCode}                             Redirect to the original URL
GET  /urls/{id}                               URL details
GET  /urls/{id}/visits                        Visit history
GET  /urls/{urlId}/analytics                  Clicks per day (optional: startDate, endDate)
GET  /urls/analytics/mostVisited              Most visited URLs (optional: startDate, endDate, limit)
```

## Running with Docker

1. Create a `.env` file in the project root:
```
DB_USERNAME=youruser
DB_PASSWORD=yourpassword
```

2. Run:
```
docker compose up --build
```

This starts three containers: the Spring Boot app (port 8080), PostgreSQL (port 5432), and Redis (port 6379).

Swagger UI available at `http://localhost:8080/swagger-ui.html`