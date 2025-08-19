package com.broadcom.tanzu.se.tdmcbroker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.servicebroker.model.catalog.Catalog;
import org.springframework.cloud.servicebroker.model.catalog.ServiceDefinition;

import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.InstanceTypeResponseDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServiceEmbeddedModel;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsServicePagedModel;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class TdmcCatalogServiceTest {

    @Mock
    private TdmcControllerClient mockClient;

    private TdmcCatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new TdmcCatalogService(mockClient);
    }

    @Test
    void getCatalog_WithMultipleServices_ShouldReturnCompleteCatalog() {
        // Arrange
        MdsServicePagedModel servicePagedModel = createMockServicePagedModel();
        InstanceTypeResponseDTO postgresInstanceTypes = createMockInstanceTypeResponse("postgres");
        InstanceTypeResponseDTO mysqlInstanceTypes = createMockInstanceTypeResponse("mysql");

        when(mockClient.getMdsServices(null, null)).thenReturn(Mono.just(servicePagedModel));
        when(mockClient.getMdsServiceInstanceType("POSTGRES")).thenReturn(Mono.just(postgresInstanceTypes));
        when(mockClient.getMdsServiceInstanceType("MYSQL")).thenReturn(Mono.just(mysqlInstanceTypes));

        // Act
        Mono<Catalog> catalogMono = catalogService.getCatalog();

        // Assert
        StepVerifier.create(catalogMono)
            .assertNext(catalog -> {
                assertNotNull(catalog);
                assertEquals(2, catalog.getServiceDefinitions().size());
                
                ServiceDefinition postgresService = catalog.getServiceDefinitions().get(0);
                assertEquals("service-1", postgresService.getId());
                assertEquals("POSTGRES", postgresService.getName());
                assertEquals("PostgreSQL Database Service", postgresService.getDescription());
                assertTrue(postgresService.isBindable());
                assertEquals(3, postgresService.getPlans().size());
                
                ServiceDefinition mysqlService = catalog.getServiceDefinitions().get(1);
                assertEquals("service-2", mysqlService.getId());
                assertEquals("MYSQL", mysqlService.getName());
                assertEquals("MySQL Database Service", mysqlService.getDescription());
                assertTrue(mysqlService.isBindable());
                assertEquals(3, mysqlService.getPlans().size());
            })
            .verifyComplete();

        verify(mockClient).getMdsServices(null, null);
        verify(mockClient).getMdsServiceInstanceType("POSTGRES");
        verify(mockClient).getMdsServiceInstanceType("MYSQL");
    }

    @Test
    void getCatalog_WithEmptyServices_ShouldReturnEmptyCatalog() {
        // Arrange
        MdsServicePagedModel emptyModel = createEmptyServicePagedModel();
        when(mockClient.getMdsServices(null, null)).thenReturn(Mono.just(emptyModel));

        // Act
        Mono<Catalog> catalogMono = catalogService.getCatalog();

        // Assert
        StepVerifier.create(catalogMono)
            .assertNext(catalog -> {
                assertNotNull(catalog);
                assertTrue(catalog.getServiceDefinitions().isEmpty());
            })
            .verifyComplete();

        verify(mockClient).getMdsServices(null, null);
        verifyNoMoreInteractions(mockClient);
    }

    @Test
    void getServiceDefinition_WithValidServiceId_ShouldReturnServiceDefinition() {
        // Arrange
        String serviceId = "service-1";
        MdsServiceDTO serviceDTO = createMockServiceDTO(serviceId, "POSTGRES", "PostgreSQL Database Service");
        InstanceTypeResponseDTO instanceTypes = createMockInstanceTypeResponse("postgres");

        when(mockClient.getMdsService(serviceId)).thenReturn(Mono.just(serviceDTO));
        when(mockClient.getMdsServiceInstanceType("POSTGRES")).thenReturn(Mono.just(instanceTypes));

        // Act
        Mono<ServiceDefinition> serviceDefMono = catalogService.getServiceDefinition(serviceId);

        // Assert
        StepVerifier.create(serviceDefMono)
            .assertNext(serviceDef -> {
                assertNotNull(serviceDef);
                assertEquals(serviceId, serviceDef.getId());
                assertEquals("POSTGRES", serviceDef.getName());
                assertEquals("PostgreSQL Database Service", serviceDef.getDescription());
                assertTrue(serviceDef.isBindable());
                assertEquals(3, serviceDef.getPlans().size());
                
                // Verify plan details
                assertEquals("small-id", serviceDef.getPlans().get(0).getId());
                assertEquals("small", serviceDef.getPlans().get(0).getName());
                assertEquals("Small instance", serviceDef.getPlans().get(0).getDescription());
                assertTrue(serviceDef.getPlans().get(0).isPlanUpdateable());
            })
            .verifyComplete();

        verify(mockClient).getMdsService(serviceId);
        verify(mockClient).getMdsServiceInstanceType("POSTGRES");
    }

    @Test
    void getCatalog_WithServiceButNoInstanceTypes_ShouldCreateServiceWithEmptyPlans() {
        // Arrange
        MdsServicePagedModel servicePagedModel = createMockServicePagedModel();
        InstanceTypeResponseDTO emptyInstanceTypes = createEmptyInstanceTypeResponse();

        when(mockClient.getMdsServices(null, null)).thenReturn(Mono.just(servicePagedModel));
        when(mockClient.getMdsServiceInstanceType("POSTGRES")).thenReturn(Mono.just(emptyInstanceTypes));
        when(mockClient.getMdsServiceInstanceType("MYSQL")).thenReturn(Mono.just(emptyInstanceTypes));

        // Act
        Mono<Catalog> catalogMono = catalogService.getCatalog();

        // Assert
        StepVerifier.create(catalogMono)
            .assertNext(catalog -> {
                assertNotNull(catalog);
                assertEquals(2, catalog.getServiceDefinitions().size());
                
                // Both services should have no plans
                catalog.getServiceDefinitions().forEach(serviceDef -> 
                    assertTrue(serviceDef.getPlans().isEmpty())
                );
            })
            .verifyComplete();
    }

    @Test
    void getCatalog_WithEmptyMetadata_ShouldHandleGracefully() {
        // Arrange
        MdsServicePagedModel servicePagedModel = createMockServicePagedModel();
        InstanceTypeResponseDTO instanceTypesWithNullMetadata = createInstanceTypeResponseWithEmptyMetadata();

        when(mockClient.getMdsServices(null, null)).thenReturn(Mono.just(servicePagedModel));
        when(mockClient.getMdsServiceInstanceType("POSTGRES")).thenReturn(Mono.just(instanceTypesWithNullMetadata));
        when(mockClient.getMdsServiceInstanceType("MYSQL")).thenReturn(Mono.just(instanceTypesWithNullMetadata));

        // Act & Assert
        assertDoesNotThrow(() -> {
            Mono<Catalog> catalogMono = catalogService.getCatalog();
            StepVerifier.create(catalogMono)
                .assertNext(catalog -> assertNotNull(catalog))
                .verifyComplete();
        });
    }

    // Helper methods for creating mock objects
    private MdsServicePagedModel createMockServicePagedModel() {
        MdsServicePagedModel model = new MdsServicePagedModel();
        MdsServiceEmbeddedModel embedded = new MdsServiceEmbeddedModel();
        
        MdsServiceDTO postgresService = createMockServiceDTO("service-1", "POSTGRES", "PostgreSQL Database Service");
        MdsServiceDTO mysqlService = createMockServiceDTO("service-2", "MYSQL", "MySQL Database Service");
        
        embedded.setMdsServiceDTOes(Arrays.asList(postgresService, mysqlService));
        model.set_embedded(embedded);
        
        return model;
    }

    private MdsServicePagedModel createEmptyServicePagedModel() {
        MdsServicePagedModel model = new MdsServicePagedModel();
        MdsServiceEmbeddedModel embedded = new MdsServiceEmbeddedModel();
        embedded.setMdsServiceDTOes(Arrays.asList());
        model.set_embedded(embedded);
        return model;
    }

    private MdsServiceDTO createMockServiceDTO(String id, String serviceType, String description) {
        MdsServiceDTO serviceDTO = new MdsServiceDTO();
        serviceDTO.setId(id);
        serviceDTO.setServiceType(serviceType);
        serviceDTO.setDescription(description);
        return serviceDTO;
    }

    private InstanceTypeResponseDTO createMockInstanceTypeResponse(String servicePrefix) {
        InstanceTypeResponseDTO response = new InstanceTypeResponseDTO();
        
        InstanceTypeDTO small = createInstanceType("small-id", "small", "Small instance", createMetadata("1 CPU, 2GB RAM"));
        InstanceTypeDTO medium = createInstanceType("medium-id", "medium", "Medium instance", createMetadata("2 CPU, 4GB RAM"));
        InstanceTypeDTO large = createInstanceType("large-id", "large", "Large instance", createMetadata("4 CPU, 8GB RAM"));
        
        response.setInstanceTypes(Arrays.asList(small, medium, large));
        return response;
    }

    private InstanceTypeResponseDTO createEmptyInstanceTypeResponse() {
        InstanceTypeResponseDTO response = new InstanceTypeResponseDTO();
        response.setInstanceTypes(Arrays.asList());
        return response;
    }

    private InstanceTypeResponseDTO createInstanceTypeResponseWithEmptyMetadata() {
        InstanceTypeResponseDTO response = new InstanceTypeResponseDTO();
        
        InstanceTypeDTO instanceType = new InstanceTypeDTO();
        instanceType.setId("test-id");
        instanceType.setInstanceSize("test-size");
        instanceType.setInstanceSizeDescription("Test instance");
        instanceType.setMetadata(Collections.emptyMap()); // This should be handled gracefully
        
        response.setInstanceTypes(Arrays.asList(instanceType));
        return response;
    }

    private InstanceTypeDTO createInstanceType(String id, String size, String description, Map<String, String> metadata) {
        InstanceTypeDTO instanceType = new InstanceTypeDTO();
        instanceType.setId(id);
        instanceType.setInstanceSize(size);
        instanceType.setInstanceSizeDescription(description);
        instanceType.setMetadata(metadata);
        return instanceType;
    }

    private Map<String, String> createMetadata(String specs) {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("specs", specs);
        metadata.put("displayOrder", "1");
        return metadata;
    }
}