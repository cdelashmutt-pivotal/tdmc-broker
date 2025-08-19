package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.List;
import java.util.Map;

public class InstanceTypeResponseDTO {
  private List<InstanceTypeDTO> instanceTypes;
  private Map<String, Link> _links;

  public InstanceTypeResponseDTO() {
  }

  public InstanceTypeResponseDTO(List<InstanceTypeDTO> instanceTypes, Map<String, Link> _links) {
    this.instanceTypes = instanceTypes;
    this._links = _links;
  }

  public List<InstanceTypeDTO> getInstanceTypes() {
    return instanceTypes;
  }

  public void setInstanceTypes(List<InstanceTypeDTO> instanceTypes) {
    this.instanceTypes = instanceTypes;
  }

  public Map<String, Link> get_links() {
    return _links;
  }

  public void set_links(Map<String, Link> _links) {
    this._links = _links;
  }
}
