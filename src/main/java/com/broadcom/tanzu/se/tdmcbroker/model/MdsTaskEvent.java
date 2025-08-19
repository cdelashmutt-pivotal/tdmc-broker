package com.broadcom.tanzu.se.tdmcbroker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MdsTaskEvent {
    
    @JsonProperty("taskId")
    private String taskId;
    
    @JsonProperty("resourceId")
    private String resourceId;
    
    @JsonProperty("event")
    private String event;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("msg")
    private String msg;
    
    @JsonProperty("timestamp")
    private String timestamp;

    // Getters and Setters
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}