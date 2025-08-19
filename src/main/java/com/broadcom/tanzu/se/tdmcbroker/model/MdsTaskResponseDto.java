package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MdsTaskResponseDto {
    
    @JsonProperty("taskId")
    private String taskId;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("auditObjectList")
    private List<String> auditObjectList;
    
    @JsonProperty("eventType")
    private String eventType;
    
    @JsonProperty("actionType")
    private String actionType;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getAuditObjectList() {
        return auditObjectList;
    }

    public void setAuditObjectList(List<String> auditObjectList) {
        this.auditObjectList = auditObjectList;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }
}