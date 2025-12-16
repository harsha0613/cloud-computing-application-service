package com.ecommerce.applicationservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping("/fallback/application-service")
    public ResponseEntity<?> fallbackApp() {
        return ResponseEntity.status(503).body("App service down");
    }
}