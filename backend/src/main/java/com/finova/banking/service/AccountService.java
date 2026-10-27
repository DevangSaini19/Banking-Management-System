package com.finova.banking.service;
import java.math.BigDecimal; import java.time.Instant; import java.util.*; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import com.finova.banking.dto.AccountRequest; import com.finova.banking.exception.ApiException; import com.finova.banking.model.*; import com.finova.banking.repository.*;
@Service public class AccountService {
 private final AccountRepository accounts;private final CustomerRepository customers;
 public AccountService(AccountRepository a,CustomerRepository c){accounts=a;customers=c;}
 public List<BankAccount> list(String q){if(q==null||q.isBlank())return accounts.findAll();return accounts.findByAccountNumberContaining(q.trim());}
 public BankAccount get(String id){return accounts.findById(id).or(()->accounts.findByAccountNumber(id)).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Account not found."));}
 public List<BankAccount> byCustomer(String customerId){return accounts.findByCustomerId(customerId);}
 public BankAccount create(AccountRequest request){Customer customer=customers.findByCustomerId(request.customerId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Customer not found."));if(!"ACTIVE".equals(customer.getStatus()))throw new ApiException(HttpStatus.CONFLICT,"Inactive customers cannot open accounts.");BankAccount a=new BankAccount();a.setAccountNumber("FV"+System.currentTimeMillis()+String.format("%04d",new Random().nextInt(10000)));a.setCustomerId(customer.getCustomerId());a.setAccountType(request.accountType());a.setBalance(BigDecimal.ZERO);return accounts.save(a);}
 public BankAccount status(String id,String status){if(!List.of("ACTIVE","INACTIVE").contains(status))throw new ApiException(HttpStatus.BAD_REQUEST,"Status must be ACTIVE or INACTIVE.");BankAccount a=get(id);if("INACTIVE".equals(status)&&a.getBalance().compareTo(BigDecimal.ZERO)>0)throw new ApiException(HttpStatus.CONFLICT,"An account with a positive balance cannot be deactivated.");a.setStatus(status);a.setUpdatedAt(Instant.now());return accounts.save(a);}
}
