package com.finova.banking.controller;
import java.time.Instant;import java.util.*;import jakarta.validation.Valid;import org.springframework.data.domain.Page;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import com.finova.banking.dto.*;import com.finova.banking.model.BankTransaction;import com.finova.banking.service.TransactionService;
@RestController @RequestMapping("/api/transactions") public class TransactionController {
 private final TransactionService service;public TransactionController(TransactionService s){service=s;}
 @PostMapping("/deposit") public TransactionResult deposit(@Valid @RequestBody MoneyRequest r){return service.deposit(r);}
 @PostMapping("/withdraw") public TransactionResult withdraw(@Valid @RequestBody MoneyRequest r){return service.withdraw(r);}
 @PostMapping("/transfer") public TransactionResult transfer(@Valid @RequestBody TransferRequest r){return service.transfer(r);}
 @GetMapping public Page<TransactionView> list(@RequestParam(required=false) String type,@RequestParam(required=false) String search,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.search(type,search,from,to,page,size).map(TransactionView::from);}
 @GetMapping("/{id}") public TransactionView get(@PathVariable String id){return TransactionView.from(service.get(id));}
 @GetMapping("/account/{accountNumber}") public List<TransactionView> account(@PathVariable String accountNumber){return service.byAccount(accountNumber).stream().map(TransactionView::from).toList();}
}
