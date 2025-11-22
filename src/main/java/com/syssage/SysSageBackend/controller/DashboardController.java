package com.syssage.SysSageBackend.controller;

import com.syssage.SysSageBackend.dto.ApiResponse;
import com.syssage.SysSageBackend.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ResponseEntity<?> getDashboardOverview(Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> response = dashboardService.getDashboardOverview(userId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to fetch dashboard data: " + e.getMessage()));
        }
    }

    @GetMapping("/machine/{machineId}/metrics")
    public ResponseEntity<?> getMachineMetrics(@PathVariable Long machineId,
                                               @RequestParam(defaultValue = "24") int hours,
                                               Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> result = dashboardService.getMachineMetrics(machineId, hours, userId);

            boolean success = (Boolean) result.get("success");

            if (success) {
                return ResponseEntity.ok(result);
            } else {
                String message = (String) result.get("message");
                if ("Machine not found".equals(message)) {
                    return ResponseEntity.notFound().build();
                } else if ("Access denied".equals(message)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, message));
                } else {
                    return ResponseEntity.badRequest().body(new ApiResponse(false, message));
                }
            }

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to fetch machine metrics: " + e.getMessage()));
        }
    }
}