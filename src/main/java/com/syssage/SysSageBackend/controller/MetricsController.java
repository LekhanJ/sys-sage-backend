package com.syssage.SysSageBackend.controller;

import com.syssage.SysSageBackend.dto.ApiResponse;
import com.syssage.SysSageBackend.dto.MetricSubmissionRequest;
import com.syssage.SysSageBackend.service.MetricsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/metrics")
@CrossOrigin(origins = "*")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitMetrics(@RequestBody MetricSubmissionRequest request, HttpServletRequest httpRequest) {
        try {
            // Get user ID and machine name from request attributes (set by JWT filter)
            Long userId = (Long) httpRequest.getAttribute("userId");
            String machineName = (String) httpRequest.getAttribute("machineName");

            if (userId == null || machineName == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid agent token"));
            }

            metricsService.submitMetrics(request, userId, machineName);

            return ResponseEntity.ok(new ApiResponse(true, "Metrics received successfully"));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to save metrics: " + e.getMessage()));
        }
    }
}