package com.projects.complaintManagementSystem.config;

import com.google.cloud.vision.v1.ImageAnnotatorClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class OcrConfig {
    
    @Bean
    public ImageAnnotatorClient imageAnnotatorClient() throws IOException {
        return ImageAnnotatorClient.create();
    }
//    @Value("${google.vision.credentials.path}")
//    private Resource credentialsPath;
//
//    @Bean
//    public ImageAnnotatorClient imageAnnotatorClient() throws IOException {
//        try (InputStream stream = credentialsPath.getInputStream()) {
//            GoogleCredentials credentials = GoogleCredentials.fromStream(stream);
//
//            ImageAnnotatorSettings settings = ImageAnnotatorSettings.newBuilder()
//                    .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
//                    .build();
//
//            return ImageAnnotatorClient.create(settings);
//        }
//    }
}