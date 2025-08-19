package com.broadcom.tanzu.se.tdmcbroker;

import java.util.Map;

import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationRequest;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationResponse;
import org.springframework.cloud.servicebroker.model.instance.OperationState;
import org.springframework.cloud.servicebroker.service.ServiceInstanceService;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class TdmcServiceInstanceService
    implements ServiceInstanceService {

  @Override
  public Mono<CreateServiceInstanceResponse> createServiceInstance(CreateServiceInstanceRequest request) {
    // TODO Replace with real implementation
    String serviceInstanceId = request.getServiceInstanceId();
    String planId = request.getPlanId();
    Map<String, Object> parameters = request.getParameters();

    //
    // perform the steps necessary to initiate the asynchronous
    // provisioning of all necessary resources
    //

    String dashboardUrl = ""; /* construct a dashboard URL */

    return Mono.just(CreateServiceInstanceResponse.builder()
        .dashboardUrl(dashboardUrl)
        .async(true)
        .build());
  }

  @Override
  public Mono<DeleteServiceInstanceResponse> deleteServiceInstance(DeleteServiceInstanceRequest request) {
    // TODO Replace with real implementation
    return Mono.just(DeleteServiceInstanceResponse.builder()
        .async(true)
        .build());
  }

  @Override
  public Mono<GetLastServiceOperationResponse> getLastOperation(GetLastServiceOperationRequest request) {
    // TODO Replace with real implementation
    return Mono.just(GetLastServiceOperationResponse.builder()
        .operationState(OperationState.SUCCEEDED)
        .build());
  }
}
