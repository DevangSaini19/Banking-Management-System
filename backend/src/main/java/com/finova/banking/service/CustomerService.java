package com.finova.banking.service;
import java.time.Instant; import java.util.*; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import com.finova.banking.dto.CustomerRequest; import com.finova.banking.exception.ApiException; import com.finova.banking.model.Customer; import com.finova.banking.repository.*;
@Service public class CustomerService {
 private final CustomerRepository customers; private final AccountRepository accounts;
 public CustomerService(CustomerRepository c,AccountRepository a){customers=c;accounts=a;}
 public List<Customer> list(String q){if(q==null||q.isBlank())return customers.findAll();String s=q.trim();return customers.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrCustomerIdContainingIgnoreCase(s,s,s);}
 public Customer get(String id){return customers.findById(id).or(()->customers.findByCustomerId(id)).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Customer not found."));}
 public Customer create(CustomerRequest r){Customer c=new Customer();c.setCustomerId("CUS"+UUID.randomUUID().toString().replace("-","").substring(0,8).toUpperCase());c.setFullName(r.fullName().trim());c.setEmail(r.email());c.setPhone(r.phone().trim());c.setAddress(r.address().trim());return customers.save(c);}
 public Customer update(String id,CustomerRequest r){Customer c=get(id);c.setFullName(r.fullName().trim());c.setEmail(r.email());c.setPhone(r.phone().trim());c.setAddress(r.address().trim());c.setUpdatedAt(Instant.now());return customers.save(c);}
 public Customer deactivate(String id){Customer c=get(id);if(accounts.findByCustomerId(c.getCustomerId()).stream().anyMatch(a->"ACTIVE".equals(a.getStatus())))throw new ApiException(HttpStatus.CONFLICT,"Deactivate this customer's active accounts before deactivating the customer.");c.setStatus("INACTIVE");c.setUpdatedAt(Instant.now());return customers.save(c);}
}
