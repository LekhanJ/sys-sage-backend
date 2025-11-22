package com.syssage.SysSageBackend.dto;

import com.syssage.SysSageBackend.entity.Machine;

import java.time.LocalDateTime;

public class MachineResponse {
    private Long id;
    private String machineName;
    private String displayName;
    private String description;
    private Boolean isActive;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MachineResponse(Machine machine) {
        this.id = machine.getId();
        this.machineName = machine.getMachineName();
        this.displayName = machine.getDisplayName();
        this.description = machine.getDescription();
        this.isActive = machine.getIsActive();
        this.lastSeen = machine.getLastSeen();
        this.createdAt = machine.getCreatedAt();
        this.updatedAt = machine.getUpdatedAt();
    }

    public MachineResponse() {
    }

    public MachineResponse(Long id, String machineName, String displayName, String description, Boolean isActive, LocalDateTime lastSeen, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.machineName = machineName;
        this.displayName = displayName;
        this.description = description;
        this.isActive = isActive;
        this.lastSeen = lastSeen;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
