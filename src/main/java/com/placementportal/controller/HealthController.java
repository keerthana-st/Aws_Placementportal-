package com.placementportal.controller;

import com.placementportal.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class HealthController {

    private final DashboardService dashboardService;

    public HealthController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "placementportal",
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/api/public/stats")
    public ResponseEntity<Map<String, Long>> publicStats() {
        return ResponseEntity.ok(dashboardService.getPublicStats());
    }
}
