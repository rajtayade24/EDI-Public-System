package com.projects.complaintManagementSystem.config;

import ai.onnxruntime.OrtSession;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CvStartupValidator implements CommandLineRunner {

    private final OrtSession ortSession;
    private final String[] cvLabels;

    @Override
    public void run(String... args) throws Exception {

        System.out.println("================================");
        System.out.println("Computer Vision Startup Check");
        System.out.println("================================");

        System.out.println("Inputs : " + ortSession.getInputNames());
        System.out.println("Outputs: " + ortSession.getOutputNames());
        System.out.println("Labels Count: " + cvLabels.length);
        System.out.println("CV Module Loaded Successfully");
    }
}