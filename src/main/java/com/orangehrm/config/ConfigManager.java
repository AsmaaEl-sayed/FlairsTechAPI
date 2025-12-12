package com.orangehrm.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration Manager for loading and accessing application properties
 */
public class ConfigManager {
    
    private static ConfigManager instance;
    private Properties properties;
    
    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }
    
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    private void loadProperties() {
        try (FileInputStream fis = new FileInputStream("src/main/resources/config.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            // Use default values if config file not found
            setDefaults();
        }
    }
    
    private void setDefaults() {
        properties.setProperty("base.url", "https://opensource-demo.orangehrmlive.com");
        properties.setProperty("api.base.url", "https://opensource-demo.orangehrmlive.com/web/index.php/api/v2");
        properties.setProperty("username", "Admin");
        properties.setProperty("password", "admin123");
    }
    
    public String getBaseUrl() {
        return properties.getProperty("base.url", "https://opensource-demo.orangehrmlive.com");
    }
    
    public String getApiBaseUrl() {
        return properties.getProperty("api.base.url", "https://opensource-demo.orangehrmlive.com/web/index.php/api/v2");
    }
    
    public String getUsername() {
        return properties.getProperty("username", "Admin");
    }
    
    public String getPassword() {
        return properties.getProperty("password", "admin123");
    }
    
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}

