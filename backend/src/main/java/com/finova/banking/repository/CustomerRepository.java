package com.finova.banking.repository;
import java.util.*; import org.springframework.data.mongodb.repository.MongoRepository; import com.finova.banking.model.Customer;
public interface CustomerRepository extends MongoRepository<Customer,String>{ Optional<Customer> findByCustomerId(String id); Optional<Customer> findByEmail(String email); List<Customer> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrCustomerIdContainingIgnoreCase(String name,String email,String customerId); }
