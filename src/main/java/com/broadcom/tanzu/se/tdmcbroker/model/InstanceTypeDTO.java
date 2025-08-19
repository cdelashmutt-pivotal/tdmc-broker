package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.Map;

public class InstanceTypeDTO {
  private String id;
  private String serviceType;
  private String instanceSize;
  private String instanceSizeDescription;
  private String cpu;
  private String memory;
  private String storage;
  private Map<String, String> metadata;
  private Map<String, Link> _links;

  public InstanceTypeDTO() {
  }

  public InstanceTypeDTO(String id, String serviceType, String instanceSize, String instanceSizeDescription, String cpu,
      String memory, String storage, Map<String, String> metadata, Map<String, Link> _links) {
    this.id = id;
    this.serviceType = serviceType;
    this.instanceSize = instanceSize;
    this.instanceSizeDescription = instanceSizeDescription;
    this.cpu = cpu;
    this.memory = memory;
    this.storage = storage;
    this.metadata = metadata;
    this._links = _links;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getServiceType() {
    return serviceType;
  }

  public void setServiceType(String serviceType) {
    this.serviceType = serviceType;
  }

  public String getInstanceSize() {
    return instanceSize;
  }

  public void setInstanceSize(String instanceSize) {
    this.instanceSize = instanceSize;
  }

  public String getInstanceSizeDescription() {
    return instanceSizeDescription;
  }

  public void setInstanceSizeDescription(String instanceSizeDescription) {
    this.instanceSizeDescription = instanceSizeDescription;
  }

  public String getCpu() {
    return cpu;
  }

  public void setCpu(String cpu) {
    this.cpu = cpu;
  }

  public String getMemory() {
    return memory;
  }

  public void setMemory(String memory) {
    this.memory = memory;
  }

  public String getStorage() {
    return storage;
  }

  public void setStorage(String storage) {
    this.storage = storage;
  }

  public Map<String, String> getMetadata() {
    return metadata;
  }

  public void setMetadata(Map<String, String> metadata) {
    this.metadata = metadata;
  }

  public Map<String, Link> get_links() {
    return _links;
  }

  public void set_links(Map<String, Link> _links) {
    this._links = _links;
  }

}
