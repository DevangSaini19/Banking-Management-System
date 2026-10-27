# FINOVA REST API
Base URL: `http://localhost:8080/api` · JSON · Swagger UI at `http://localhost:8080/swagger-ui.html`.
Money uses decimal JSON numbers mapped into Java `BigDecimal` / MongoDB Decimal128; clients should send at most two fraction digits. Errors return `{ "message": "..." }` (validation errors also include `errors`).

| Method | Route | Purpose |
|---|---|---|
| POST | `/customers` | Create customer; returns 201 |
| GET | `/customers?search=aarav` | List/search name, email, customer ID |
| GET | `/customers/{id}` | Get by Mongo ObjectId string or customerId |
| PUT/PATCH | `/customers/{id}` | Update permitted customer contact fields |
| DELETE | `/customers/{id}` | Safe deactivation; conflicts while active accounts remain |
| POST | `/accounts` | Open account, body `{customerId,accountType}` |
| GET | `/accounts?search=FV...` | List/search account numbers |
| GET | `/accounts/{id}` | Get by ObjectId string or account number |
| GET | `/accounts/customer/{customerId}` | Accounts for a customer |
| GET | `/accounts/{id}/balance` | Current balance |
| PATCH | `/accounts/{id}/status` | `{ "status":"ACTIVE"|"INACTIVE" }`; cannot deactivate positive balance |
| POST | `/transactions/deposit` | Simulated deposit |
| POST | `/transactions/withdraw` | Withdrawal with sufficient-funds conditional update |
| POST | `/transactions/transfer` | Atomic replica-set transfer with idempotency key |
| GET | `/transactions?type=DEPOSIT&search=...&from=...&to=...&page=0&size=10` | Filtered, sorted, paginated history; dates ISO-8601 |
| GET | `/transactions/{id}` | Get by ObjectId string or reference number |
| GET | `/transactions/account/{accountNumber}` | Account history, either leg |
| GET | `/dashboard/summary` | Live management metrics |
| GET | `/dashboard/transactions` | Recent transactions and 7-day activity buckets |

### Financial operation request examples
Deposit / withdrawal:
```json
{"accountNumber":"FV100000000001","amount":250.00,"description":"CRT practice deposit","idempotencyKey":"unique-client-generated-key"}
```
Transfer:
```json
{"sourceAccountNumber":"FV100000000001","destinationAccountNumber":"FV100000000002","amount":50.00,"description":"Academic demo transfer","idempotencyKey":"unique-client-generated-key"}
```
Use a fresh UUID per user-intended transaction and reuse the same key for a retry. API example:
```bash
curl -X POST http://localhost:8080/api/transactions/deposit -H 'Content-Type: application/json' -d '{"accountNumber":"FV100000000001","amount":10.00,"description":"test","idempotencyKey":"demo-unique-001"}'
curl 'http://localhost:8080/api/transactions?page=0&size=10'
```
Transactions are immutable through normal APIs. This is an academic demonstration with no authentication, real payment rails, or real customer money.
