package com.broadcom.tanzu.se.tdmcbroker;

import java.util.Collections;
import java.util.List;

import org.springframework.cloud.servicebroker.model.catalog.Catalog;
import org.springframework.cloud.servicebroker.model.catalog.Plan;
import org.springframework.cloud.servicebroker.model.catalog.ServiceDefinition;
import org.springframework.cloud.servicebroker.model.catalog.ServiceDefinition.ServiceDefinitionBuilder;
import org.springframework.cloud.servicebroker.service.CatalogService;
import org.springframework.stereotype.Service;

import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceDTO;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TdmcCatalogService
    implements CatalogService {

  private TdmcControllerClient client;

  public TdmcCatalogService(TdmcControllerClient client) {
    this.client = client;
  }

  @Override
  public Mono<Catalog> getCatalog() {
    return client.getMdsServices(null, null)
        .flatMap(model -> {
          List<MdsServiceDTO> services = model.get_embedded().getMdsServiceDTOes();
          
          return Flux.fromIterable(services)
              .flatMap(this::buildServiceDefinition)
              .collectList()
              .map(serviceDefinitions -> Catalog.builder()
                  .serviceDefinitions(serviceDefinitions)
                  .build());
        });
  }

  private Mono<ServiceDefinition> buildServiceDefinition(MdsServiceDTO serviceDTO) {
    return client.getMdsServiceInstanceType(serviceDTO.getServiceType())
        .map(instanceTypeResponse -> {
          ServiceDefinitionBuilder serviceDefinition = ServiceDefinition.builder()
              .id(serviceDTO.getId())
              .name(serviceDTO.getServiceType())
              .description(serviceDTO.getDescription())
              .bindable(true);

          for (InstanceTypeDTO instanceType : instanceTypeResponse.getInstanceTypes()) {
            serviceDefinition.plans(Plan.builder()
                .id(instanceType.getId())
                .name(instanceType.getInstanceSize())
                .description(instanceType.getInstanceSizeDescription())
                .metadata(Collections.<String, Object>unmodifiableMap(instanceType.getMetadata()))
                .planUpdateable(true)
                .build());
          }
          
          return serviceDefinition.build();
        });
  }

  @Override
  public Mono<ServiceDefinition> getServiceDefinition(String serviceId) {
    return client.getMdsService(serviceId)
        .flatMap(this::buildServiceDefinition);
  }

}
