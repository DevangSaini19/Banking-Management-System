// Optional manual seed. ApplicationRunner seeds automatically on an empty database.
// Run once only: mongosh "mongodb://localhost:27017/finova_banking?replicaSet=rs0" database/seed.js
if (db.customers.countDocuments() > 0) { print("Customers exist; refusing to duplicate seed data."); } else {
 const now = new Date();
 db.customers.insertMany([
  {customerId:"CUS1001",fullName:"Aarav Sharma",email:"aarav@example.com",phone:"9876543210",address:"Jaipur, Rajasthan",status:"ACTIVE",createdAt:now,updatedAt:now},
  {customerId:"CUS1002",fullName:"Ananya Mehta",email:"ananya@example.com",phone:"9876543211",address:"Ajmer, Rajasthan",status:"ACTIVE",createdAt:now,updatedAt:now},
  {customerId:"CUS1003",fullName:"Kabir Singh",email:"kabir@example.com",phone:"9876543212",address:"Jodhpur, Rajasthan",status:"ACTIVE",createdAt:now,updatedAt:now},
  {customerId:"CUS1004",fullName:"Diya Patel",email:"diya@example.com",phone:"9876543213",address:"Udaipur, Rajasthan",status:"ACTIVE",createdAt:now,updatedAt:now},
  {customerId:"CUS1005",fullName:"Vivaan Joshi",email:"vivaan@example.com",phone:"9876543214",address:"Kota, Rajasthan",status:"ACTIVE",createdAt:now,updatedAt:now}
 ]);
 db.accounts.insertMany([
  {accountNumber:"FV100000000001",customerId:"CUS1001",accountType:"SAVINGS",balance:NumberDecimal("48500.00"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now},
  {accountNumber:"FV100000000002",customerId:"CUS1001",accountType:"CURRENT",balance:NumberDecimal("12000.00"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now},
  {accountNumber:"FV100000000003",customerId:"CUS1002",accountType:"SAVINGS",balance:NumberDecimal("76250.50"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now},
  {accountNumber:"FV100000000004",customerId:"CUS1003",accountType:"SAVINGS",balance:NumberDecimal("23500.00"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now},
  {accountNumber:"FV100000000005",customerId:"CUS1004",accountType:"CURRENT",balance:NumberDecimal("91800.00"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now},
  {accountNumber:"FV100000000006",customerId:"CUS1005",accountType:"SAVINGS",balance:NumberDecimal("34750.00"),currency:"INR",status:"ACTIVE",createdAt:now,updatedAt:now}
 ]);
 const refs=[]; for(let i=1;i<=18;i++){const type=["DEPOSIT","WITHDRAWAL","TRANSFER"][(i-1)%3];const a="FV10000000000"+(((i-1)%6)+1);const b="FV10000000000"+((i%6)+1);refs.push({referenceNumber:`TXN-DEMO-${String(i).padStart(4,"0")}`,type,sourceAccountNumber:type==="DEPOSIT"?null:a,destinationAccountNumber:type==="WITHDRAWAL"?null:b,amount:NumberDecimal((250+i*425).toFixed(2)),currency:"INR",status:"SUCCESS",description:"Fictional academic demo activity",createdAt:new Date(now.getTime()-i*3600000)});}
 db.transactions.insertMany(refs); print("Inserted 5 customers, 6 accounts and 18 demo transactions.");
}
