package com.broadcom.tanzu.se.tdmcbroker;

import java.util.Map;
import java.util.Optional;

import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.CreateServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceRequest;
import org.springframework.cloud.servicebroker.model.instance.DeleteServiceInstanceResponse;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationRequest;
import org.springframework.cloud.servicebroker.model.instance.GetLastServiceOperationResponse;
import org.springframework.cloud.servicebroker.model.instance.OperationState;
import org.springframework.cloud.servicebroker.service.ServiceInstanceService;
import org.springframework.stereotype.Service;

import com.broadcom.tanzu.se.tdmcbroker.ServiceInstanceRepository.ServiceInstanceMapping;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsCreateClusterDTO;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsTaskDto;
import com.broadcom.tanzu.se.tdmcbroker.model.MdsStageIntermediateDto;

import reactor.core.publisher.Mono;

@Service
public class TdmcServiceInstanceService
    implements ServiceInstanceService {

  private final TdmcControllerClient tdmcControllerClient;
  private final TdmcTaskClient tdmcTaskClient;
  private final ServiceInstanceRepository repository;

  public TdmcServiceInstanceService(TdmcControllerClient tdmcControllerClient, TdmcTaskClient tdmcTaskClient, ServiceInstanceRepository repository) {
    this.tdmcControllerClient = tdmcControllerClient;
    this.tdmcTaskClient = tdmcTaskClient;
    this.repository = repository;
  }

  @Override
  public Mono<CreateServiceInstanceResponse> createServiceInstance(CreateServiceInstanceRequest request) {
    String serviceInstanceId = request.getServiceInstanceId();
    String planId = request.getPlanId();
    Map<String, Object> parameters = request.getParameters();

    // Build cluster creation request from parameters
    MdsCreateClusterDTO clusterRequest = buildClusterRequest(serviceInstanceId, parameters);

    return tdmcControllerClient.createCluster(clusterRequest)
        .map(taskResponse -> {
          // Store mapping between service instance ID and TDMC task/cluster info
          ServiceInstanceMapping mapping = new ServiceInstanceMapping(
              serviceInstanceId, 
              null, // clusterId will be set later when task completes
              taskResponse.getTaskId(), 
              clusterRequest.getName()
          );
          repository.save(mapping);

          // Return async response with operation ID
          return CreateServiceInstanceResponse.builder()
              .async(true)
              .operation(taskResponse.getTaskId())
              .build();
        });
  }

  @Override
  public Mono<DeleteServiceInstanceResponse> deleteServiceInstance(DeleteServiceInstanceRequest request) {
    String serviceInstanceId = request.getServiceInstanceId();
    
    Optional<ServiceInstanceMapping> mappingOpt = repository.findById(serviceInstanceId);
    if (mappingOpt.isEmpty()) {
      // Service instance doesn't exist, return success
      return Mono.just(DeleteServiceInstanceResponse.builder()
          .async(false)
          .build());
    }

    ServiceInstanceMapping mapping = mappingOpt.get();
    String clusterId = mapping.getTdmcClusterId();
    
    if (clusterId == null) {
      // Cluster was never fully created, just remove from repository
      repository.deleteById(serviceInstanceId);
      return Mono.just(DeleteServiceInstanceResponse.builder()
          .async(false)
          .build());
    }

    return tdmcControllerClient.deleteCluster(clusterId)
        .map(taskResponse -> {
          // Update mapping with delete task ID
          mapping.setTaskId(taskResponse.getTaskId());
          repository.save(mapping);

          return DeleteServiceInstanceResponse.builder()
              .async(true)
              .operation(taskResponse.getTaskId())
              .build();
        })
        .onErrorReturn(DeleteServiceInstanceResponse.builder()
            .async(false)
            .build());
  }

  private MdsCreateClusterDTO buildClusterRequest(String serviceInstanceId, Map<String, Object> parameters) {
    MdsCreateClusterDTO request = new MdsCreateClusterDTO();
    
    // Use service instance ID as base for cluster name (truncated to meet naming requirements)
    String clusterName = "svc-" + serviceInstanceId.substring(0, Math.min(serviceInstanceId.length(), 20));
    request.setName(clusterName);
    
    // Extract parameters or use defaults
    request.setServiceType((String) parameters.getOrDefault("serviceType", "POSTGRES"));
    request.setProvider((String) parameters.getOrDefault("provider", "vmware"));
    request.setInstanceSize((String) parameters.getOrDefault("instanceSize", "small"));
    request.setVersion((String) parameters.getOrDefault("version", "14"));
    request.setRegion((String) parameters.getOrDefault("region", "default"));
    request.setDataPlaneId((String) parameters.get("dataPlaneId"));
    
    return request;
  }

  @Override
  public Mono<GetLastServiceOperationResponse> getLastOperation(GetLastServiceOperationRequest request) {
    String serviceInstanceId = request.getServiceInstanceId();
    String operationId = request.getOperation();
    
    Optional<ServiceInstanceMapping> mappingOpt = repository.findById(serviceInstanceId);
    if (mappingOpt.isEmpty()) {
      return Mono.just(GetLastServiceOperationResponse.builder()
          .operationState(OperationState.FAILED)
          .description("Service instance not found")
          .build());
    }

    ServiceInstanceMapping mapping = mappingOpt.get();
    String taskId = mapping.getTaskId();
    
    if (taskId == null) {
      return Mono.just(GetLastServiceOperationResponse.builder()
          .operationState(OperationState.FAILED)
          .description("No task ID found for operation")
          .build());
    }

    // Check task status in TDMC
    return tdmcTaskClient.getTaskInfo(taskId)
        .map(taskDto -> {
          OperationState state = mapTdmcTaskStatusToOperationState(taskDto.getStatus());
          String description = buildTaskDescription(taskDto);
          
          // Update cluster ID if task completed successfully and we don't have it yet
          if ("SUCCESS".equalsIgnoreCase(taskDto.getStatus()) && 
              mapping.getTdmcClusterId() == null && 
              taskDto.getResourceId() != null) {
            mapping.setTdmcClusterId(taskDto.getResourceId());
            repository.save(mapping);
          }
          
          return GetLastServiceOperationResponse.builder()
              .operationState(state)
              .description(description)
              .build();
        })
        .onErrorReturn(GetLastServiceOperationResponse.builder()
            .operationState(OperationState.FAILED)
            .description("Failed to retrieve task status from TDMC")
            .build());
  }

  private OperationState mapTdmcTaskStatusToOperationState(String taskStatus) {
    if (taskStatus == null) {
      return OperationState.IN_PROGRESS;
    }
    
    switch (taskStatus.toUpperCase()) {
      case "SUCCESS":
        return OperationState.SUCCEEDED;
      case "FAILED":
      case "CANCELLED":
      case "TIMEOUT":
        return OperationState.FAILED;
      case "INIT":
      case "QUEUED":
      case "RUNNING":
        return OperationState.IN_PROGRESS;
      default:
        return OperationState.IN_PROGRESS;
    }
  }

  private String buildTaskDescription(MdsTaskDto taskDto) {
    StringBuilder description = new StringBuilder();
    
    // Add task display name or type
    if (taskDto.getDisplayName() != null) {
      description.append(taskDto.getDisplayName());
    } else if (taskDto.getTaskType() != null) {
      description.append("Task: ").append(taskDto.getTaskType());
    } else {
      description.append("Task");
    }
    
    description.append(" - Status: ").append(taskDto.getStatus());
    
    // Add current stage information if available
    if (taskDto.getStages() != null && !taskDto.getStages().isEmpty()) {
      MdsStageIntermediateDto currentStage = findCurrentStage(taskDto.getStages());
      if (currentStage != null) {
        description.append(" | Current stage: ");
        if (currentStage.getDisplayName() != null) {
          description.append(currentStage.getDisplayName());
        } else {
          description.append(currentStage.getName());
        }
        description.append(" (").append(currentStage.getStatus()).append(")");
        
        if (currentStage.getDescription() != null) {
          description.append(" - ").append(currentStage.getDescription());
        }
      }
    }
    
    // Add task message if available
    if (taskDto.getMessage() != null && !taskDto.getMessage().isEmpty()) {
      description.append(" | Message: ").append(taskDto.getMessage());
    }
    
    return description.toString();
  }
  
  private MdsStageIntermediateDto findCurrentStage(java.util.Map<String, MdsStageIntermediateDto> stages) {
    // Find the stage that is currently running or the last one that failed
    MdsStageIntermediateDto currentStage = null;
    
    for (MdsStageIntermediateDto stage : stages.values()) {
      if ("RUNNING".equals(stage.getStatus()) || "QUEUED".equals(stage.getStatus())) {
        return stage; // Return currently executing stage
      }
      if ("FAILED".equals(stage.getStatus()) && currentStage == null) {
        currentStage = stage; // Keep track of failed stage
      }
    }
    
    // If no running stage found, return the failed one or the latest by sequence
    if (currentStage != null) {
      return currentStage;
    }
    
    // Find stage with highest sequence ID as fallback
    return stages.values().stream()
        .max((s1, s2) -> Integer.compare(
            s1.getSequenceId() != null ? s1.getSequenceId() : 0,
            s2.getSequenceId() != null ? s2.getSequenceId() : 0
        ))
        .orElse(null);
  }
}
