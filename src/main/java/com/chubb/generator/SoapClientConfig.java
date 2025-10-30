package com.chubb.generator;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class SoapClientConfig {
    
    @JsonProperty("sourceDirectories")
    private List<String> sourceDirectories;
    
    @JsonProperty("outputDirectory")
    private String outputDirectory;
    
    @JsonProperty("xsdJarPaths")
    private Map<String, String> xsdJarPaths;
    
    @JsonProperty("wsdlFileExtensions")
    private List<String> wsdlFileExtensions;
    
    @JsonProperty("packageMappings")
    private Map<String, String> packageMappings;
    
    @JsonProperty("clientGenerationOptions")
    private ClientGenerationOptions clientGenerationOptions;
    
    @JsonProperty("logging")
    private LoggingConfig logging;
    
    public static class ClientGenerationOptions {
        @JsonProperty("generateAsyncMethods")
        private boolean generateAsyncMethods;
        
        @JsonProperty("generateSyncMethods")
        private boolean generateSyncMethods;
        
        @JsonProperty("addLogging")
        private boolean addLogging;
        
        @JsonProperty("addErrorHandling")
        private boolean addErrorHandling;
        
        @JsonProperty("addTimeoutConfiguration")
        private boolean addTimeoutConfiguration;
        
        // Getters and setters
        public boolean isGenerateAsyncMethods() { return generateAsyncMethods; }
        public void setGenerateAsyncMethods(boolean generateAsyncMethods) { this.generateAsyncMethods = generateAsyncMethods; }
        
        public boolean isGenerateSyncMethods() { return generateSyncMethods; }
        public void setGenerateSyncMethods(boolean generateSyncMethods) { this.generateSyncMethods = generateSyncMethods; }
        
        public boolean isAddLogging() { return addLogging; }
        public void setAddLogging(boolean addLogging) { this.addLogging = addLogging; }
        
        public boolean isAddErrorHandling() { return addErrorHandling; }
        public void setAddErrorHandling(boolean addErrorHandling) { this.addErrorHandling = addErrorHandling; }
        
        public boolean isAddTimeoutConfiguration() { return addTimeoutConfiguration; }
        public void setAddTimeoutConfiguration(boolean addTimeoutConfiguration) { this.addTimeoutConfiguration = addTimeoutConfiguration; }
    }
    
    public static class LoggingConfig {
        @JsonProperty("level")
        private String level;
        
        @JsonProperty("includeTimestamp")
        private boolean includeTimestamp;
        
        @JsonProperty("logToFile")
        private boolean logToFile;
        
        @JsonProperty("logFile")
        private String logFile;
        
        // Getters and setters
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        
        public boolean isIncludeTimestamp() { return includeTimestamp; }
        public void setIncludeTimestamp(boolean includeTimestamp) { this.includeTimestamp = includeTimestamp; }
        
        public boolean isLogToFile() { return logToFile; }
        public void setLogToFile(boolean logToFile) { this.logToFile = logToFile; }
        
        public String getLogFile() { return logFile; }
        public void setLogFile(String logFile) { this.logFile = logFile; }
    }
    
    // Getters and setters
    public List<String> getSourceDirectories() { return sourceDirectories; }
    public void setSourceDirectories(List<String> sourceDirectories) { this.sourceDirectories = sourceDirectories; }
    
    public String getOutputDirectory() { return outputDirectory; }
    public void setOutputDirectory(String outputDirectory) { this.outputDirectory = outputDirectory; }
    
    public Map<String, String> getXsdJarPaths() { return xsdJarPaths; }
    public void setXsdJarPaths(Map<String, String> xsdJarPaths) { this.xsdJarPaths = xsdJarPaths; }
    
    public List<String> getWsdlFileExtensions() { return wsdlFileExtensions; }
    public void setWsdlFileExtensions(List<String> wsdlFileExtensions) { this.wsdlFileExtensions = wsdlFileExtensions; }
    
    public Map<String, String> getPackageMappings() { return packageMappings; }
    public void setPackageMappings(Map<String, String> packageMappings) { this.packageMappings = packageMappings; }
    
    public ClientGenerationOptions getClientGenerationOptions() { return clientGenerationOptions; }
    public void setClientGenerationOptions(ClientGenerationOptions clientGenerationOptions) { this.clientGenerationOptions = clientGenerationOptions; }
    
    public LoggingConfig getLogging() { return logging; }
    public void setLogging(LoggingConfig logging) { this.logging = logging; }
} 