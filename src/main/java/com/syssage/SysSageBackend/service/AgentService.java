package com.syssage.SysSageBackend.service;

import com.syssage.SysSageBackend.config.JwtUtil;
import com.syssage.SysSageBackend.entity.User;
import com.syssage.SysSageBackend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AgentService {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public AgentService(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    public Map<String, Object> refreshAgentToken(String authHeader) {
        Map<String, Object> result = new HashMap<>();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            result.put("success", false);
            result.put("message", "Agent refresh token required");
            return result;
        }

        String refreshToken = authHeader.substring(7);

        // Validate agent refresh token
        if (!jwtUtil.isValidTokenType(refreshToken, "agent_refresh")) {
            result.put("success", false);
            result.put("message", "Invalid agent refresh token");
            return result;
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String machineName = jwtUtil.getMachineNameFromToken(refreshToken);

        // Verify user exists and is active
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            result.put("success", false);
            result.put("message", "User not found");
            return result;
        }

        User user = userOpt.get();
        if (!user.getIsActive()) {
            result.put("success", false);
            result.put("message", "Account is deactivated");
            return result;
        }

        // Generate new agent token
        String newAgentToken = jwtUtil.generateAgentToken(userId, machineName);

        result.put("success", true);
        result.put("message", "Agent token refreshed successfully");
        result.put("agentToken", newAgentToken);

        return result;
    }
}
