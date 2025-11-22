package com.syssage.SysSageBackend.service;

import com.syssage.SysSageBackend.config.JwtUtil;
import com.syssage.SysSageBackend.dto.AddSystemRequest;
import com.syssage.SysSageBackend.dto.MachineResponse;
import com.syssage.SysSageBackend.dto.UpdateSystemRequest;
import com.syssage.SysSageBackend.entity.Machine;
import com.syssage.SysSageBackend.entity.User;
import com.syssage.SysSageBackend.repository.MachineRepository;
import com.syssage.SysSageBackend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SystemService {

    private final MachineRepository machineRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public SystemService(MachineRepository machineRepository, UserRepository userRepository, JwtUtil jwtUtil) {
        this.machineRepository = machineRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> addSystem(AddSystemRequest request, Long userId) {
        // Validate request
        if (request.getMachineName() == null || request.getMachineName().trim().isEmpty()) {
            throw new IllegalArgumentException("Machine name is required");
        }

        // Check if machine already exists for this user
        Optional<Machine> existingMachine = machineRepository.findByUserIdAndMachineName(userId, request.getMachineName());
        if (existingMachine.isPresent()) {
            throw new IllegalArgumentException("Machine with this name already exists");
        }

        // Get user
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("User not found");
        }

        // Create new machine
        Machine machine = new Machine();
        machine.setMachineName(request.getMachineName());
        machine.setDisplayName(request.getDisplayName() != null ? request.getDisplayName() : request.getMachineName());
        machine.setDescription(request.getDescription());
        machine.setOperatingSystem(request.getOperatingSystem());
        machine.setUser(userOpt.get());
        machine.setIsActive(true);

        Machine savedMachine = machineRepository.save(machine);

        // Generate agent tokens
        String agentToken = jwtUtil.generateAgentToken(userId, request.getMachineName());
        String agentRefreshToken = jwtUtil.generateAgentRefreshToken(userId, request.getMachineName());

        // Generate the command for the user
        String command = "";
        if (request.getOperatingSystem() != null) {
            switch (request.getOperatingSystem()) {
                case "Windows":
                    command = String.format(
                            "Invoke-WebRequest -Uri https://github.com/yourusername/SysSage-Agent/releases/download/v1.0.0/metrics-agent.jar -OutFile metrics-agent.jar; " +
                                    "java -jar metrics-agent.jar --token=%s --machineName=\"%s\"",
                            agentToken, request.getMachineName()
                    );
                    break;
                case "Linux", "Mac":
                    command = String.format(
                            "curl -LO https://github.com/yourusername/SysSage-Agent/releases/download/v1.0.0/metrics-agent.jar && " +
                                    "java -jar metrics-agent.jar --token=%s --machineName=%s --baseUrl=http://localhost:8080",
                            agentToken, request.getMachineName()
                    );
                    break;
                default:
                    throw new RuntimeException("");
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "System added successfully");
        response.put("machine", new MachineResponse(savedMachine));
        response.put("agentToken", agentToken);
        response.put("agentRefreshToken", agentRefreshToken);
        response.put("command", command);

        return response;
    }

    public Map<String, Object> listSystems(Long userId) {
        List<Machine> machines = machineRepository.findByUserId(userId);
        List<MachineResponse> machineResponses = machines.stream()
                .map(MachineResponse::new)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("machines", machineResponses);

        return response;
    }

    public Map<String, Object> updateSystem(Long machineId, UpdateSystemRequest request, Long userId) {
        Optional<Machine> machineOpt = machineRepository.findById(machineId);
        if (!machineOpt.isPresent()) {
            throw new IllegalArgumentException("Machine not found");
        }

        Machine machine = machineOpt.get();

        // Check if the machine belongs to the current user
        if (!machine.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        // Update machine details
        if (request.getDisplayName() != null) {
            machine.setDisplayName(request.getDisplayName());
        }
        if (request.getDescription() != null) {
            machine.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            machine.setIsActive(request.getIsActive());
        }

        Machine updatedMachine = machineRepository.save(machine);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "System updated successfully");
        response.put("machine", new MachineResponse(updatedMachine));

        return response;
    }

    public void deleteSystem(Long machineId, Long userId) {
        Optional<Machine> machineOpt = machineRepository.findById(machineId);
        if (!machineOpt.isPresent()) {
            throw new IllegalArgumentException("Machine not found");
        }

        Machine machine = machineOpt.get();

        // Check if the machine belongs to the current user
        if (!machine.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        machineRepository.delete(machine);
    }

    public Map<String, Object> regenerateTokens(Long machineId, Long userId) {
        Optional<Machine> machineOpt = machineRepository.findById(machineId);
        if (!machineOpt.isPresent()) {
            throw new IllegalArgumentException("Machine not found");
        }

        Machine machine = machineOpt.get();

        // Check if the machine belongs to the current user
        if (!machine.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        // Generate new agent tokens
        String agentToken = jwtUtil.generateAgentToken(userId, machine.getMachineName());
        String agentRefreshToken = jwtUtil.generateAgentRefreshToken(userId, machine.getMachineName());

        // Generate the new command
        String command = String.format("java -jar metrics-agent.jar --token=%s --machineName=\"%s\"",
                agentToken, machine.getMachineName());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Tokens regenerated successfully");
        response.put("agentToken", agentToken);
        response.put("agentRefreshToken", agentRefreshToken);
        response.put("command", command);

        return response;
    }
}