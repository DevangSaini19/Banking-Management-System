package com.finova.banking.config;
import org.springframework.context.annotation.*; import org.springframework.data.mongodb.MongoDatabaseFactory; import org.springframework.data.mongodb.MongoTransactionManager; import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class MongoConfig {
 @Bean MongoTransactionManager transactionManager(MongoDatabaseFactory factory){return new MongoTransactionManager(factory);}
 @Bean WebMvcConfigurer corsConfigurer(@org.springframework.beans.factory.annotation.Value("${finova.frontend-origin}") String origin){return new WebMvcConfigurer(){@Override public void addCorsMappings(CorsRegistry registry){registry.addMapping("/api/**").allowedOrigins(origin).allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS").allowedHeaders("*");}};}
}
