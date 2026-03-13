package com.docorganizer.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.InputStream;

public class ConfigurationManager {
    public String watchDirectory;
    public String outputBaseDirectory;
    public boolean moveOnProcess = true;
    public String renamePattern = "{date}_{vendor}_{type}.pdf";
    public String dateFormat = "yyyy-MM-dd";

    public static ConfigurationManager load() {
        try {
            ObjectMapper m = new ObjectMapper();
            InputStream is = ConfigurationManager.class.getResourceAsStream("/config.json");
            if (is == null) {
                System.err.println("config.json not found in resources, using defaults");
                return new ConfigurationManager();
            }
            return m.readValue(is, ConfigurationManager.class);
        } catch (Exception e) {
            e.printStackTrace();
            return new ConfigurationManager();
        }
    }
}
