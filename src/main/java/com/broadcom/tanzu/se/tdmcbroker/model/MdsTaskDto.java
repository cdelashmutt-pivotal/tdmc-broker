package com.broadcom.tanzu.se.tdmcbroker.model;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MdsTaskDto {
    
    @JsonProperty("id")
    private String id;
    
    @JsonProperty("parentTaskId")
    private String parentTaskId;
    
    @JsonProperty("resourceId")
    private String resourceId;
    
    @JsonProperty("status")
    private String status; // INIT, QUEUED, RUNNING, CANCELLED, TIMEOUT, FAILED, SUCCESS, etc.
    
    @JsonProperty("createdBy")
    private String createdBy;
    
    @JsonProperty("updatedBy")
    private String updatedBy;
    
    @JsonProperty("taskType")
    private String taskType;
    
    @JsonProperty("events")
    private Set<MdsTaskEvent> events;
    
    @JsonProperty("stages")
    private Map<String, MdsStageIntermediateDto> stages;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("displayName")
    private String displayName;
    
    @JsonProperty("modified")
    private LocalDateTime modified;
    
    @JsonProperty("created")
    private LocalDateTime created;
    
    @JsonProperty("uiParams")
    private Map<String, String> uiParams;
    
    @JsonProperty("continueOnFailure")
    private Boolean continueOnFailure;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getParentTaskId() {
        return parentTaskId;
    }

    public void setParentTaskId(String parentTaskId) {
        this.parentTaskId = parentTaskId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public Set<MdsTaskEvent> getEvents() {
        return events;
    }

    public void setEvents(Set<MdsTaskEvent> events) {
        this.events = events;
    }

    public Map<String, MdsStageIntermediateDto> getStages() {
        return stages;
    }

    public void setStages(Map<String, MdsStageIntermediateDto> stages) {
        this.stages = stages;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public LocalDateTime getModified() {
        return modified;
    }

    public void setModified(LocalDateTime modified) {
        this.modified = modified;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public Map<String, String> getUiParams() {
        return uiParams;
    }

    public void setUiParams(Map<String, String> uiParams) {
        this.uiParams = uiParams;
    }

    public Boolean getContinueOnFailure() {
        return continueOnFailure;
    }

    public void setContinueOnFailure(Boolean continueOnFailure) {
        this.continueOnFailure = continueOnFailure;
    }
}