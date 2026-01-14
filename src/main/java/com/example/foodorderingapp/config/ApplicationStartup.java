package com.example.foodorderingapp.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import java.io.File;

@Configuration
public class ApplicationStartup {
    
    @PostConstruct
    public void init() {
        // Create upload directories
        String[] directories = {
            System.getProperty("user.dir") + "/uploads",
            System.getProperty("user.dir") + "/uploads/menu-images"
        };
        
        for (String dir : directories) {
            File directory = new File(dir);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                System.out.println("Created directory " + dir + ": " + created);
            }
        }
    }
}