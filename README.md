# Trading Signal Tracking App

A Spring Boot backend application that allows users to create and track cryptocurrency trading signals using live prices from Binance.

---

## What This App Does

- Create BUY or SELL trading signals
- Track them using live Binance prices
- Automatically update signal status (OPEN, TARGET_HIT, STOPLOSS_HIT, EXPIRED)
- Calculate ROI when a signal is completed

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3 | Backend framework |
| PostgreSQL | Database |
| Spring Data JPA | Database operations |
| Binance Public API | Live crypto prices |
| Swagger / OpenAPI | API documentation |
| Docker | Containerization |
| JUnit 5 + Mockito | Unit testing |

---

## Signal Status Logic

| Status | Meaning |
|---|---|
| OPEN | Signal is active and being tracked |
| TARGET_HIT | Price reached the target  |
| STOPLOSS_HIT | Price hit the stop loss  |
| EXPIRED | Signal expired before hitting target or stop loss  |

### BUY Signal Rules
- Stop Loss must be **below** Entry Price
- Target Price must be **above** Entry Price
- TARGET_HIT when price ≥ Target Price
- STOPLOSS_HIT when price ≤ Stop Loss

### SELL Signal Rules
- Stop Loss must be **above** Entry Price
- Target Price must be **below** Entry Price
- TARGET_HIT when price ≤ Target Price
- STOPLOSS_HIT when price ≥ Stop Loss

---

## How to Run

### Option 1: Run with Docker (Recommended)

Make sure Docker Desktop is running, then:

```bash
# First time or after code changes
docker compose up --build

# Just start again next time
docker compose up

# Stop everything
docker compose down
```

App runs at: `http://localhost:8080`

### Option 2: Run Locally

**Step 1:** Create PostgreSQL database
```sql
CREATE DATABASE trading-signals;
```

**Step 2:** Create `.env` file in root folder
```env
DB_URL=jdbc:postgresql://localhost:5432/trading-signals
DB_USERNAME=your_username
DB_PASSWORD=your_password
SERVER_PORT=8080
```

**Step 3:** Run the app
```bash
./mvnw spring-boot:run
```

---

## Environment Variables

Copy `.env.example` to `.env` and fill in your values:

```env
DB_URL=jdbc:postgresql://localhost:5432/trading-signals
DB_USERNAME=your_username
DB_PASSWORD=your_password
SERVER_PORT=8080
```

> **Note:** Never push `.env` to GitHub. It is already ignored in `.gitignore`.

---

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/signal` | Create a new signal |
| GET | `/api/signal` | Get all signals |
| GET | `/api/signal/{id}` | Get signal by ID |
| DELETE | `/api/signal/{id}` | Delete a signal |

### Sample Request (BUY Signal)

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

### Sample Request (SELL Signal)

```json
{
  "symbol": "ETHUSDT",
  "direction": "SELL",
  "entryPrice": 3500,
  "stopLoss": 3700,
  "targetPrice": 3200,
  "entryTime": "2026-06-27T10:00:00",
  "expiryTime": "2026-06-28T10:00:00"
}
```

### Sample Response

```json
{
  "id": 1,
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 60000,
  "stopLoss": 58000,
  "targetPrice": 65000,
  "status": "OPEN",
  "realizedRoi": null
}
```

---

## Swagger UI

After running the app, open:

```
http://localhost:8080/swagger-ui.html
```

You can test all endpoints directly from the browser.

---

## Binance API

This app uses the **free public Binance API** to fetch live prices. No API key is required.

```
https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT
```

---

## Run Tests

```bash
./mvnw test
```

Tests cover:
- BUY and SELL validation
- Time validation
- TARGET_HIT and STOPLOSS_HIT logic
- EXPIRED signal logic
- ROI calculation

---

## Supported Symbols

Any valid Binance trading pair works, for example:

- `BTCUSDT` - Bitcoin
- `ETHUSDT` - Ethereum
- `SOLUSDT` - Solana
- `BNBUSDT` - Binance Coin
