package com.finova.banking.dto;
import java.time.Instant; import com.finova.banking.model.Customer;
public record CustomerView(String id,String customerId,String fullName,String email,String phone,String address,String status,Instant createdAt,Instant updatedAt){public static CustomerView from(Customer c){return new CustomerView(c.getId(),c.getCustomerId(),c.getFullName(),c.getEmail(),c.getPhone(),c.getAddress(),c.getStatus(),c.getCreatedAt(),c.getUpdatedAt());}}
