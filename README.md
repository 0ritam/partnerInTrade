# Partner In Trade

A backend service for a **Trading Journal Application** that helps traders track their trades, manage markets, define strategies, and monitor portfolio performance.

## Tech Stack

- **Framework:** Spring Boot 3.5.6 (Java 21)
- **Database:** PostgreSQL (Supabase)
- **Authentication:** JWT (stateless, 24-hour expiration)
- **Password Hashing:** BCrypt
- **ORM:** Spring Data JPA / Hibernate
- **API Docs:** Springdoc OpenAPI / Swagger UI
- **Build:** Maven
- **Containerization:** Docker (multi-stage build)

## Features

### User Management
- Registration with email validation and password hashing
- JWT-based login and authentication
- Profile retrieval and deletion

### Trade Management
- Full CRUD for trades with entry/exit prices, position sizes, and strategies
- Automatic profit/loss calculation for LONG and SHORT positions
- Confidence level, emotion, and session tracking
- Stop loss / take profit levels and risk-reward ratio
- Screenshot attachment support
- Filtering by market and status (OPEN / CLOSED)

### Market Management
- Create and manage multiple trading markets per user
- Activate markets with initial funds and add more over time
- Automatic performance metrics: win rate, profit factor, average win/loss, and more

### Strategy Management
- Create strategies with type, timeframe, tags, and descriptions
- Automatic stats: accuracy percentage, win/loss counts, profit factor
- Pagination and filtering by type, timeframe, or tag

## Project Structure

```
src/main/java/com/partner_in_trade/trade/
├── config/          # Security & OpenAPI configuration
├── controllers/     # REST API endpoints
├── services/        # Business logic
├── entities/        # JPA entities (User, Trade, Market, Strategy)
├── repository/      # Spring Data JPA repositories
├── dto/             # Data Transfer Objects
├── enums/           # Direction, TradeStatus, TradeResult, ConfidenceLevel
├── security/        # JWT filter & custom auth annotation
└── util/            # Auth utilities & Indian market list
```

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL database (or Supabase)
- Maven (wrapper included via `mvnw`)

### Environment Variables

```
DATABASE_URL=postgresql://user:password@host:port/database
DATABASE_USERNAME=your_db_user
DATABASE_PASSWORD=your_db_password
JWT_SECRET_KEY=your_secret_key_for_jwt_signing
```

### Run Locally

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run
```

### Run with Docker

```bash
docker build -t partner-in-trade .

docker run -p 8080:8080 \
  -e DATABASE_URL=postgresql://... \
  -e DATABASE_USERNAME=... \
  -e DATABASE_PASSWORD=... \
  -e JWT_SECRET_KEY=... \
  partner-in-trade
```

### Access

| Resource       | URL                                    |
|----------------|----------------------------------------|
| API Base       | `http://localhost:8080/api/v1/`        |
| Swagger UI     | `http://localhost:8080/swagger-ui.html`|
| OpenAPI Docs   | `http://localhost:8080/api-docs`       |
| Health Check   | `http://localhost:8080/actuator/health`|

## API Endpoints

### Users

| Method | Endpoint                        | Auth | Description          |
|--------|---------------------------------|------|----------------------|
| POST   | `/api/v1/users/create`          | No   | Register             |
| POST   | `/api/v1/users/login`           | No   | Login                |
| GET    | `/api/v1/users`                 | Yes  | List all users       |
| GET    | `/api/v1/users/id/{id}`         | Yes  | Get user by ID       |
| GET    | `/api/v1/users/email/{email}`   | Yes  | Get user by email    |
| DELETE | `/api/v1/users/delete/{id}`     | Yes  | Delete user          |

### Markets

| Method | Endpoint                              | Auth | Description            |
|--------|---------------------------------------|------|------------------------|
| POST   | `/api/v1/markets/create`              | Yes  | Create market          |
| PUT    | `/api/v1/markets/{id}/activate`       | Yes  | Activate with funds    |
| PUT    | `/api/v1/markets/{id}/funds`          | Yes  | Add funds              |
| GET    | `/api/v1/markets`                     | Yes  | Get user's markets     |

### Trades

| Method | Endpoint                                          | Auth | Description              |
|--------|---------------------------------------------------|------|--------------------------|
| POST   | `/api/v1/trades/add`                              | Yes  | Create trade             |
| GET    | `/api/v1/trades/{id}`                             | Yes  | Get trade                |
| GET    | `/api/v1/trades/market/{marketId}`                | Yes  | Trades by market         |
| GET    | `/api/v1/trades/market/{marketId}/status/{status}`| Yes  | Trades by market & status|
| PUT    | `/api/v1/trades/{id}`                             | Yes  | Update trade             |
| DELETE | `/api/v1/trades/{id}`                             | Yes  | Delete trade             |

### Strategies

| Method | Endpoint                                    | Auth | Description              |
|--------|---------------------------------------------|------|--------------------------|
| POST   | `/api/v1/strategies/add`                    | Yes  | Create strategy          |
| GET    | `/api/v1/strategies/{id}`                   | Yes  | Get strategy             |
| GET    | `/api/v1/strategies/user/{userId}`          | Yes  | User's strategies        |
| GET    | `/api/v1/strategies/all`                    | Yes  | All strategies           |
| GET    | `/api/v1/strategies/type/{type}`            | Yes  | Filter by type           |
| GET    | `/api/v1/strategies/timeframe/{timeframe}`  | Yes  | Filter by timeframe      |
| GET    | `/api/v1/strategies/tag/{tag}`              | Yes  | Filter by tag            |
| PUT    | `/api/v1/strategies/{id}`                   | Yes  | Update strategy          |
| DELETE | `/api/v1/strategies/{id}`                   | Yes  | Delete strategy          |
| GET    | `/api/v1/strategies/user/{userId}/count`    | Yes  | Count user strategies    |

## Trade Calculation Logic

- **LONG:** `profit = (exitPrice - entryPrice) × positionSize`
- **SHORT:** `profit = (entryPrice - exitPrice) × positionSize`
- **Result %:** `(profitInValue / (entryPrice × positionSize)) × 100`
- **Strategy Accuracy:** `(tradesWon / tradesTaken) × 100`
- **Profit Factor:** `tradesWon / tradesLost`
