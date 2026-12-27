package com.example.tickets.health;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    public record Health(String status, String database) {
    }

    private final DatabaseProbe database;

    public HealthController(DatabaseProbe database) {
        this.database = database;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Health> health() {
        if (database.isUp()) {
            return ResponseEntity.ok(new Health("UP", "UP"));
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Health("UP", "DOWN"));
    }
}
