package com.broadcom.tanzu.se.tdmcbroker;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class ServiceInstanceRepository {
    
    private final ConcurrentHashMap<String, ServiceInstanceMapping> instances = new ConcurrentHashMap<>();
    
    public void save(ServiceInstanceMapping mapping) {
        instances.put(mapping.getServiceInstanceId(), mapping);
    }
    
    public Optional<ServiceInstanceMapping> findById(String serviceInstanceId) {
        return Optional.ofNullable(instances.get(serviceInstanceId));
    }
    
    public void deleteById(String serviceInstanceId) {
        instances.remove(serviceInstanceId);
    }
    
    public boolean existsById(String serviceInstanceId) {
        return instances.containsKey(serviceInstanceId);
    }
    
    public static class ServiceInstanceMapping {
        private String serviceInstanceId;
        private String tdmcClusterId;
        private String taskId;
        private String clusterName;
        
        public ServiceInstanceMapping() {}
        
        public ServiceInstanceMapping(String serviceInstanceId, String tdmcClusterId, String taskId, String clusterName) {
            this.serviceInstanceId = serviceInstanceId;
            this.tdmcClusterId = tdmcClusterId;
            this.taskId = taskId;
            this.clusterName = clusterName;
        }
        
        public String getServiceInstanceId() {
            return serviceInstanceId;
        }
        
        public void setServiceInstanceId(String serviceInstanceId) {
            this.serviceInstanceId = serviceInstanceId;
        }
        
        public String getTdmcClusterId() {
            return tdmcClusterId;
        }
        
        public void setTdmcClusterId(String tdmcClusterId) {
            this.tdmcClusterId = tdmcClusterId;
        }
        
        public String getTaskId() {
            return taskId;
        }
        
        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }
        
        public String getClusterName() {
            return clusterName;
        }
        
        public void setClusterName(String clusterName) {
            this.clusterName = clusterName;
        }
    }
}