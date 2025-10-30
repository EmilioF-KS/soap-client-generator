package com.chubb.generator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

public class WsdlDiscoveryService {
    
    private static final Logger logger = LoggerFactory.getLogger(WsdlDiscoveryService.class);
    private final SoapClientConfig config;
    
    public WsdlDiscoveryService(SoapClientConfig config) {
        this.config = config;
    }
    
    public List<WsdlFileInfo> discoverWsdlFiles() throws IOException {
        logger.info("Starting WSDL discovery in {} source directories", config.getSourceDirectories().size());
        
        List<WsdlFileInfo> wsdlFiles = new ArrayList<>();
        
        for (String sourceDirectory : config.getSourceDirectories()) {
            logger.info("Scanning source directory: {}", sourceDirectory);
            List<WsdlFileInfo> filesInDirectory = discoverWsdlFilesInDirectory(sourceDirectory);
            wsdlFiles.addAll(filesInDirectory);
        }
        
        logger.info("Discovered {} WSDL files across all source directories", wsdlFiles.size());
        return wsdlFiles;
    }
    
    private List<WsdlFileInfo> discoverWsdlFilesInDirectory(String sourceDirectory) throws IOException {
        List<WsdlFileInfo> wsdlFiles = new ArrayList<>();
        Path sourcePath = Paths.get(sourceDirectory);
        
        if (!Files.exists(sourcePath)) {
            logger.error("Source directory does not exist: {}", sourceDirectory);
            return wsdlFiles;
        }
        
        try (var paths = Files.walk(sourcePath)) {
            List<Path> allFiles = paths
                .filter(Files::isRegularFile)
                .collect(Collectors.toList());
            
            logger.info("Found {} total files in source directory: {}", allFiles.size(), sourceDirectory);
            
            for (Path file : allFiles) {
                if (isWsdlFile(file)) {
                    WsdlFileInfo wsdlInfo = createWsdlFileInfo(file, sourceDirectory);
                    wsdlFiles.add(wsdlInfo);
                    logger.debug("Found WSDL file: {}", file);
                }
            }
        }
        
        logger.info("Discovered {} WSDL files in directory: {}", wsdlFiles.size(), sourceDirectory);
        return wsdlFiles;
    }
    
    private boolean isWsdlFile(Path file) {
        String fileName = file.toString().toLowerCase();
        return config.getWsdlFileExtensions().stream()
            .anyMatch(ext -> fileName.endsWith(ext.toLowerCase()));
    }
    
    private WsdlFileInfo createWsdlFileInfo(Path wsdlFile, String sourceDirectory) {
        String fileName = wsdlFile.getFileName().toString();
        String relativePath = sourceDirectory.equals(wsdlFile.getParent().toString()) 
            ? fileName 
            : wsdlFile.getParent().toString().substring(sourceDirectory.length() + 1) + "\\" + fileName;
        
        // Determine package based on directory structure
        String packageName = determinePackageName(wsdlFile, sourceDirectory);
        
        return new WsdlFileInfo(
            wsdlFile,
            fileName,
            relativePath,
            packageName,
            sourceDirectory
        );
    }
    
    private String determinePackageName(Path wsdlFile, String sourceDirectory) {
        Path parent = wsdlFile.getParent();
        String parentName = parent.getFileName().toString();
        
        // Check if we have a direct mapping
        if (config.getPackageMappings().containsKey(parentName)) {
            return config.getPackageMappings().get(parentName);
        }
        
        // Check if parent contains any of our known patterns
        for (Map.Entry<String, String> entry : config.getPackageMappings().entrySet()) {
            if (parentName.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Determine package based on source directory
        if (sourceDirectory.contains("LocationMediationLibrary")) {
            return "com.chubb.location.mediation";
        } else if (sourceDirectory.contains("LocationLibrary")) {
            return "com.chubb.location.library";
        } else if (sourceDirectory.contains("ProducerLibrary")) {
            return "com.chubb.producer";
        }
        
        // Default package
        return "com.chubb.generated";
    }
    
    public static class WsdlFileInfo {
        private final Path filePath;
        private final String fileName;
        private final String relativePath;
        private final String packageName;
        private final String sourceDirectory;
        
        public WsdlFileInfo(Path filePath, String fileName, String relativePath, String packageName, String sourceDirectory) {
            this.filePath = filePath;
            this.fileName = fileName;
            this.relativePath = relativePath;
            this.packageName = packageName;
            this.sourceDirectory = sourceDirectory;
        }
        
        // Getters
        public Path getFilePath() { return filePath; }
        public String getFileName() { return fileName; }
        public String getRelativePath() { return relativePath; }
        public String getPackageName() { return packageName; }
        public String getSourceDirectory() { return sourceDirectory; }
        
        @Override
        public String toString() {
            return String.format("WsdlFileInfo{fileName='%s', package='%s', path='%s', source='%s'}", 
                fileName, packageName, relativePath, sourceDirectory);
        }
    }
} 