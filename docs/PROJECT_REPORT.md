# FINOVA — Banking Management System
## Academic Project Report

**Project type:** College CRT / full-stack MongoDB demonstration  
**Application:** FINOVA Banking Management System  
**Note:** This is a fictional, simulated banking application; it is not for real financial use.

## Abstract
FINOVA is a full-stack banking management simulator demonstrating how a React and TypeScript interface communicates with a Java Spring Boot REST API and persists structured operational data in MongoDB. It manages fictional customers and accounts, supports simulated deposits, withdrawals and transfers, and provides searchable transaction history and dashboard metrics. Monetary values use Java `BigDecimal` and BSON Decimal128. A MongoDB replica-set transaction ensures a transfer's debit, credit and audit record succeed or roll back together. The project also demonstrates indexes, validation, CRUD and aggregation queries using `mongosh`.

## Problem statement
Static banking demos do not show persistence, API integration, safe balance updates, or how document-database concepts apply to a real workflow. The project addresses this educational gap using a manageable, inspectable system with clear business rules and faculty demonstration queries.

## Objectives
1. Build a responsive interface connected to a Spring Boot API.
2. Persist customer, account and transaction documents in MongoDB.
3. Demonstrate CRUD, filtering, projections, indexes, aggregation, `$lookup`, validation and query plans.
4. Apply positive-amount, active-account, sufficient-funds, and safe deactivation rules.
5. Use atomic conditional updates for balance changes and a replica-set transaction for transfers.
6. Provide reproducible setup, sample data, API documentation and a CRT demonstration guide.

## Scope and limitations
The application uses fictional people and simulated INR only. There is no authentication/authorization, real payment integration, KYC, interest calculation, regulatory compliance, or production-grade banking security. Monetary workflow and transfer consistency are intended for local academic demonstration. Multi-document transactions require a replica set. The UI surfaces actions but authorization must be added on the server before any real deployment.

## Technology stack
React 18, TypeScript, Vite, Tailwind CSS, Recharts, Lucide; Java 21, Spring Boot 3, Maven, Spring Data MongoDB, Jakarta Validation and Swagger/OpenAPI; MongoDB Community Edition and `mongosh`.

## System design
`React browser → JSON REST API → Spring controller → service/business rules → Spring Data repository/MongoTemplate → MongoDB`.

Controllers validate and route DTOs; services enforce domain rules; repositories perform persistence; MongoTemplate performs conditional atomic updates, filtering and paging. MongoDB stores separate `customers`, `accounts`, `transactions` collections. Two indexed account references on a transfer document retain both effects.

## Modules
- **Dashboard:** live account/customer/transaction counts, aggregate money totals, recent activity, seven-day activity plot.
- **Customer management:** create, search, view, update contact fields, safe deactivation.
- **Account management:** open generated-number Savings/Current accounts, list/search, balance, conditional activation/deactivation.
- **Transaction processing:** positive simulated deposit, sufficient-funds withdrawal and atomic transfer with unique idempotency key.
- **Transaction history:** paginated newest-first list, type/text/date filtering and detail receipt.
- **MongoDB scripts:** indexes, validators, optional manual idempotent seed and query demonstrations.

## Database design
### customers
ObjectId `_id`; unique `customerId`; unique lowercase email; fullName, phone, address, status, createdAt, updatedAt. Customer IDs and email are unique indexes.
### accounts
ObjectId `_id`; unique accountNumber; indexed customerId; accountType; balance stored as BSON Decimal128; currency INR; status; timestamps. Balances cannot be negative through the supported application workflow.
### transactions
ObjectId `_id`; unique referenceNumber; type enum; sourceAccountNumber and destinationAccountNumber; Decimal128 amount; currency, status, description, createdAt, optional unique idempotencyKey. Compound indexes support source/destination history; transactions remain immutable through normal APIs.

## Implementation and key rules
Amounts are validated as positive and represented by `BigDecimal` in Java. Deposits and withdrawals use `findAndModify`; withdrawal's query includes `balance >= amount`, preventing concurrent overdrafts. Transfers update both active accounts and insert an audit record inside a MongoDB transaction. Any failed step aborts the transaction. Client idempotency keys are unique. Customers with linked active accounts cannot be deactivated; accounts with positive balance cannot be closed. Spring Data creates declared indexes at startup, and the accompanying `mongosh` script gives reproducible indexes and schema validators.

## Testing plan
Manual test cases: create a customer; open account; deposit; verify balance; withdraw; reject withdrawal above balance; transfer and verify both account balances; inspect immutable transaction history; filter/paginate; restart backend and verify persistence; query data via mongosh. API docs include curl examples and Swagger UI enables endpoint-level testing.

### Verification status in generation workspace
The workspace had OpenJDK 11, with Maven, MongoDB server and `mongosh` absent. Therefore the Java 21 Maven build, MongoDB-backed API tests and financial integration workflows could not be run here. No such tests are claimed as passed. The React frontend dependencies installed successfully with `npm install --legacy-peer-deps`; `npm run build` passed using Vite 5.4.11 with separate React and chart chunks. npm reported 3 dependency audit findings (1 moderate, 2 high). Run `mvn test` and the manual checklist on a Java 21 machine with a local replica-set MongoDB.

## Results
The deliverable includes complete source files for the React UI and Spring Boot API, Mongo persistence models and services, guarded fictional seed data, database index/validation scripts, Swagger setup, and a detailed MongoDB CRT command guide. The intended UI uses API data and does not substitute hardcoded metrics or transaction arrays. Runtime results depend on running the app with the stated Java/MongoDB prerequisites.

## Conclusion
FINOVA gives students an end-to-end example of document database operations in a banking-like workflow. It connects MongoDB concepts to functional features, highlights safe monetary representations and consistency, and offers executable queries for faculty discussion. It remains an academic simulator and is not production banking software.
