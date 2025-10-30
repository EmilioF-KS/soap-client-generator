package com.chubb.generator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class SoapClientGeneratorService {
    
    private static final Logger logger = LoggerFactory.getLogger(SoapClientGeneratorService.class);
    private final SoapClientConfig config;
    private final WsdlDiscoveryService discoveryService;
    
    public SoapClientGeneratorService(SoapClientConfig config) {
        this.config = config;
        this.discoveryService = new WsdlDiscoveryService(config);
    }
    
    public void generateSoapClients() throws IOException {
        logger.info("Starting SOAP client generation process");
        
        // Discover WSDL files
        List<WsdlDiscoveryService.WsdlFileInfo> wsdlFiles = discoveryService.discoverWsdlFiles();
        
        if (wsdlFiles.isEmpty()) {
            logger.warn("No WSDL files found in source directory");
            return;
        }
        
        // Create output directory
        createOutputDirectory();
        
        // Generate clients for each WSDL
        int successCount = 0;
        for (WsdlDiscoveryService.WsdlFileInfo wsdlInfo : wsdlFiles) {
            try {
                if (generateClientForWsdl(wsdlInfo)) {
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("Failed to generate client for WSDL: {}", wsdlInfo.getFileName(), e);
            }
        }
        
        logger.info("SOAP client generation completed. Success: {}/{}", successCount, wsdlFiles.size());
    }
    
    private void createOutputDirectory() throws IOException {
        Path outputPath = Paths.get(config.getOutputDirectory());
        if (!Files.exists(outputPath)) {
            Files.createDirectories(outputPath);
            logger.info("Created output directory: {}", config.getOutputDirectory());
        }
    }
    
    private boolean generateClientForWsdl(WsdlDiscoveryService.WsdlFileInfo wsdlInfo) throws IOException {
        logger.info("Generating SOAP client for: {}", wsdlInfo.getFileName());
        
        // Create package directory
        String packagePath = wsdlInfo.getPackageName().replace('.', '\\');
        Path packageDir = Paths.get(config.getOutputDirectory(), packagePath);
        Files.createDirectories(packageDir);
        
        // Generate client class
        String clientClassName = generateClientClassName(wsdlInfo);
        Path clientFile = packageDir.resolve(clientClassName + ".java");
        
        String clientCode = generateClientCode(wsdlInfo, clientClassName);
        Files.write(clientFile, clientCode.getBytes());
        
        logger.info("Generated SOAP client: {}", clientFile);
        return true;
    }
    
    private String generateClientClassName(WsdlDiscoveryService.WsdlFileInfo wsdlInfo) {
        String fileName = wsdlInfo.getFileName();
        // Remove .wsdl extension and convert to PascalCase
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        return baseName + "Client";
    }
    
    private String generateClientCode(WsdlDiscoveryService.WsdlFileInfo wsdlInfo, String className) {
        StringBuilder code = new StringBuilder();
        
        // Package declaration
        code.append("package ").append(wsdlInfo.getPackageName()).append(";\n\n");
        
        // Imports
        code.append("import java.net.URL;\n");
        code.append("import java.util.concurrent.CompletableFuture;\n");
        code.append("import java.util.concurrent.TimeUnit;\n");
        code.append("import org.slf4j.Logger;\n");
        code.append("import org.slf4j.LoggerFactory;\n");
        code.append("import org.apache.commons.lang3.StringUtils;\n\n");
        
        // Add XSD imports based on configuration
        for (Map.Entry<String, String> entry : config.getXsdJarPaths().entrySet()) {
            String libraryName = entry.getKey();
            String packageName = "com.chubb." + libraryName.toLowerCase();
            code.append("import ").append(packageName).append(".*;\n");
        }
        code.append("\n");
        
        // Class declaration
        code.append("/**\n");
        code.append(" * Generated SOAP Client for: ").append(wsdlInfo.getFileName()).append("\n");
        code.append(" * WSDL Location: ").append(wsdlInfo.getRelativePath()).append("\n");
        code.append(" */\n");
        code.append("public class ").append(className).append(" {\n\n");
        
        // Logger
        code.append("    private static final Logger logger = LoggerFactory.getLogger(").append(className).append(".class);\n");
        code.append("    private static final String WSDL_LOCATION = \"").append(wsdlInfo.getRelativePath()).append("\";\n");
        code.append("    private static final String SERVICE_NAMESPACE = \"http://chubb.com/").append(wsdlInfo.getPackageName().replace("com.chubb.", "")).append("\";\n\n");
        
        // Constructor
        code.append("    public ").append(className).append("() {\n");
        code.append("        logger.info(\"Initializing SOAP client for WSDL: {}\", WSDL_LOCATION);\n");
        code.append("    }\n\n");
        
        // Generate service methods based on configuration
        if (config.getClientGenerationOptions().isGenerateSyncMethods()) {
            code.append(generateSyncMethods(wsdlInfo));
        }
        
        if (config.getClientGenerationOptions().isGenerateAsyncMethods()) {
            code.append(generateAsyncMethods(wsdlInfo));
        }
        
        // Close class
        code.append("}\n");
        
        return code.toString();
    }
    
    private String generateSyncMethods(WsdlDiscoveryService.WsdlFileInfo wsdlInfo) {
        StringBuilder methods = new StringBuilder();
        
        // Generate a sample synchronous method
        methods.append("    /**\n");
        methods.append("     * Synchronous service call\n");
        methods.append("     */\n");
        methods.append("    public Object invokeService(Object request) {\n");
        methods.append("        try {\n");
        if (config.getClientGenerationOptions().isAddLogging()) {
            methods.append("            logger.info(\"Invoking service with request: {}\", request);\n");
        }
        methods.append("            // TODO: Implement actual SOAP service invocation\n");
        methods.append("            // This is a placeholder for the generated service call\n");
        methods.append("            // You can use JAX-WS or Apache CXF to implement the actual SOAP calls\n");
        methods.append("            logger.warn(\"Service invocation not implemented - this is a stub\");\n");
        methods.append("            return null;\n");
        methods.append("        } catch (Exception e) {\n");
        if (config.getClientGenerationOptions().isAddErrorHandling()) {
            methods.append("            logger.error(\"Error invoking service: {}\", e.getMessage());\n");
        }
        methods.append("            throw new RuntimeException(\"Service invocation failed\", e);\n");
        methods.append("        }\n");
        methods.append("    }\n\n");
        
        return methods.toString();
    }
    
    private String generateAsyncMethods(WsdlDiscoveryService.WsdlFileInfo wsdlInfo) {
        StringBuilder methods = new StringBuilder();
        
        // Generate a sample asynchronous method
        methods.append("    /**\n");
        methods.append("     * Asynchronous service call\n");
        methods.append("     */\n");
        methods.append("    public CompletableFuture<Object> invokeServiceAsync(Object request) {\n");
        methods.append("        return CompletableFuture.supplyAsync(() -> {\n");
        methods.append("            try {\n");
        if (config.getClientGenerationOptions().isAddLogging()) {
            methods.append("                logger.info(\"Invoking service asynchronously with request: {}\", request);\n");
        }
        methods.append("                // TODO: Implement actual async SOAP service invocation\n");
        methods.append("                // This is a placeholder for the generated async service call\n");
        methods.append("                logger.warn(\"Async service invocation not implemented - this is a stub\");\n");
        methods.append("                return null;\n");
        methods.append("            } catch (Exception e) {\n");
        if (config.getClientGenerationOptions().isAddErrorHandling()) {
            methods.append("                logger.error(\"Error in async service invocation: {}\", e.getMessage());\n");
        }
        methods.append("                throw new RuntimeException(e);\n");
        methods.append("            }\n");
        methods.append("        });\n");
        methods.append("    }\n\n");
        
        return methods.toString();
    }
} 