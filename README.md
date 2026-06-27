# Trading Signal Tracker

A Spring Boot REST API for creating and tracking cryptocurrency trading signals using live prices from Binance.

---

## Bonus Features Implemented

- JWT Authentication & Spring Security
- Docker & Docker Compose
- Swagger / OpenAPI documentation

---

## Tech Stack

Java 21 · Spring Boot 3 · Spring Security · JWT · PostgreSQL · JPA · Docker · Swagger

---

## Getting Started

### Prerequisites
- Java 21
- PostgreSQL
- Maven

### Setup

**1. Clone the repo**
```bash
git clone <repository-url>
cd tradingSignalApp
```

**2. Create the database**
```sql
CREATE DATABASE trading_signals;
```

**3. Create a `.env` file in the project root**
```env
DB_URL=jdbc:postgresql://localhost:5432/trading_signals
DB_USERNAME=your_username
DB_PASSWORD=your_password

JWT_SECRET=your_secret_key
JWT_EXPIRATION=3000000

SERVER_PORT=8080
```

**4. Run the app**
```bash
./mvnw spring-boot:run
```

App runs at `http://localhost:8080`

### Docker (alternative)
```bash
docker compose up --build   # start
docker compose down         # stop
```

---

## API Overview

### Auth

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Register |
| POST | `/api/auth/signin` | Login → returns JWT |
| GET | `/api/auth/me` | Current user |
| POST | `/api/auth/logout` | Logout |

### Signals (JWT required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/signal` | Create a signal |
| GET | `/api/signal` | List all signals |
| GET | `/api/signal/{id}` | Get signal by ID |
| DELETE | `/api/signal/{id}` | Delete a signal |

**Authorization header:**
```
Authorization: Bearer <your_jwt_token>
```

---

## Signal Logic

### Creating a Signal

```json
{
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 60000,
  "stopLoss": 58000,
  "targetPrice": 65000,
  "entryTime": "2026-06-27T10:00:00",
  "expiryTime": "2026-06-28T10:00:00"
}
```

### Validation Rules

| Direction | Stop Loss | Target Price |
|-----------|-----------|--------------|
| BUY | < Entry Price | > Entry Price |
| SELL | > Entry Price | < Entry Price |

### Status Transitions

| Status | Condition |
|--------|-----------|
| `OPEN` | Active, being tracked |
| `TARGET_HIT` | Price reached target (final) |
| `STOPLOSS_HIT` | Price hit stop loss (final) |
| `EXPIRED` | Expiry time passed with no hit (final) |

Once a signal reaches a final status, it never changes again.

---

## Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

## Running Tests

```bash
./mvnw test
```

Covers validation logic, status transitions, and ROI calculation.

---

## Author

**Mohd Kaif** — Java · Spring Boot · Spring Security · PostgreSQL
