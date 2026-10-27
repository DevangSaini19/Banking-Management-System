package com.finova.banking.controller;
import java.util.*;import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import com.finova.banking.dto.*;import com.finova.banking.service.CustomerService;
@RestController @RequestMapping("/api/customers") public class CustomerController {
 private final CustomerService service;public CustomerController(CustomerService s){service=s;}
 @PostMapping public ResponseEntity<CustomerView> create(@Valid @RequestBody CustomerRequest r){return ResponseEntity.status(201).body(CustomerView.from(service.create(r)));}
 @GetMapping public List<CustomerView> list(@RequestParam(required=false) String search){return service.list(search).stream().map(CustomerView::from).toList();}
 @GetMapping("/{id}") public CustomerView get(@PathVariable String id){return CustomerView.from(service.get(id));}
 @PutMapping("/{id}") public CustomerView update(@PathVariable String id,@Valid @RequestBody CustomerRequest r){return CustomerView.from(service.update(id,r));}
 @PatchMapping("/{id}") public CustomerView patch(@PathVariable String id,@Valid @RequestBody CustomerRequest r){return CustomerView.from(service.update(id,r));}
 @DeleteMapping("/{id}") public CustomerView deactivate(@PathVariable String id){return CustomerView.from(service.deactivate(id));}
}
