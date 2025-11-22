package com.syssage.SysSageBackend.controller;

import com.syssage.SysSageBackend.dto.AddSystemRequest;
import com.syssage.SysSageBackend.dto.ApiResponse;
import com.syssage.SysSageBackend.dto.UpdateSystemRequest;
import com.syssage.SysSageBackend.service.SystemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/systems")
@CrossOrigin(origins = "*")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @PostMapping("/add")
    public ResponseEntity<?> addSystem(@RequestBody AddSystemRequest request, Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> response = systemService.addSystem(request, userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to add system: " + e.getMessage()));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<?> listSystems(Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> response = systemService.listSystems(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to fetch systems: " + e.getMessage()));
        }
    }

    @PutMapping("/{machineId}")
    public ResponseEntity<?> updateSystem(@PathVariable Long machineId, @RequestBody UpdateSystemRequest request, Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> response = systemService.updateSystem(machineId, request, userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to update system: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{machineId}")
    public ResponseEntity<?> deleteSystem(@PathVariable Long machineId, Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            systemService.deleteSystem(machineId, userId);
            return ResponseEntity.ok(new ApiResponse(true, "System deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to delete system: " + e.getMessage()));
        }
    }

    @PostMapping("/{machineId}/regenerate-tokens")
    public ResponseEntity<?> regenerateTokens(@PathVariable Long machineId, Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> response = systemService.regenerateTokens(machineId, userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Failed to regenerate tokens: " + e.getMessage()));
        }
    }
}