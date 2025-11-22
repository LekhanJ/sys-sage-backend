package com.syssage.SysSageBackend.service;

import com.syssage.SysSageBackend.dto.MetricSubmissionRequest;
import com.syssage.SysSageBackend.entity.Machine;
import com.syssage.SysSageBackend.entity.Metric;
import com.syssage.SysSageBackend.entity.User;
import com.syssage.SysSageBackend.repository.MachineRepository;
import com.syssage.SysSageBackend.repository.MetricRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class MetricsService {

    private final MetricRepository metricRepository;
    private final MachineRepository machineRepository;

    public MetricsService(MetricRepository metricRepository, MachineRepository machineRepository) {
        this.metricRepository = metricRepository;
        this.machineRepository = machineRepository;
    }

    public void submitMetrics(MetricSubmissionRequest request, Long userId, String machineName) {
        // Find or create machine
        Machine machine = findOrCreateMachine(userId, machineName);

        // Create and save metric
        Metric metric = createMetric(request, machine);
        metricRepository.save(metric);
    }

    private Machine findOrCreateMachine(Long userId, String machineName) {
        Optional<Machine> machineOpt = machineRepository.findByUserIdAndMachineName(userId, machineName);

        if (machineOpt.isPresent()) {
            Machine machine = machineOpt.get();
            // Update last seen
            machine.setLastSeen(LocalDateTime.now());
            return machineRepository.save(machine);
        } else {
            // Create new machine if it doesn't exist
            Machine machine = new Machine();
            machine.setMachineName(machineName);
            machine.setDisplayName(machineName);
            machine.setUser(new User()); // Set user reference
            machine.getUser().setId(userId);
            machine.setIsActive(true);
            machine.setLastSeen(LocalDateTime.now());
            return machineRepository.save(machine);
        }
    }

    private Metric createMetric(MetricSubmissionRequest request, Machine machine) {
        Metric metric = new Metric();
        metric.setCpuUsage(request.getCpuUsage());
        metric.setMemoryUsage(request.getMemoryUsage());
        metric.setMemoryTotal(request.getMemoryTotal());
        metric.setDiskUsage(request.getDiskUsage());
        metric.setDiskTotal(request.getDiskTotal());
        metric.setNetworkIn(request.getNetworkIn());
        metric.setNetworkOut(request.getNetworkOut());
        metric.setLoadAverage(request.getLoadAverage());
        metric.setUptime(request.getUptime());
        metric.setMachine(machine);
        return metric;
    }
}