package com.broadcom.tanzu.se.tdmcbroker.model;

import java.util.Map;

public class MdsServicePagedModel {
  private MdsServiceEmbeddedModel _embedded;
  private Map<String, Link> _links;
  private PageMetadata page;

  public MdsServicePagedModel() {
  }

  public MdsServicePagedModel(MdsServiceEmbeddedModel _embedded, Map<String, Link> _links, PageMetadata page) {
    this._embedded = _embedded;
    this._links = _links;
    this.page = page;
  }

  public MdsServiceEmbeddedModel get_embedded() {
    return _embedded;
  }

  public void set_embedded(MdsServiceEmbeddedModel _embedded) {
    this._embedded = _embedded;
  }

  public Map<String, Link> get_links() {
    return _links;
  }

  public void set_links(Map<String, Link> _links) {
    this._links = _links;
  }

  public PageMetadata getPage() {
    return page;
  }

  public void setPage(PageMetadata page) {
    this.page = page;
  }
}
