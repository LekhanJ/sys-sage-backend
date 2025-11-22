package com.syssage.SysSageBackend.controller;

import com.syssage.SysSageBackend.dto.ApiResponse;
import com.syssage.SysSageBackend.service.AgentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "*")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAgentToken(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            Map<String, Object> result = agentService.refreshAgentToken(authHeader);

            boolean success = (Boolean) result.get("success");

            if (success) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(new ApiResponse(false, (String) result.get("message")));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Agent token refresh failed: " + e.getMessage()));
        }
    }
}