// Run with: mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/indexes.js
db.customers.createIndex({ customerId: 1 }, { unique: true, name: "customer_id_unique" });
db.customers.createIndex({ email: 1 }, { unique: true, name: "customer_email_unique" });
db.accounts.createIndex({ accountNumber: 1 }, { unique: true, name: "account_number_unique" });
db.accounts.createIndex({ customerId: 1, status: 1 }, { name: "customer_accounts_status" });
db.transactions.createIndex({ referenceNumber: 1 }, { unique: true, name: "transaction_reference_unique" });
db.transactions.createIndex({ sourceAccountNumber: 1, createdAt: -1 }, { name: "source_history" });
db.transactions.createIndex({ destinationAccountNumber: 1, createdAt: -1 }, { name: "destination_history" });
db.transactions.createIndex({ type: 1, createdAt: -1 }, { name: "type_date" });
db.transactions.createIndex({ idempotencyKey: 1 }, { unique: true, sparse: true, name: "idempotency_unique" });
print("FINOVA indexes created or already present.");
