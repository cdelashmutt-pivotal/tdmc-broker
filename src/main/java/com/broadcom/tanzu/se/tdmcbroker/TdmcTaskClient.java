package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.broadcom.tanzu.se.tdmcbroker.model.MdsTaskDto;

import reactor.core.publisher.Mono;

@HttpExchange(url="/task", accept = "application/json", contentType = "application/json")
public interface TdmcTaskClient {

  @GetExchange("/mdstasks/info/{taskId}")
  public Mono<MdsTaskDto> getTaskInfo(@PathVariable String taskId);
}