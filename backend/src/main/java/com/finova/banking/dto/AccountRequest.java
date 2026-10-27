package com.finova.banking.dto;
import jakarta.validation.constraints.*;
public record AccountRequest(@NotBlank String customerId,@NotBlank @Pattern(regexp="SAVINGS|CURRENT") String accountType){}
