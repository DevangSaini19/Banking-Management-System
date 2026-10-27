package com.finova.banking.dto;
import jakarta.validation.constraints.*;
public record CustomerRequest(@NotBlank @Size(max=100) String fullName,@NotBlank @Email @Size(max=160) String email,@NotBlank @Pattern(regexp="[0-9+() -]{7,20}") String phone,@NotBlank @Size(max=240) String address){}
