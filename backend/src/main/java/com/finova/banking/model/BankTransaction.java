package com.finova.banking.model;
import java.math.BigDecimal; import java.time.Instant;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.index.CompoundIndex; import org.springframework.data.mongodb.core.index.Indexed; import org.springframework.data.mongodb.core.mapping.Document; import org.springframework.data.mongodb.core.mapping.Field; import org.springframework.data.mongodb.core.mapping.FieldType;
@Document("transactions")
@CompoundIndex(name="account_created_idx", def="{ 'sourceAccountNumber': 1, 'createdAt': -1 }")
@CompoundIndex(name="destination_created_idx", def="{ 'destinationAccountNumber': 1, 'createdAt': -1 }")
public class BankTransaction {
 @Id private String id; @Indexed(unique=true,name="transaction_reference_unique") private String referenceNumber; @Indexed private String type; @Indexed private String sourceAccountNumber; @Indexed private String destinationAccountNumber;
 @Field(targetType=FieldType.DECIMAL128) private BigDecimal amount; private String currency="INR"; private String status="SUCCESS"; private String description; @Indexed(unique=true, sparse=true,name="idempotency_unique") private String idempotencyKey; @Indexed private Instant createdAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getReferenceNumber(){return referenceNumber;} public void setReferenceNumber(String v){referenceNumber=v;}
 public String getType(){return type;} public void setType(String v){type=v;} public String getSourceAccountNumber(){return sourceAccountNumber;} public void setSourceAccountNumber(String v){sourceAccountNumber=v;}
 public String getDestinationAccountNumber(){return destinationAccountNumber;} public void setDestinationAccountNumber(String v){destinationAccountNumber=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public String getCurrency(){return currency;} public void setCurrency(String v){currency=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getIdempotencyKey(){return idempotencyKey;} public void setIdempotencyKey(String v){idempotencyKey=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
