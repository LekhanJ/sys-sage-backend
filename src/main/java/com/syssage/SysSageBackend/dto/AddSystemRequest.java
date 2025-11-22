package com.syssage.SysSageBackend.dto;

public class AddSystemRequest {
    private String machineName;
    private String displayName;
    private String description;
    private String operatingSystem;

    public AddSystemRequest() {
    }

    public AddSystemRequest(String machineName, String displayName, String description, String operatingSystem) {
        this.machineName = machineName;
        this.displayName = displayName;
        this.description = description;
        this.operatingSystem = operatingSystem;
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

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }
}
