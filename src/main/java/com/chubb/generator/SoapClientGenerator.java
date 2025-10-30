package com.chubb.generator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SoapClientGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(SoapClientGenerator.class);
    private static final String CONFIG_FILE = "config.json";
    
    public static void main(String[] args) {
        try {
            logger.info("=== SOAP Client Generator Starting ===");
            
            // Load configuration
            SoapClientConfig config = loadConfiguration();
            if (config == null) {
                logger.error("Failed to load configuration. Exiting.");
                System.exit(1);
            }
            
            // Create and run the generator service
            SoapClientGeneratorService generatorService = new SoapClientGeneratorService(config);
            generatorService.generateSoapClients();
            
            logger.info("=== SOAP Client Generator Completed Successfully ===");
            
        } catch (Exception e) {
            logger.error("SOAP Client Generator failed", e);
            System.exit(1);
        }
    }
    
    private static SoapClientConfig loadConfiguration() {
        try {
            // First try to load from current directory
            File configFile = new File(CONFIG_FILE);
            if (!configFile.exists()) {
                // Try to load from resources
                configFile = new File("src/main/resources/" + CONFIG_FILE);
            }
            
            if (!configFile.exists()) {
                logger.error("Configuration file not found: {}", CONFIG_FILE);
                return null;
            }
            
            ObjectMapper mapper = new ObjectMapper();
            SoapClientConfig config = mapper.readValue(configFile, SoapClientConfig.class);
            
            logger.info("Configuration loaded successfully from: {}", configFile.getAbsolutePath());
            logger.info("Source Directories: {}", config.getSourceDirectories());
            logger.info("Output Directory: {}", config.getOutputDirectory());
            
            return config;
            
        } catch (IOException e) {
            logger.error("Failed to load configuration file", e);
            return null;
        }
    }
} 