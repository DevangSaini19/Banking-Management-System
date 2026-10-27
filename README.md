# FINOVA — Banking Management System

**Academic simulation only.** FINOVA uses fictional customers and simulated INR; it is not a real bank and must not be used for real money or production banking.

## Project overview
FINOVA demonstrates a small full-stack banking workflow backed by MongoDB. React + TypeScript calls REST APIs in Spring Boot; Spring Data MongoDB persists customers, accounts and immutable transaction records. The demo includes customers/accounts, deposits, withdrawals, transfers, transaction history, management metrics, and database scripts for a CRT demonstration.

### Problem statement and objectives
A classroom banking example needs to show more than static screens: it should persist data, enforce business rules, expose APIs, and make the database operations visible. The objectives are to demonstrate CRUD, indexed queries, aggregation, Decimal128/BigDecimal, and transaction-based transfers through an understandable application.

## Features
- Responsive dashboard with live backend metrics and 7-day activity chart.
- Customer creation/list/search and safe deactivation (customers with accounts are deactivated, not hard-deleted).
- Account creation, customer-account list, account status management, unique generated account numbers.
- Deposit, withdrawal and replica-set MongoDB transaction transfer workflows.
- Transaction search/filter/pagination, immutable ordinary transaction API, reference details.
- Seed-once fictional sample data; Swagger UI; centralized validation/errors; Mongo scripts and CRT guide.

## Stack and architecture
- Frontend: React 18, TypeScript, Vite, Tailwind CSS, lucide-react, Recharts.
- Backend: Java 21, Spring Boot 3.3, Maven, Spring Data MongoDB, Jakarta Validation, springdoc OpenAPI.
- Database: MongoDB Community, database `finova_banking`.

`Browser (Vite :5173) → /api (Vite proxy) → Spring Boot (:8080) → Spring Data MongoDB → MongoDB replica set`.

## Project structure
```
finova-banking-system/
├── backend/                 Spring Boot API
├── frontend/                React + TypeScript UI
├── database/                seed, indexes, validation mongosh scripts
├── docs/                    API, CRT MongoDB demo, report
├── .env.example
└── README.md
```

## Data model
- `customers`: ObjectId `_id`, unique `customerId`, normalized unique `email`, name, phone, address, ACTIVE/INACTIVE, createdAt/updatedAt.
- `accounts`: ObjectId `_id`, unique accountNumber, customerId, SAVINGS/CURRENT, BSON Decimal128 balance, INR, ACTIVE/INACTIVE, createdAt/updatedAt.
- `transactions`: ObjectId `_id`, unique referenceNumber, DEPOSIT/WITHDRAWAL/TRANSFER, nullable source/destination account numbers, Decimal128 amount, INR, SUCCESS, description, createdAt. Transfer records represent both debit and credit legs in one auditable record.

Mongo indexes are created at startup and in `database/indexes.js`. `database/validation.js` provides collection validators (run after first start/creation; validators are compatible with BSON Decimal128).

## Requirements
Install Java 21, Maven 3.9+, Node.js 20+, MongoDB Community Server and `mongosh`. Transfers require MongoDB transactions: run MongoDB as a single-node replica set locally (instructions below). This environment had Java 11 and no Maven, mongod, or mongosh when generated, so backend/MongoDB execution cannot be verified here; use Java 21 locally.

## Setup
### 1. Start MongoDB as a single-node replica set
For a local install, start the server with a replica-set name (keep your normal data path):
```bash
mongod --replSet rs0 --bind_ip localhost --port 27017 --dbpath ./data/db
```
In a second terminal, initiate once:
```bash
mongosh --host localhost:27017
```
```javascript
rs.initiate()
rs.status()
```
Wait until `myState: 1` (PRIMARY). On Windows, add `--dbpath C:\data\db`; create that folder first. For an existing mongod service, configure `replication.replSetName: rs0` in its config, restart, then run `rs.initiate()`.

### 2. Configure and run backend
```bash
cd backend
# Optional: export MONGODB_URI='mongodb://localhost:27017/finova_banking?replicaSet=rs0'
# Optional: export SERVER_PORT=8080
mvn spring-boot:run
```
The backend seeds five fictional customers, six accounts and 18 transactions only when the database is empty. API: `http://localhost:8080/api`; Swagger: `http://localhost:8080/swagger-ui.html`; OpenAPI JSON: `/v3/api-docs`.

### 3. Run frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`. Vite proxies `/api` to `http://localhost:8080` by default. Set `VITE_API_BASE_URL` only if the API is hosted elsewhere.

### 4. Database scripts
```bash
mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/indexes.js
mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/validation.js
```
Manual fictional sample inserts are in `database/seed.js`. It refuses to insert if customers already exist. Avoid running it over live data.

## Demo workflow
1. Open dashboard and point out metrics are API-backed.
2. Add/view a customer, then create an account.
3. Deposit a small simulated amount; show returned reference and balance.
4. Withdraw within balance; then try an overdraw and show safe rejection.
5. Transfer between two active accounts; show both balances and one transfer record.
6. Filter transactions in UI. Restart backend and show data persists.
7. Run the `mongosh` queries in `docs/MONGODB_CRT_DEMO.md` and explain the collection/index/aggregation concepts.

## API endpoints
See [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md). Main routes:
- Customers: `POST/GET /api/customers`, `GET/PATCH/DELETE /api/customers/{id}` (DELETE safely deactivates).
- Accounts: `POST/GET /api/accounts`, `GET /api/accounts/{id}`, `GET /api/accounts/customer/{customerId}`, `GET /api/accounts/{id}/balance`, `PATCH /api/accounts/{id}/status`.
- Money: `POST /api/transactions/deposit|withdraw|transfer`.
- History: `GET /api/transactions`, `GET /api/transactions/{id}`, `GET /api/transactions/account/{accountNumber}`.
- Dashboard: `GET /api/dashboard/summary`, `GET /api/dashboard/transactions`.

## Testing
```bash
cd backend && mvn test
cd ../frontend && npm run build
```
Backend unit tests are included for insufficient-funds handling and same-account transfer rejection; full endpoint/replica-set integration tests require MongoDB. API smoke test examples are in `docs/API_DOCUMENTATION.md`. **Executed here:** `npm install --legacy-peer-deps` succeeded and `npm run build` succeeded (Vite 5.4.11; chunks split for React/charts). npm reported 3 dependency audit findings (1 moderate, 2 high). **Not executed:** Maven/backend tests and MongoDB workflows, because this workspace has Java 11 (the backend requires 21), no Maven, no mongod and no mongosh.

## Troubleshooting
- **Transaction numbers unsupported / replica-set error:** ensure `rs.status()` reports PRIMARY and URI includes `replicaSet=rs0`.
- **Connection refused:** start `mongod`, confirm port 27017 and `MONGODB_URI`.
- **Duplicate key:** customer email, customer ID, account number or transaction ref is unique; choose another value.
- **Frontend API errors:** start backend on 8080 first; check browser network and Vite proxy configuration.
- **Mongo validation rejects values:** balances and amounts must be Decimal128, statuses/types must match enums.

## Screenshots
For actual screenshots after running the project, capture the dashboard, customer/account view, completed transaction receipt and transaction history with your OS screenshot utility. Place images in `docs/screenshots/`; do not submit mock screenshots as actual test evidence.
