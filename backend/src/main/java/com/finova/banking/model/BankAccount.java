package com.finova.banking.model;
import java.math.BigDecimal; import java.time.Instant;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.index.Indexed; import org.springframework.data.mongodb.core.mapping.Document; import org.springframework.data.mongodb.core.mapping.Field; import org.springframework.data.mongodb.core.mapping.FieldType;
@Document("accounts")
public class BankAccount {
 @Id private String id; @Indexed(unique=true,name="account_number_unique") private String accountNumber; @Indexed private String customerId; private String accountType;
 @Field(targetType=FieldType.DECIMAL128) private BigDecimal balance=BigDecimal.ZERO;
 private String currency="INR"; private String status="ACTIVE"; private Instant createdAt=Instant.now(); private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getAccountNumber(){return accountNumber;} public void setAccountNumber(String v){accountNumber=v;}
 public String getCustomerId(){return customerId;} public void setCustomerId(String v){customerId=v;} public String getAccountType(){return accountType;} public void setAccountType(String v){accountType=v;}
 public BigDecimal getBalance(){return balance;} public void setBalance(BigDecimal v){balance=v;} public String getCurrency(){return currency;} public void setCurrency(String v){currency=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
