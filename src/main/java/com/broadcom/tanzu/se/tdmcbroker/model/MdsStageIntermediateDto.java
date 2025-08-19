package com.broadcom.tanzu.se.tdmcbroker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MdsStageIntermediateDto {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("status")
    private String status; // INIT, QUEUED, RUNNING, CANCELLED, TIMEOUT, FAILED, SUCCESS, etc.
    
    @JsonProperty("parentStage")
    private String parentStage;
    
    @JsonProperty("retryCount")
    private Integer retryCount;
    
    @JsonProperty("startTime")
    private String startTime;
    
    @JsonProperty("publishedTime")
    private String publishedTime;
    
    @JsonProperty("endTime")
    private String endTime;
    
    @JsonProperty("displayName")
    private String displayName;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("sequenceId")
    private Integer sequenceId;
    
    @JsonProperty("execSequenceId")
    private Integer execSequenceId;
    
    @JsonProperty("subTaskId")
    private String subTaskId;
    
    @JsonProperty("userPayload")
    private String userPayload;
    
    @JsonProperty("currOutputPayload")
    private String currOutputPayload;
    
    @JsonProperty("isTerminal")
    private Boolean isTerminal;
    
    @JsonProperty("rollback")
    private Boolean rollback;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getParentStage() {
        return parentStage;
    }

    public void setParentStage(String parentStage) {
        this.parentStage = parentStage;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getPublishedTime() {
        return publishedTime;
    }

    public void setPublishedTime(String publishedTime) {
        this.publishedTime = publishedTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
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

    public Integer getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(Integer sequenceId) {
        this.sequenceId = sequenceId;
    }

    public Integer getExecSequenceId() {
        return execSequenceId;
    }

    public void setExecSequenceId(Integer execSequenceId) {
        this.execSequenceId = execSequenceId;
    }

    public String getSubTaskId() {
        return subTaskId;
    }

    public void setSubTaskId(String subTaskId) {
        this.subTaskId = subTaskId;
    }

    public String getUserPayload() {
        return userPayload;
    }

    public void setUserPayload(String userPayload) {
        this.userPayload = userPayload;
    }

    public String getCurrOutputPayload() {
        return currOutputPayload;
    }

    public void setCurrOutputPayload(String currOutputPayload) {
        this.currOutputPayload = currOutputPayload;
    }

    public Boolean getIsTerminal() {
        return isTerminal;
    }

    public void setIsTerminal(Boolean isTerminal) {
        this.isTerminal = isTerminal;
    }

    public Boolean getRollback() {
        return rollback;
    }

    public void setRollback(Boolean rollback) {
        this.rollback = rollback;
    }
}