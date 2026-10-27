package com.finova.banking.controller;
import java.util.*;import org.springframework.web.bind.annotation.*;import com.finova.banking.service.DashboardService;import com.finova.banking.dto.TransactionView;
@RestController @RequestMapping("/api/dashboard") public class DashboardController {
 private final DashboardService service;public DashboardController(DashboardService s){service=s;}
 @GetMapping("/summary") public Map<String,Object> summary(){return service.summary();}
 @GetMapping("/transactions") public Map<String,Object> transactions(){return Map.of("recent",service.recent().stream().map(TransactionView::from).toList(),"activity",service.activity());}
}
