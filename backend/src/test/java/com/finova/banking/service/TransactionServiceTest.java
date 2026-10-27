package com.finova.banking.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import com.finova.banking.dto.MoneyRequest;
import com.finova.banking.exception.ApiException;
import com.finova.banking.model.BankAccount;
import com.finova.banking.repository.AccountRepository;
import com.finova.banking.repository.TransactionRepository;

class TransactionServiceTest {
 @Test void oversizedWithdrawalFailsWithoutWritingTransaction(){
  MongoTemplate mongo=mock(MongoTemplate.class);AccountRepository accounts=mock(AccountRepository.class);TransactionRepository txns=mock(TransactionRepository.class);
  BankAccount account=new BankAccount();account.setAccountNumber("FV-TEST");account.setStatus("ACTIVE");account.setBalance(new BigDecimal("10.00"));
  when(txns.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());when(accounts.findByAccountNumber("FV-TEST")).thenReturn(Optional.of(account));
  when(mongo.findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(BankAccount.class))).thenReturn(null);
  TransactionService service=new TransactionService(mongo,accounts,txns);
  ApiException error=assertThrows(ApiException.class,()->service.withdraw(new MoneyRequest("FV-TEST",new BigDecimal("11.00"),"test","test-key")));
  assertTrue(error.getMessage().contains("Insufficient funds"));verify(txns,never()).save(any());
 }
 @Test void transferToSameAccountIsRejected(){
  TransactionService service=new TransactionService(mock(MongoTemplate.class),mock(AccountRepository.class),mock(TransactionRepository.class));
  ApiException error=assertThrows(ApiException.class,()->service.transfer(new com.finova.banking.dto.TransferRequest("FV-A","FV-A",BigDecimal.ONE,"same","same-key")));
  assertTrue(error.getMessage().contains("different"));
 }
}
