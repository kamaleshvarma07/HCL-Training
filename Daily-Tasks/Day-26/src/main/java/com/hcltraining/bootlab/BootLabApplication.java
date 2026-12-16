package com.hcltraining.bootlab;

import com.hcltraining.bootlab.config.LabSettings;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LabSettings.class)
public class BootLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(BootLabApplication.class, args);
    }
}
