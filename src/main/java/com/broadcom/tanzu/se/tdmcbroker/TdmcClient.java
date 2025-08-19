package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeResponseDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServicePagedModel;

import reactor.core.publisher.Mono;

@HttpExchange(url="/controller", accept = "application/json", contentType = "application/json")
public interface TdmcClient {

  @GetExchange("/mdsservices")
  public MdsServicePagedModel getMdsServices(
    @RequestParam(defaultValue="0") Long page, 
    @RequestParam(defaultValue="10") Long size
  );

  @GetExchange("/mdsservices/{serviceId}")
  public MdsServiceDTO getMdsService(@PathVariable String serviceId);

  @GetExchange("/mdsservices/instanceTypes")
  public InstanceTypeResponseDTO getMdsServiceInstanceType(@RequestParam String serviceType);
}
