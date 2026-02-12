# workflow

Ktor service that calculates transaction fees via a Restate workflow and stores results in MongoDB.

## Architecture_overview
- 
- transaction_id = Workflow ID (idempotent + exactly once)
- Each business step wrapped in ctx.run(...)
- Mongo persistence occurs inside durable step
- Charge simulated (replaceable with real gateway call)

```
Client
   │
   ▼
Ktor Public API  ──────▶  Restate Workflow (FeesWorkflow)
   │                           │
   │                           ├─ Step 1: Calculate Fee
   │                           ├─ Step 2: Charge (simulated)
   │                           └─ Step 3: Persist to Mongo
   │
   ▼
MongoDB (fees collection)
```

## Requirements

- JDK 21
- Docker (for MongoDB and Restate runtime)

## Quick start

1) Start dependencies:

```bash
docker-compose up -d
```

2) Run the service:

```bash
./gradlew run
```

The HTTP API listens on port 9000 by default.

Additional notes:

```plain text
service registration address (if Restate runing in Docker):
http://host.docker.internal:9080

feature test run command:
./gradlew test --tests "com.fee.api.TransactionFeeFeatureTest"
```

## API

### POST /transaction/fee
Runs the fee workflow and returns the calculated fee.

Example request:

```json
{
  "transaction_id": "tx_123",
  "amount": 10000,
  "asset": "USD",
  "asset_type": "fiat",
  "type": "purchase",
  "state": "approved",
  "created_at": "2026-02-12T12:00:00Z"
}
```

Example response:

```json
{
  "transaction_id": "tx_123",
  "amount": 10000,
  "asset": "USD",
  "type": "purchase",
  "fee": 12.5,
  "rate": 0.00125,
  "description": "...",
  "createdAt": "2026-02-12T12:00:00Z"
}
```

### GET /fees/{transactionId}
Fetches the stored fee record by transaction id.

## Configuration

- `MONGO_URI`: MongoDB connection string. Defaults to
  `mongodb://mongo_user:mongo_pass@localhost:27017/?authSource=admin`.
- Restate runtime is expected at `http://localhost:8080` (see `docker-compose.yml`).

## Development

Common tasks:

```bash
./gradlew test
./gradlew build
```
