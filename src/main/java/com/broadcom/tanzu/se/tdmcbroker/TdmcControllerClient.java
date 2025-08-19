package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeResponseDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsCreateClusterDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServicePagedModel;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsTaskResponseDto;

import reactor.core.publisher.Mono;

@HttpExchange(url="/controller", accept = "application/json", contentType = "application/json")
public interface TdmcControllerClient {

  @GetExchange("/mdsservices")
  public Mono<MdsServicePagedModel> getMdsServices(
    @RequestParam(defaultValue="0") Long page, 
    @RequestParam(defaultValue="10") Long size
  );

  @GetExchange("/mdsservices/{serviceId}")
  public Mono<MdsServiceDTO> getMdsService(@PathVariable String serviceId);

  @GetExchange("/mdsservices/instanceTypes")
  public Mono<InstanceTypeResponseDTO> getMdsServiceInstanceType(@RequestParam String serviceType);

  @PostExchange("/mdsclusters")
  public Mono<MdsTaskResponseDto> createCluster(@RequestBody MdsCreateClusterDTO request);

  @DeleteExchange("/mdsclusters/{clusterId}")
  public Mono<MdsTaskResponseDto> deleteCluster(@PathVariable String clusterId);
}
