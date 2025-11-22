package com.syssage.SysSageBackend.dto;

import com.syssage.SysSageBackend.entity.Metric;

import java.time.LocalDateTime;

public class MetricResponse {
    private Long id;
    private Double cpuUsage;
    private Double memoryUsage;
    private Long memoryTotal;
    private Double diskUsage;
    private Long diskTotal;
    private Long networkIn;
    private Long networkOut;
    private Double loadAverage;
    private Long uptime;
    private LocalDateTime timestamp;

    public MetricResponse(Metric metric) {
        this.id = metric.getId();
        this.cpuUsage = metric.getCpuUsage();
        this.memoryUsage = metric.getMemoryUsage();
        this.memoryTotal = metric.getMemoryTotal();
        this.diskUsage = metric.getDiskUsage();
        this.diskTotal = metric.getDiskTotal();
        this.networkIn = metric.getNetworkIn();
        this.networkOut = metric.getNetworkOut();
        this.loadAverage = metric.getLoadAverage();
        this.uptime = metric.getUptime();
        this.timestamp = metric.getTimestamp();
    }

    public MetricResponse() {
    }

    public MetricResponse(Long id, Double cpuUsage, Double memoryUsage, Long memoryTotal, Double diskUsage, Long diskTotal, Long networkIn, Long networkOut, Double loadAverage, Long uptime, LocalDateTime timestamp) {
        this.id = id;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.memoryTotal = memoryTotal;
        this.diskUsage = diskUsage;
        this.diskTotal = diskTotal;
        this.networkIn = networkIn;
        this.networkOut = networkOut;
        this.loadAverage = loadAverage;
        this.uptime = uptime;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public Long getMemoryTotal() {
        return memoryTotal;
    }

    public void setMemoryTotal(Long memoryTotal) {
        this.memoryTotal = memoryTotal;
    }

    public Double getDiskUsage() {
        return diskUsage;
    }

    public void setDiskUsage(Double diskUsage) {
        this.diskUsage = diskUsage;
    }

    public Long getDiskTotal() {
        return diskTotal;
    }

    public void setDiskTotal(Long diskTotal) {
        this.diskTotal = diskTotal;
    }

    public Long getNetworkIn() {
        return networkIn;
    }

    public void setNetworkIn(Long networkIn) {
        this.networkIn = networkIn;
    }

    public Long getNetworkOut() {
        return networkOut;
    }

    public void setNetworkOut(Long networkOut) {
        this.networkOut = networkOut;
    }

    public Double getLoadAverage() {
        return loadAverage;
    }

    public void setLoadAverage(Double loadAverage) {
        this.loadAverage = loadAverage;
    }

    public Long getUptime() {
        return uptime;
    }

    public void setUptime(Long uptime) {
        this.uptime = uptime;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
