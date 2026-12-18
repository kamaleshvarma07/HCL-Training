package com.hcltraining.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Scanning starts in this package. The console Main and its in-memory services stay separate.
@SpringBootApplication
public class PebtApplication {
    public static void main(String[] args) {
        SpringApplication.run(PebtApplication.class, args);
    }
}
