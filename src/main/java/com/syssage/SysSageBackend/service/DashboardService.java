package com.syssage.SysSageBackend.service;

import com.syssage.SysSageBackend.dto.MachineResponse;
import com.syssage.SysSageBackend.dto.MetricResponse;
import com.syssage.SysSageBackend.entity.Machine;
import com.syssage.SysSageBackend.entity.Metric;
import com.syssage.SysSageBackend.repository.MachineRepository;
import com.syssage.SysSageBackend.repository.MetricRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final MachineRepository machineRepository;
    private final MetricRepository metricRepository;

    public DashboardService(MachineRepository machineRepository, MetricRepository metricRepository) {
        this.machineRepository = machineRepository;
        this.metricRepository = metricRepository;
    }

    public Map<String, Object> getDashboardOverview(Long userId) {
        List<Machine> machines = machineRepository.findByUserId(userId);
        List<MachineResponse> machineResponses = machines.stream()
                .map(MachineResponse::new)
                .collect(Collectors.toList());

        // Get recent metrics for overview
        List<Metric> recentMetrics = metricRepository.findByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("totalMachines", machines.size());
        response.put("activeMachines", machines.stream().filter(Machine::getIsActive).count());
        response.put("machines", machineResponses);
        response.put("recentMetricsCount", recentMetrics.size());

        return response;
    }

    public Map<String, Object> getMachineMetrics(Long machineId, int hours, Long userId) {
        // Verify machine belongs to user
        Optional<Machine> machineOpt = machineRepository.findById(machineId);
        if (!machineOpt.isPresent()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "Machine not found");
            return result;
        }

        Machine machine = machineOpt.get();
        if (!machine.getUser().getId().equals(userId)) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "Access denied");
            return result;
        }

        // Get metrics for the specified time period
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        List<Metric> metrics = metricRepository.findByMachineIdAndTimestampAfter(machineId, startTime);

        List<MetricResponse> metricResponses = metrics.stream()
                .map(MetricResponse::new)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("machine", new MachineResponse(machine));
        response.put("metrics", metricResponses);
        response.put("timeRange", hours + " hours");

        return response;
    }
}