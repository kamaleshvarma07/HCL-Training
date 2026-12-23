package com.hcltraining;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Start component scanning above the member package.
@SpringBootApplication
public class MembersApplication {
    public static void main(String[] args) {
        SpringApplication.run(MembersApplication.class, args);
    }
}
