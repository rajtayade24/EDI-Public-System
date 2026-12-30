package com.projects.complaintManagementSystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableSpringDataWebSupport(
        pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO
)
@EnableScheduling
@SpringBootApplication
@EnableAsync  // Enable Async in your project
public class ComplaintManagementSystemApplication {

    // Spring Boot = core backend and persistence layer
    // Python = AI inference layer

    public static void main(String[] args) {
        SpringApplication.run(ComplaintManagementSystemApplication.class, args);
    }

}

/// REMAINING IMPLEMENTATION
//unread notification count cache
//rate limit OTP requests
//temporary complaint submission lock
//session-like short-lived verification flags
