package com.finova.banking.controller;
import java.util.*;import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import com.finova.banking.dto.*;import com.finova.banking.service.AccountService;
@RestController @RequestMapping("/api/accounts") public class AccountController {
 private final AccountService service;public AccountController(AccountService s){service=s;}
 @PostMapping public ResponseEntity<AccountView> create(@Valid @RequestBody AccountRequest r){return ResponseEntity.status(201).body(AccountView.from(service.create(r)));}
 @GetMapping public List<AccountView> list(@RequestParam(required=false) String search){return service.list(search).stream().map(AccountView::from).toList();}
 @GetMapping("/{id}") public AccountView get(@PathVariable String id){return AccountView.from(service.get(id));}
 @GetMapping("/{id}/balance") public Map<String,Object> balance(@PathVariable String id){AccountView a=AccountView.from(service.get(id));return Map.of("accountNumber",a.accountNumber(),"balance",a.balance(),"currency",a.currency());}
 @GetMapping("/customer/{customerId}") public List<AccountView> byCustomer(@PathVariable String customerId){return service.byCustomer(customerId).stream().map(AccountView::from).toList();}
 @PatchMapping("/{id}/status") public AccountView status(@PathVariable String id,@RequestBody Map<String,String> body){return AccountView.from(service.status(id,body.getOrDefault("status","")));}
}
