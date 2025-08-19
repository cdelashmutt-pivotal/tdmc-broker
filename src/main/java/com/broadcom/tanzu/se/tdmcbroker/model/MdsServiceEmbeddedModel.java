package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.List;

public class MdsServiceEmbeddedModel {
  private List<MdsServiceDTO> mdsServiceDTOes;

  public MdsServiceEmbeddedModel() {
  }

  public MdsServiceEmbeddedModel(List<MdsServiceDTO> mdsServiceDTOes) {
    this.mdsServiceDTOes = mdsServiceDTOes;
  }

  public List<MdsServiceDTO> getMdsServiceDTOes() {
    return mdsServiceDTOes;
  }

  public void setMdsServiceDTOes(List<MdsServiceDTO> mdsServiceDTOes) {
    this.mdsServiceDTOes = mdsServiceDTOes;
  }
}
