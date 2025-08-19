package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.List;
import java.util.Map;

public class MdsServiceDTO {
  private String id;
  private String serviceType;
  private String description;
  private List<String> versions;
  private Map<String, Link> _links;

  public MdsServiceDTO() {
  }

  public MdsServiceDTO(String id, String serviceType, String description, List<String> versions,
      Map<String, Link> _links) {
    this.id = id;
    this.serviceType = serviceType;
    this.description = description;
    this.versions = versions;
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

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public List<String> getVersions() {
    return versions;
  }

  public void setVersions(List<String> versions) {
    this.versions = versions;
  }

  public Map<String, Link> get_links() {
    return _links;
  }

  public void set_links(Map<String, Link> _links) {
    this._links = _links;
  }

}
