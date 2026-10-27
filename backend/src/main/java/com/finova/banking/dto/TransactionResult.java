package com.finova.banking.dto;
import java.math.BigDecimal; import java.time.Instant;
public record TransactionResult(String id,String referenceNumber,String type,BigDecimal amount,String currency,String status,String sourceAccountNumber,String destinationAccountNumber,String description,Instant createdAt,BigDecimal sourceBalance,BigDecimal destinationBalance){}
