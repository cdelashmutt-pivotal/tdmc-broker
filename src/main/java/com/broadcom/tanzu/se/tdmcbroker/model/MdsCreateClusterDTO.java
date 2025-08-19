package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MdsCreateClusterDTO {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("serviceType")
    private String serviceType;
    
    @JsonProperty("provider")
    private String provider;
    
    @JsonProperty("instanceSize")
    private String instanceSize;
    
    @JsonProperty("version")
    private String version;
    
    @JsonProperty("region")
    private String region;
    
    @JsonProperty("dataPlaneId")
    private String dataPlaneId;
    
    @JsonProperty("tags")
    private List<String> tags;
    
    @JsonProperty("networkPolicyIds")
    private List<String> networkPolicyIds;
    
    @JsonProperty("dedicated")
    private Boolean dedicated;
    
    @JsonProperty("shared")
    private Boolean shared;
    
    @JsonProperty("createdBy")
    private String createdBy;
    
    @JsonProperty("modifiedBy")
    private String modifiedBy;
    
    @JsonProperty("clusterMetadata")
    private Map<String, Object> clusterMetadata;
    
    @JsonProperty("storagePolicyName")
    private String storagePolicyName;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getInstanceSize() {
        return instanceSize;
    }

    public void setInstanceSize(String instanceSize) {
        this.instanceSize = instanceSize;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDataPlaneId() {
        return dataPlaneId;
    }

    public void setDataPlaneId(String dataPlaneId) {
        this.dataPlaneId = dataPlaneId;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getNetworkPolicyIds() {
        return networkPolicyIds;
    }

    public void setNetworkPolicyIds(List<String> networkPolicyIds) {
        this.networkPolicyIds = networkPolicyIds;
    }

    public Boolean getDedicated() {
        return dedicated;
    }

    public void setDedicated(Boolean dedicated) {
        this.dedicated = dedicated;
    }

    public Boolean getShared() {
        return shared;
    }

    public void setShared(Boolean shared) {
        this.shared = shared;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Map<String, Object> getClusterMetadata() {
        return clusterMetadata;
    }

    public void setClusterMetadata(Map<String, Object> clusterMetadata) {
        this.clusterMetadata = clusterMetadata;
    }

    public String getStoragePolicyName() {
        return storagePolicyName;
    }

    public void setStoragePolicyName(String storagePolicyName) {
        this.storagePolicyName = storagePolicyName;
    }
}