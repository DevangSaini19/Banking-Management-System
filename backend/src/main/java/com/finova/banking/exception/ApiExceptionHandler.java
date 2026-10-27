package com.finova.banking.exception;
import java.util.*; import org.springframework.dao.DuplicateKeyException; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(ApiException.class) ResponseEntity<Map<String,Object>> api(ApiException e){return ResponseEntity.status(e.getStatus()).body(Map.of("message",e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException e){Map<String,String> errors=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->errors.put(x.getField(),x.getDefaultMessage()));return ResponseEntity.badRequest().body(Map.of("message","Please check the submitted fields.","errors",errors));}
 @ExceptionHandler(DuplicateKeyException.class) ResponseEntity<Map<String,Object>> duplicate(){return ResponseEntity.status(409).body(Map.of("message","A unique identifier or idempotency key already exists."));}
 @ExceptionHandler(Exception.class) ResponseEntity<Map<String,Object>> unexpected(Exception e){return ResponseEntity.status(500).body(Map.of("message",e.getMessage()==null?"Unexpected server error":e.getMessage()));}
}
