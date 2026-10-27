package com.finova.banking.repository;
import java.util.*; import org.springframework.data.mongodb.repository.MongoRepository; import com.finova.banking.model.BankAccount;
public interface AccountRepository extends MongoRepository<BankAccount,String>{ Optional<BankAccount> findByAccountNumber(String number); List<BankAccount> findByCustomerId(String customerId); List<BankAccount> findByAccountNumberContaining(String query); long countByStatus(String status); }
