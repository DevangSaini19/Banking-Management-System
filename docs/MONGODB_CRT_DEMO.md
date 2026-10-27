# FINOVA MongoDB CRT Demonstration

All commands below target the final schema and use real BSON `Date` and `Decimal128` fields. Start the backend once (for idempotent seed data) and connect:

```bash
mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0"
```

In `mongosh`, use `use finova_banking`. For commands saved as files, run `mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/indexes.js` from the project root. The database/collections are materialized on first insert (MongoDB creates a database lazily); Spring Data creates indexes from annotations on startup.

## 1. Database and collections
**Concept:** MongoDB stores BSON documents grouped into collections; databases are created lazily.
```javascript
use finova_banking
db.createCollection("customers")
db.createCollection("accounts")
db.createCollection("transactions")
db.getCollectionNames()
```
If startup already inserted records, `createCollection` returns `NamespaceExists`; check using `db.getCollectionNames()` instead. FINOVA persists customers, accounts and immutable transaction records in these collections.

## 2. CRUD and insert one / multiple documents
**Concept:** Insert one/many documents; ObjectId is generated for `_id`. In the application, Spring Data performs inserts and saves.
```javascript
db.customers.insertOne({customerId:"CUS9001", fullName:"Test CRT User", email:"crt.user@example.com", phone:"9000000001", address:"Jaipur, Rajasthan", status:"ACTIVE", createdAt:new Date(), updatedAt:new Date()})
db.customers.insertMany([
 {customerId:"CUS9002",fullName:"Demo One",email:"demo.one@example.com",phone:"9000000002",address:"Jaipur",status:"ACTIVE",createdAt:new Date(),updatedAt:new Date()},
 {customerId:"CUS9003",fullName:"Demo Two",email:"demo.two@example.com",phone:"9000000003",address:"Ajmer",status:"ACTIVE",createdAt:new Date(),updatedAt:new Date()}
])
```
Use unique values to avoid duplicate-key errors. To remove only these optional practice documents, only if they are not associated to accounts: `db.customers.deleteOne({customerId:"CUS9001"})`.

## 3. Find, filter and projection
**Concept:** Filters select documents; projection returns only requested fields.
```javascript
db.customers.find({status:"ACTIVE"})
db.customers.find({customerId:"CUS1001"},{_id:0,customerId:1,fullName:1,email:1})
db.accounts.find({balance:{$gt:NumberDecimal("50000.00")}},{_id:0,accountNumber:1,customerId:1,balance:1})
```
This is the underlying idea behind customer/account lookup and reducing unnecessary fields in a result. Amounts are Decimal128, never JS/Java binary floating point.

## 4. Update one and multiple documents
**Concept:** `$set` changes selected fields; `updateMany` applies a matching operation to many documents. Do not edit a completed transaction through normal application APIs.
```javascript
db.customers.updateOne({customerId:"CUS1001"},{$set:{address:"Jaipur, Rajasthan (updated for CRT)",updatedAt:new Date()}})
db.accounts.updateMany({customerId:"CUS1001",status:"ACTIVE"},{$set:{currency:"INR"}})
```
The app only permits edits to customer contact details and account status subject to rules. `updateMany` above sets an already-valid currency on the customer's accounts; avoid bulk balance modifications.

## 5. Delete one (application safety rule)
**Concept:** `deleteOne` removes a single matching document. FINOVA's HTTP DELETE deactivates a customer rather than physically removing it; it refuses while active accounts exist. This preserves audit history.
```javascript
// Inspect safely; do not delete a customer with linked accounts.
db.accounts.find({customerId:"CUS9001"})
// Only after checking it has no accounts and it is a practice record:
db.customers.deleteOne({customerId:"CUS9001"})
```
Transactions are audit records and have no ordinary update/delete endpoint.

## 6. Sort and limit
**Concept:** Sort descending by date and limit result count.
```javascript
db.transactions.find({}, {_id:0,referenceNumber:1,type:1,amount:1,createdAt:1}).sort({createdAt:-1}).limit(5)
```
The dashboard uses the equivalent server-side newest-first query for recent transactions.

## 7. Comparison operators
**Concept:** `$gt`, `$gte`, `$lt`, `$lte`, `$in`, `$ne` compare values.
```javascript
db.accounts.find({balance:{$gt:NumberDecimal("50000")}})
db.accounts.find({balance:{$gte:NumberDecimal("20000"),$lte:NumberDecimal("80000")}})
db.transactions.find({type:{$in:["DEPOSIT","TRANSFER"]}})
db.customers.find({status:{$ne:"INACTIVE"}})
db.transactions.find({createdAt:{$lt:new Date()}})
```
These operators model balance bands, eligible account types and date-based history. Currency amount predicates must use `NumberDecimal`.

## 8. Logical operators `$and` and `$or`
**Concept:** Combine multiple conditions explicitly.
```javascript
db.accounts.find({$and:[{status:"ACTIVE"},{balance:{$gte:NumberDecimal("10000")}}]})
db.transactions.find({$or:[{sourceAccountNumber:"FV100000000001"},{destinationAccountNumber:"FV100000000001"}]})
```
Account history includes transactions where the account appears as either the source or destination.

## 9. Count and distinct
**Concept:** `countDocuments` counts matching documents; `distinct` retrieves unique field values.
```javascript
db.customers.countDocuments({status:"ACTIVE"})
db.accounts.countDocuments({})
db.transactions.distinct("type")
db.accounts.distinct("accountType")
```
These power admin overview figures and transaction/account type filters.

## 10. Indexes and explain execution stats
**Concept:** Indexes speed filters/sorts; unique indexes enforce identifiers and normalized email uniqueness. View them and explain query execution:
```javascript
db.customers.getIndexes()
db.accounts.getIndexes()
db.transactions.getIndexes()
db.transactions.find({sourceAccountNumber:"FV100000000001"}).sort({createdAt:-1}).explain("executionStats")
```
Look for `IXSCAN` and `totalDocsExamined`; compare with an unindexed predicate such as `{description:/academic/i}` and see a `COLLSCAN`. FINOVA declares unique customer ID/email, account number, transaction reference, idempotency key, and account/date history indexes.

## 11. Aggregation: match, group, sort, project
**Concept:** Pipelines transform records stage by stage. `$match` filters, `$group` summarizes, `$sort` orders, `$project` shapes output.
```javascript
db.transactions.aggregate([
 {$match:{status:"SUCCESS"}},
 {$group:{_id:"$type",transactionCount:{$sum:1},totalAmount:{$sum:"$amount"}}},
 {$sort:{totalAmount:-1}},
 {$project:{_id:0,type:"$_id",transactionCount:1,totalAmount:1}}
])
```
Returns successful transaction totals by type. This demonstrates the same source records behind dashboard totals.

## 12. `$lookup` customer + accounts and `$unwind`
**Concept:** `$lookup` joins on matching fields; `$unwind` emits one result per matched array element.
```javascript
db.customers.aggregate([
 {$lookup:{from:"accounts",localField:"customerId",foreignField:"customerId",as:"accounts"}},
 {$unwind:{path:"$accounts",preserveNullAndEmptyArrays:true}},
 {$project:{_id:0,customerId:1,fullName:1,email:1,accountNumber:"$accounts.accountNumber",accountType:"$accounts.accountType",balance:"$accounts.balance",accountStatus:"$accounts.status"}},
 {$sort:{customerId:1}}
])
```
This is a relational-style view useful for customer account portfolios, while the app stores customers and accounts separately.

## 13. Transaction history by date (BSON Date)
**Concept:** Query true BSON `Date` fields with inclusive date boundaries.
```javascript
const start = new Date(); start.setDate(start.getDate()-7); start.setHours(0,0,0,0);
db.transactions.find({createdAt:{$gte:start,$lte:new Date()}}).sort({createdAt:-1})
```
This underlies date-range transaction history filters. The API accepts ISO-8601 timestamps in `from` and `to` query parameters.

## 14. Schema validation
**Concept:** `$jsonSchema` rules can enforce BSON types and required fields at the database boundary.
```bash
mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/validation.js
```
Inspect a validator with `db.getCollectionInfos({name:"accounts"})`. The script requires Decimal128 balances (`bsonType: "decimal"`), valid enums and date fields. Apply it after backend startup created all collections. A server-side validator complements Bean Validation and is not a replacement for service-level business rules.

## 15. Replica-set transaction demonstration
**Concept:** A MongoDB multi-document transaction guarantees transfer debit, credit and transaction record commit/rollback together.
```javascript
rs.status() // must show PRIMARY
```
FINOVA's `/api/transactions/transfer` uses Spring `@Transactional` and a `MongoTransactionManager`; it conditionally debits only when balance is sufficient, credits only an ACTIVE destination, then inserts one record with both account numbers. Force a destination update failure in a controlled test and verify the source debit is rolled back. Transactions need a replica set even for a single local mongod; see `README.md` startup commands. A standalone server will reject transactional operations.

## 16. Manual seed
Use `database/seed.js` only if you want manual inserts instead of the Spring seed runner:
```bash
mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/seed.js
```
The script is guarded by an existing-customer check. It inserts fictional customers/accounts with Decimal128 balances and BSON dates, plus sample records. Never run over a populated database. The backend's own startup seed creates 5 customers, 6 accounts and 18 transactions once.
