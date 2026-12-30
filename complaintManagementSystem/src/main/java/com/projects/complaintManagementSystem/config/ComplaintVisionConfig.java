package com.projects.complaintManagementSystem.config;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Configuration(proxyBeanMethods = false)
public class ComplaintVisionConfig {

    @Value("${cv.model.path}")
    private String modelPath;

    @Value("${cv.labels.path}")
    private String labelsPath;

    static {
        nu.pattern.OpenCV.loadLocally();
    }

    @Bean
    public OrtEnvironment ortEnvironment() {
        return OrtEnvironment.getEnvironment();
    }

    @Bean(destroyMethod = "close")
    public OrtSession ortSession(OrtEnvironment environment) throws Exception {

        Path modelFile = extractClasspathFile(modelPath, ".onnx");

        if (!Files.exists(modelFile)) {
            throw new IllegalStateException(
                    "ONNX model not found: " + modelFile
            );
        }

        System.out.println("Loading ONNX Model: " + modelFile);

        OrtSession.SessionOptions options =
                new OrtSession.SessionOptions();

        return environment.createSession(
                modelFile.toString(),
                options
        );
    }

    @Bean
    public String[] cvLabels() throws Exception {

        Path labelsFile =
                extractClasspathFile(labelsPath, ".txt");

        List<String> labels =
                Files.readAllLines(labelsFile);

        return labels.toArray(new String[0]);
    }

    private Path extractClasspathFile(
            String resourcePath,
            String suffix
    ) throws Exception {

        ClassPathResource resource =
                new ClassPathResource(resourcePath);

        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Resource not found: " + resourcePath
            );
        }

        Path tempFile =
                Files.createTempFile(
                        "cv-resource-",
                        suffix
                );

        tempFile.toFile().deleteOnExit();

        try (InputStream in =
                     resource.getInputStream()) {

            Files.copy(
                    in,
                    tempFile,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        return tempFile;
    }
}