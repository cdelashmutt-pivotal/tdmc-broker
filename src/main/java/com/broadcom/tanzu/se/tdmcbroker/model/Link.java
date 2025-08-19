package com.broadcom.tanzu.se.tdmcbroker.model;

public class Link {
  private String href;
  private String hreflang;
  private String title;
  private String type;
  private String deprecation;
  private String profile;
  private String name;
  private Boolean templated;

  public Link() {
  }

  public Link(String href, String hreflang, String title, String type, String deprecation, String profile, String name,
      Boolean templated) {
    this.href = href;
    this.hreflang = hreflang;
    this.title = title;
    this.type = type;
    this.deprecation = deprecation;
    this.profile = profile;
    this.name = name;
    this.templated = templated;
  }

  public String getHref() {
    return href;
  }

  public void setHref(String href) {
    this.href = href;
  }

  public String getHreflang() {
    return hreflang;
  }

  public void setHreflang(String hreflang) {
    this.hreflang = hreflang;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getDeprecation() {
    return deprecation;
  }

  public void setDeprecation(String deprecation) {
    this.deprecation = deprecation;
  }

  public String getProfile() {
    return profile;
  }

  public void setProfile(String profile) {
    this.profile = profile;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Boolean getTemplated() {
    return templated;
  }

  public void setTemplated(Boolean templated) {
    this.templated = templated;
  }
}
