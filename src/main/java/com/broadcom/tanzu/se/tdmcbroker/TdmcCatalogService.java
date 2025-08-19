package com.broadcom.tanzu.se.tdmcbroker;

import java.util.Collections;
import java.util.Map;

import org.springframework.cloud.servicebroker.model.catalog.Catalog;
import org.springframework.cloud.servicebroker.model.catalog.Plan;
import org.springframework.cloud.servicebroker.model.catalog.ServiceDefinition;
import org.springframework.cloud.servicebroker.model.catalog.Catalog.CatalogBuilder;
import org.springframework.cloud.servicebroker.model.catalog.ServiceDefinition.ServiceDefinitionBuilder;
import org.springframework.cloud.servicebroker.service.CatalogService;
import org.springframework.stereotype.Service;

import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeResponseDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServicePagedModel;

import reactor.core.publisher.Mono;

@Service
public class TdmcCatalogService
    implements CatalogService {

  private TdmcClient client;

  public TdmcCatalogService(TdmcClient client) {
    this.client = client;
  }

  @Override
  public Mono<Catalog> getCatalog() {
    MdsServicePagedModel model = client.getMdsServices(null, null);

    CatalogBuilder catalog = Catalog.builder();

    for (MdsServiceDTO serviceDTO : model.get_embedded().getMdsServiceDTOes()) {
      ServiceDefinitionBuilder serviceDefinition = ServiceDefinition.builder()
          .id(serviceDTO.getId())
          .name(serviceDTO.getServiceType())
          .description(serviceDTO.getDescription())
          .bindable(true);

      InstanceTypeResponseDTO serviceTypeResponse = client.getMdsServiceInstanceType(serviceDTO.getServiceType());
      for (InstanceTypeDTO instanceType : serviceTypeResponse.getInstanceTypes()) {
        serviceDefinition.plans(Plan.builder()
            .id(instanceType.getId())
            .name(instanceType.getInstanceSize())
            .description(instanceType.getInstanceSizeDescription())
            .metadata(Collections.<String, Object>unmodifiableMap(instanceType.getMetadata()))
            .planUpdateable(true)
            .build());
      }
      catalog.serviceDefinitions(serviceDefinition.build());
    }
    return Mono.just(catalog.build());
  }

  @Override
  public Mono<ServiceDefinition> getServiceDefinition(String serviceId) {
    MdsServiceDTO serviceDTO = client.getMdsService(serviceId);

    ServiceDefinitionBuilder serviceDefinition = ServiceDefinition.builder()
        .id(serviceDTO.getId())
        .name(serviceDTO.getServiceType())
        .description(serviceDTO.getDescription())
        .bindable(true);

    InstanceTypeResponseDTO serviceTypeResponse = client.getMdsServiceInstanceType(serviceDTO.getServiceType());
    for (InstanceTypeDTO instanceType : serviceTypeResponse.getInstanceTypes()) {
      serviceDefinition.plans(Plan.builder()
          .id(instanceType.getId())
          .name(instanceType.getInstanceSize())
          .description(instanceType.getInstanceSizeDescription())
          .metadata(Collections.<String, Object>unmodifiableMap(instanceType.getMetadata()))
          .planUpdateable(true)
          .build());
    }
    return Mono.just(serviceDefinition.build());
  }

}
