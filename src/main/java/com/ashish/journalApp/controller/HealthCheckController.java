package com.ashish.journalApp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
@Slf4j
public class HealthCheckController {

    private final MongoTemplate mongoTemplate;

    @GetMapping("/health-check")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            mongoTemplate.executeCommand("{ ping: 1 }");
            response.put("status", "UP");
            response.put("database", "CONNECTED");
            response.put("timestamp", LocalDateTime.now());
            log.debug("Health check passed: MongoDB ping succeeded");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Health check failed: MongoDB unreachable", e);
            response.put("status", "DOWN");
            response.put("database", "DISCONNECTED");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
    }
}