package com.broadcom.tanzu.se.tdmcbroker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationRequest;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationResponse;
import org.springframework.cloud.servicebroker.model.instance.OperationState;

import com.broadcom.tanzu.se.tdmcbroker.ServiceInstanceRepository.ServiceInstanceMapping;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsCreateClusterDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsStageIntermediateDto;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsTaskDto;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsTaskResponseDto;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class TdmcServiceInstanceServiceTest {

    @Mock
    private TdmcControllerClient mockControllerClient;

    @Mock
    private TdmcTaskClient mockTaskClient;

    @Mock
    private ServiceInstanceRepository mockRepository;

    private TdmcServiceInstanceService serviceInstanceService;

    @BeforeEach
    void setUp() {
        serviceInstanceService = new TdmcServiceInstanceService(
            mockControllerClient, 
            mockTaskClient, 
            mockRepository
        );
    }

    @Test
    void createServiceInstance_WithValidRequest_ShouldCreateClusterAndReturnAsyncResponse() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String planId = "small-plan";
        Map<String, Object> parameters = createRequestParameters();
        
        CreateServiceInstanceRequest request = CreateServiceInstanceRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .planId(planId)
            .parameters(parameters)
            .build();

        MdsTaskResponseDto taskResponse = createMockTaskResponse("task-456");
        when(mockControllerClient.createCluster(any(MdsCreateClusterDTO.class)))
            .thenReturn(Mono.just(taskResponse));

        // Act
        Mono<CreateServiceInstanceResponse> responseMono = serviceInstanceService.createServiceInstance(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertTrue(response.isAsync());
                assertEquals("task-456", response.getOperation());
            })
            .verifyComplete();

        // Verify cluster creation request
        ArgumentCaptor<MdsCreateClusterDTO> clusterCaptor = ArgumentCaptor.forClass(MdsCreateClusterDTO.class);
        verify(mockControllerClient).createCluster(clusterCaptor.capture());
        
        MdsCreateClusterDTO capturedRequest = clusterCaptor.getValue();
        assertNotNull(capturedRequest);
        assertTrue(capturedRequest.getName().startsWith("svc-"));
        assertEquals("POSTGRES", capturedRequest.getServiceType());
        assertEquals("vmware", capturedRequest.getProvider());
        assertEquals("small", capturedRequest.getInstanceSize());

        // Verify repository interaction
        ArgumentCaptor<ServiceInstanceMapping> mappingCaptor = ArgumentCaptor.forClass(ServiceInstanceMapping.class);
        verify(mockRepository).save(mappingCaptor.capture());
        
        ServiceInstanceMapping savedMapping = mappingCaptor.getValue();
        assertEquals(serviceInstanceId, savedMapping.getServiceInstanceId());
        assertEquals("task-456", savedMapping.getTaskId());
        assertNull(savedMapping.getTdmcClusterId()); // Should be null initially
    }

    @Test
    void createServiceInstance_WithCustomParameters_ShouldUseProvidedValues() {
        // Arrange
        String serviceInstanceId = "custom-instance";
        Map<String, Object> customParameters = new HashMap<>();
        customParameters.put("serviceType", "MYSQL");
        customParameters.put("provider", "aws");
        customParameters.put("instanceSize", "large");
        customParameters.put("version", "8.0");
        customParameters.put("region", "us-west-2");
        customParameters.put("dataPlaneId", "dp-123");

        CreateServiceInstanceRequest request = CreateServiceInstanceRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .planId("plan-id")
            .parameters(customParameters)
            .build();

        MdsTaskResponseDto taskResponse = createMockTaskResponse("task-789");
        when(mockControllerClient.createCluster(any(MdsCreateClusterDTO.class)))
            .thenReturn(Mono.just(taskResponse));

        // Act
        Mono<CreateServiceInstanceResponse> responseMono = serviceInstanceService.createServiceInstance(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertTrue(response.isAsync());
                assertEquals("task-789", response.getOperation());
            })
            .verifyComplete();

        // Verify custom parameters were used
        ArgumentCaptor<MdsCreateClusterDTO> clusterCaptor = ArgumentCaptor.forClass(MdsCreateClusterDTO.class);
        verify(mockControllerClient).createCluster(clusterCaptor.capture());
        
        MdsCreateClusterDTO capturedRequest = clusterCaptor.getValue();
        assertEquals("MYSQL", capturedRequest.getServiceType());
        assertEquals("aws", capturedRequest.getProvider());
        assertEquals("large", capturedRequest.getInstanceSize());
        assertEquals("8.0", capturedRequest.getVersion());
        assertEquals("us-west-2", capturedRequest.getRegion());
        assertEquals("dp-123", capturedRequest.getDataPlaneId());
    }

    @Test
    void deleteServiceInstance_WithExistingCluster_ShouldDeleteClusterAndReturnAsyncResponse() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String clusterId = "cluster-456";
        
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, clusterId, "old-task", "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));

        MdsTaskResponseDto deleteTaskResponse = createMockTaskResponse("delete-task-789");
        when(mockControllerClient.deleteCluster(clusterId)).thenReturn(Mono.just(deleteTaskResponse));

        DeleteServiceInstanceRequest request = DeleteServiceInstanceRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .build();

        // Act
        Mono<DeleteServiceInstanceResponse> responseMono = serviceInstanceService.deleteServiceInstance(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertTrue(response.isAsync());
                assertEquals("delete-task-789", response.getOperation());
            })
            .verifyComplete();

        verify(mockControllerClient).deleteCluster(clusterId);
        verify(mockRepository).save(any(ServiceInstanceMapping.class));
    }

    @Test
    void deleteServiceInstance_WithNonExistentInstance_ShouldReturnSyncSuccess() {
        // Arrange
        String serviceInstanceId = "non-existent-instance";
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.empty());

        DeleteServiceInstanceRequest request = DeleteServiceInstanceRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .build();

        // Act
        Mono<DeleteServiceInstanceResponse> responseMono = serviceInstanceService.deleteServiceInstance(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertFalse(response.isAsync());
            })
            .verifyComplete();

        verifyNoInteractions(mockControllerClient);
    }

    @Test
    void deleteServiceInstance_WithMappingButNoClusterId_ShouldReturnSyncSuccess() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, null, "task-id", "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));

        DeleteServiceInstanceRequest request = DeleteServiceInstanceRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .build();

        // Act
        Mono<DeleteServiceInstanceResponse> responseMono = serviceInstanceService.deleteServiceInstance(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertFalse(response.isAsync());
            })
            .verifyComplete();

        verify(mockRepository).deleteById(serviceInstanceId);
        verifyNoInteractions(mockControllerClient);
    }

    @Test
    void getLastOperation_WithSuccessfulTask_ShouldReturnSucceededState() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String taskId = "task-456";
        String clusterId = "cluster-789";
        
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, null, taskId, "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));

        MdsTaskDto successfulTask = createMockTaskDto(taskId, "SUCCESS", clusterId);
        when(mockTaskClient.getTaskInfo(taskId)).thenReturn(Mono.just(successfulTask));

        GetLastServiceOperationRequest request = GetLastServiceOperationRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .operation(taskId)
            .build();

        // Act
        Mono<GetLastServiceOperationResponse> responseMono = serviceInstanceService.getLastOperation(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertEquals(OperationState.SUCCEEDED, response.getState());
                assertTrue(response.getDescription().contains("SUCCESS"));
                assertTrue(response.getDescription().contains("Create PostgreSQL Cluster"));
            })
            .verifyComplete();

        // Verify cluster ID was updated in mapping
        verify(mockRepository).save(argThat(savedMapping -> 
            clusterId.equals(savedMapping.getTdmcClusterId())
        ));
    }

    @Test
    void getLastOperation_WithRunningTask_ShouldReturnInProgressState() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String taskId = "task-456";
        
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, null, taskId, "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));

        MdsTaskDto runningTask = createMockTaskDtoWithStages(taskId, "RUNNING", null);
        when(mockTaskClient.getTaskInfo(taskId)).thenReturn(Mono.just(runningTask));

        GetLastServiceOperationRequest request = GetLastServiceOperationRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .operation(taskId)
            .build();

        // Act
        Mono<GetLastServiceOperationResponse> responseMono = serviceInstanceService.getLastOperation(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertEquals(OperationState.IN_PROGRESS, response.getState());
                assertTrue(response.getDescription().contains("RUNNING"));
                assertTrue(response.getDescription().contains("Current stage: Creating Resources (RUNNING)"));
            })
            .verifyComplete();
    }

    @Test
    void getLastOperation_WithFailedTask_ShouldReturnFailedState() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String taskId = "task-456";
        
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, null, taskId, "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));

        MdsTaskDto failedTask = createMockTaskDto(taskId, "FAILED", null);
        failedTask.setMessage("Cluster creation failed due to insufficient resources");
        when(mockTaskClient.getTaskInfo(taskId)).thenReturn(Mono.just(failedTask));

        GetLastServiceOperationRequest request = GetLastServiceOperationRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .operation(taskId)
            .build();

        // Act
        Mono<GetLastServiceOperationResponse> responseMono = serviceInstanceService.getLastOperation(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertEquals(OperationState.FAILED, response.getState());
                assertTrue(response.getDescription().contains("FAILED"));
                assertTrue(response.getDescription().contains("insufficient resources"));
            })
            .verifyComplete();
    }

    @Test
    void getLastOperation_WithNonExistentMapping_ShouldReturnFailedState() {
        // Arrange
        String serviceInstanceId = "non-existent-instance";
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.empty());

        GetLastServiceOperationRequest request = GetLastServiceOperationRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .operation("some-task-id")
            .build();

        // Act
        Mono<GetLastServiceOperationResponse> responseMono = serviceInstanceService.getLastOperation(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertEquals(OperationState.FAILED, response.getState());
                assertEquals("Service instance not found", response.getDescription());
            })
            .verifyComplete();

        verifyNoInteractions(mockTaskClient);
    }

    @Test
    void getLastOperation_WithTaskClientError_ShouldReturnFailedState() {
        // Arrange
        String serviceInstanceId = "test-instance-123";
        String taskId = "task-456";
        
        ServiceInstanceMapping mapping = new ServiceInstanceMapping(serviceInstanceId, null, taskId, "cluster-name");
        when(mockRepository.findById(serviceInstanceId)).thenReturn(Optional.of(mapping));
        when(mockTaskClient.getTaskInfo(taskId)).thenReturn(Mono.error(new RuntimeException("Network error")));

        GetLastServiceOperationRequest request = GetLastServiceOperationRequest.builder()
            .serviceInstanceId(serviceInstanceId)
            .operation(taskId)
            .build();

        // Act
        Mono<GetLastServiceOperationResponse> responseMono = serviceInstanceService.getLastOperation(request);

        // Assert
        StepVerifier.create(responseMono)
            .assertNext(response -> {
                assertEquals(OperationState.FAILED, response.getState());
                assertEquals("Failed to retrieve task status from TDMC", response.getDescription());
            })
            .verifyComplete();
    }

    // Helper methods
    private Map<String, Object> createRequestParameters() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("serviceType", "POSTGRES");
        parameters.put("provider", "vmware");
        parameters.put("instanceSize", "small");
        parameters.put("version", "14");
        parameters.put("region", "default");
        return parameters;
    }

    private MdsTaskResponseDto createMockTaskResponse(String taskId) {
        MdsTaskResponseDto taskResponse = new MdsTaskResponseDto();
        taskResponse.setTaskId(taskId);
        taskResponse.setMessage("Task created successfully");
        return taskResponse;
    }

    private MdsTaskDto createMockTaskDto(String taskId, String status, String resourceId) {
        MdsTaskDto taskDto = new MdsTaskDto();
        taskDto.setId(taskId);
        taskDto.setStatus(status);
        taskDto.setResourceId(resourceId);
        taskDto.setDisplayName("Create PostgreSQL Cluster");
        taskDto.setTaskType("CREATE_CLUSTER");
        taskDto.setMessage("Task completed");
        taskDto.setCreated(LocalDateTime.now());
        taskDto.setModified(LocalDateTime.now());
        return taskDto;
    }

    private MdsTaskDto createMockTaskDtoWithStages(String taskId, String status, String resourceId) {
        MdsTaskDto taskDto = createMockTaskDto(taskId, status, resourceId);
        
        // Add mock stages
        Map<String, MdsStageIntermediateDto> stages = new HashMap<>();
        MdsStageIntermediateDto runningStage = new MdsStageIntermediateDto();
        runningStage.setName("CREATE_RESOURCES");
        runningStage.setDisplayName("Creating Resources");
        runningStage.setStatus("RUNNING");
        runningStage.setDescription("Provisioning cluster resources");
        runningStage.setSequenceId(1);
        
        stages.put("CREATE_RESOURCES", runningStage);
        taskDto.setStages(stages);
        
        return taskDto;
    }
}