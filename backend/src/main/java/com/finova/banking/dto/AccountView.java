package com.finova.banking.dto;
import java.math.BigDecimal; import java.time.Instant; import com.finova.banking.model.BankAccount;
public record AccountView(String id,String accountNumber,String customerId,String accountType,BigDecimal balance,String currency,String status,Instant createdAt,Instant updatedAt){public static AccountView from(BankAccount a){return new AccountView(a.getId(),a.getAccountNumber(),a.getCustomerId(),a.getAccountType(),a.getBalance(),a.getCurrency(),a.getStatus(),a.getCreatedAt(),a.getUpdatedAt());}}
