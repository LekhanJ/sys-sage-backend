package com.syssage.SysSageBackend.dto;

public class UpdateSystemRequest {
    private String displayName;
    private String description;
    private Boolean isActive;

    public UpdateSystemRequest() {
    }

    public UpdateSystemRequest(String displayName, String description, Boolean isActive) {
        this.displayName = displayName;
        this.description = description;
        this.isActive = isActive;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}
