# Webshop backend

A webshop backend in Java 21 and Spring Boot, built for the Service-Based Software Development course at Tampere University of Applied Sciences (autumn 2026). It started as one application and was later split into two services behind a gateway.

## Architecture

```
client ──► gateway :8080
             ├── /catalog/** ──► product-service :8081 ──► productdb
             └── /**         ──► main-service    :8082 ──► webshop
                                      │
                                      └── GraphQL ──► product-service
```

| Service | What it does |
|---|---|
| gateway | The single public entry point (Spring Cloud Gateway). Holds no data. |
| product-service | Products and categories, over REST and GraphQL. |
| main-service | Registration, login and orders. |

Each service has its own database and never reads the other's.

## Features

- Registration and login with JWT. Customers can browse and order, and only admins can change the catalogue.
- Orders take the price from the catalogue, never from the client.
- A customer can't see another customer's order. It returns 404, the same as an order that doesn't exist.
- Input validation, and errors in the Problem Details format (RFC 7807).
- If the product service is down, checkout fails with an error instead of guessing a price.
- Integration tests against a real PostgreSQL database, and a [Bruno](https://www.usebruno.com) collection for trying the API by hand.

## Run it locally

You need Java 21 and Docker.

```bash
cp .env.example .env          # then fill in the values
docker compose --env-file .env -f docker/docker-compose.yml up -d
```

Start each service in its own terminal:

```bash
./gradlew :product-service:bootRun
./gradlew :main-service:bootRun
./gradlew :gateway:bootRun
```

The API is then at <http://localhost:8080>. GraphiQL runs at <http://localhost:8081/graphiql>, and Swagger UI for the main service at <http://localhost:8082/swagger-ui/index.html>.

## Tests

With the database container running:

```bash
./gradlew test
```

## Main endpoints

| Method and path (through the gateway) | Access |
|---|---|
| `POST /api/v1/auth/register`, `POST /api/v1/auth/login` | Anyone |
| `POST /api/v1/orders`, `GET /api/v1/orders`, `GET /api/v1/orders/{id}` | Logged in |
| `GET /catalog/api/v1/products`, `GET /catalog/api/v1/categories` | Anyone |
| `POST`, `PUT`, `PATCH`, `DELETE` on products (categories have no `PATCH`) | Admin |
| `POST /catalog/graphql` | Anyone |

## Known limitations

- Deleting a product doesn't check whether existing orders use it, because orders live in another database.
- Ordering checks that a product is in stock but doesn't reduce the stock.
- The services find each other at fixed localhost addresses.
