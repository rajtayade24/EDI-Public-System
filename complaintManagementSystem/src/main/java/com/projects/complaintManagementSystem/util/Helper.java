package com.projects.complaintManagementSystem.util;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Helper {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Uploads a file to local storage and returns the relative file path.
     * Example return: /uploads/complaints/abc123_image.png
     */
    public String uploadFile(MultipartFile file, String folderName) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        try {
            // Create folder path like: uploads/complaints/
            Path folderPath = Paths.get(uploadDir, folderName);
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            // Get original filename and extension
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isBlank()) {
                throw new RuntimeException("Invalid file name");
            }

            String extension = getFileExtension(originalFilename);

            // Unique filename
            String uniqueFileName = UUID.randomUUID() + "_" + System.currentTimeMillis() + extension;

            // Final file path
            Path filePath = folderPath.resolve(uniqueFileName);

            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Return relative URL/path
            return "/" + uploadDir + "/" + folderName + "/" + uniqueFileName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }


    public String getComplaintImageUrl(String imageName) {

        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("")
                .path(imageName)
                .toUriString();
    }
    /**
     * Convenience method for complaint images
     */
    public String uploadComplaintImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return null;
        }

        String contentType = image.getContentType();
        if (contentType == null ||
                !(contentType.equals("image/png") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/webp"))) {
            throw new RuntimeException("Only PNG, JPG, JPEG, and WEBP images are allowed");
        }

        if (image.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("File size must be less than 5MB");
        }

        return uploadFile(image, "complaints");
    }

    /**
     * Delete file from local storage
     */
    public void deleteFile(String filePath) {
        try {
            if (filePath == null || filePath.isBlank()) {
                return;
            }

            String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
            Path path = Paths.get(cleanPath);

            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + filePath, e);
        }
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf(".");
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot);
    }
}