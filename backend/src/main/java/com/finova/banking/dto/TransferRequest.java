package com.finova.banking.dto;
import java.math.BigDecimal; import jakarta.validation.constraints.*;
public record TransferRequest(@NotBlank String sourceAccountNumber,@NotBlank String destinationAccountNumber,@NotNull @DecimalMin(value="0.01") @Digits(integer=12,fraction=2) BigDecimal amount,@Size(max=200) String description,@NotBlank @Size(max=100) String idempotencyKey){}
