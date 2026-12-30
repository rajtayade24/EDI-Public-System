// BOTH IMAGE AND VIDEO IMPLEMENTATION
package com.projects.complaintManagementSystem.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.CloudService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudService {

    private final Cloudinary cloudinary;
    private final UserService userService;
    private final AuditLogService auditLogService;

    @Override
    public CloudUploadResult uploadFile(MultipartFile file) {
        try {
            String resourceType = resolveResourceType(file);

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "complaints",
                            "resource_type", resourceType
                    )
            );

            String url = uploadResult.get("secure_url").toString();
            String publicId = uploadResult.get("public_id").toString();

            auditLogService.logAudit(
                    userService.getCurrentUser(),
                    ActionType.UPLOAD,
                    EntityNameType.COMPLAINT_FILE,
//                    complaint.getId(),
                    null,
                    null,
                    publicId,
                    "File uploaded to cloud"
            );

            return new CloudUploadResult(url, publicId, resourceType);

        } catch (IOException e) {
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public void deleteFile(String publicId) {
        deleteFile(publicId, "image");
    }

    @Override
    public void deleteFile(String publicId, String resourceType) {
        try {
            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("resource_type", resourceType)
            );

            auditLogService.logAudit(
                    userService.getCurrentUser(),
                    ActionType.DELETE,
                    EntityNameType.COMPLAINT_FILE,
                    null,
                    publicId,
                    null,
                    "File removed from cloud"
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file from Cloudinary", e);
        }
    }

    private String resolveResourceType(MultipartFile file) {
        String contentType = file.getContentType();

        if (contentType == null) {
            return "auto";
        }

        if (contentType.startsWith("image/")) {
            return "image";
        }

        if (contentType.startsWith("video/")) {
            return "video";
        }

        return "auto";
    }
}


/// / ONLY IMAGE IMPLEMENTATION

//package com.projects.complaintManagementSystem.service.impl;
//
//import com.cloudinary.Cloudinary;
//import com.cloudinary.utils.ObjectUtils;
//import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
//import com.projects.complaintManagementSystem.service.CloudService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//public class CloudinaryServiceImpl implements CloudService {
//
//    private final Cloudinary cloudinary;
//
//    @Override
//    public CloudUploadResult uploadFile(MultipartFile file) {
//        try {
//            Map uploadResult = cloudinary.uploader().upload(
//                    file.getBytes(),
//                    ObjectUtils.asMap(
//                            "folder", "products",
//                            "resource_type", "image"
//                    )
//            );
//
//            String url = uploadResult.get("secure_url").toString();
//            String publicId = uploadResult.get("public_id").toString();
//
//            return new CloudUploadResult(url, publicId);
//
//        } catch (IOException e) {
//            throw new RuntimeException("Image upload failed", e);
//        }
//    }
//
//    @Override
//    public void deleteFile(String publicId) {
//        try {
//            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
//        } catch (IOException e) {
//            throw new RuntimeException("Failed to delete image from Cloudinary", e);
//        }
//    }
//}
