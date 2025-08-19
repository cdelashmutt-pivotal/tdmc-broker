package com.broadcom.tanzu.se.tdmcbroker.model;

public class PageMetadata {
  private Long size;
  private Long totalElements;
  private Long totalPages;
  private Long number;

  public PageMetadata() {
  }

  public PageMetadata(Long size, Long totalElements, Long totalPages, Long number) {
    this.size = size;
    this.totalElements = totalElements;
    this.totalPages = totalPages;
    this.number = number;
  }

  public Long getSize() {
    return size;
  }

  public void setSize(Long size) {
    this.size = size;
  }

  public Long getTotalElements() {
    return totalElements;
  }

  public void setTotalElements(Long totalElements) {
    this.totalElements = totalElements;
  }

  public Long getTotalPages() {
    return totalPages;
  }

  public void setTotalPages(Long totalPages) {
    this.totalPages = totalPages;
  }

  public Long getNumber() {
    return number;
  }

  public void setNumber(Long number) {
    this.number = number;
  }
}
