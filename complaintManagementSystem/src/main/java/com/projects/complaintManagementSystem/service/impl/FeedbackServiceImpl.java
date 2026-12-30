package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.CitizenFeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.request.FeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.NotificationType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.service.FeedbackService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;

    @Override
    @Transactional
    public FeedbackResponseDto submitFeedback(FeedbackRequestDto request) {
        if (request == null || request.getComplaintId() == null) {
            throw new BadRequestException("complaintId is required");
        }
        Complaint complaint = complaintRepository.findById(request.getComplaintId())
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User currentUser = userService.getCurrentUser();
        return createFeedbackForComplaint(complaint, currentUser, request.getRating(), request.getComment());
    }

    @Override
    @Transactional
    public FeedbackResponseDto submitCitizenFeedback(String complaintId, CitizenFeedbackRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Feedback request payload is required");
        }
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User currentUser = userService.getCurrentUser();
        return createFeedbackForComplaint(complaint, currentUser, request.getRating(), request.getComment());
    }

    private FeedbackResponseDto createFeedbackForComplaint(
            Complaint complaint,
            User currentUser,
            Integer rating,
            String rawComment
    ) {
        if (complaint.getUser() == null || !complaint.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to give feedback on this complaint");
        }

        if (complaint.getStatus() != ComplaintStatusType.RESOLVED) {
            throw new IllegalStateException("Feedback allowed only after complaint is resolved");
        }

        if (feedbackRepository.existsByComplaint_Id(complaint.getId())) {
            throw new IllegalStateException("Feedback already submitted for this complaint");
        }

        String sanitizedComment = (rawComment != null && !rawComment.isBlank()) ? rawComment.trim() : null;

        Feedback feedback = Feedback.builder()
                .complaint(complaint)
                .user(currentUser)
                .rating(rating)
                .comment(sanitizedComment)
                .build();

        Feedback saved = feedbackRepository.save(feedback);

        ComplaintAssignment activeAssignment = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .orElse(null);

        if (activeAssignment != null && activeAssignment.getOfficer() != null) {
            Map<String, Object> officerMeta = new HashMap<>();
            officerMeta.put("complaintId", complaint.getComplaintId());
            officerMeta.put("rating", rating);
            officerMeta.put("comment", sanitizedComment != null ? sanitizedComment : "");
            officerMeta.put("citizenName", currentUser.getFirstName() + " " + currentUser.getLastName());

            notificationService.createAndSendToOfficer(
                    activeAssignment.getOfficer(),
                    NotificationType.FEEDBACK_RECEIVED,
                    "New Complaint Feedback",
                    "Citizen submitted feedback for complaint " + complaint.getComplaintId(),
                    complaint.getComplaintId(),
                    officerMeta
            );
        }

        if (rating != null && rating <= 2) {
            Map<String, Object> adminMeta = new HashMap<>();
            adminMeta.put("complaintId", complaint.getComplaintId());
            adminMeta.put("rating", rating);
            adminMeta.put("comment", sanitizedComment != null ? sanitizedComment : "");
            if (activeAssignment != null && activeAssignment.getOfficer() != null) {
                adminMeta.put("officerId", activeAssignment.getOfficer().getId());
            }

            notificationService.createAndSendToAdmins(
                    currentUser,
                    NotificationType.LOW_FEEDBACK_ALERT,
                    "Low Citizen Feedback Alert",
                    "Complaint " + complaint.getComplaintId() + " received low feedback rating",
                    adminMeta
            );
        }

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponseDto getFeedbackByComplaint(Long complaintId) {
        User currentUser = userService.getCurrentUser();
        Feedback feedback = feedbackRepository.findByComplaint_Id(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));

        verifyFeedbackReadAccess(feedback.getComplaint(), currentUser);
        return toDto(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponseDto getCitizenFeedback(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (complaint.getUser() == null || !complaint.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to view feedback for this complaint");
        }

        Feedback feedback = feedbackRepository.findByComplaint_Id(complaint.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for this complaint"));

        return toDto(feedback);
    }

    private void verifyFeedbackReadAccess(Complaint complaint, User currentUser) {
        RoleType role = currentUser.getRole();

        boolean isSuperAdmin = role == RoleType.SUPER_ADMIN;
        boolean isOwner = complaint != null && complaint.getUser() != null
                && complaint.getUser().getId().equals(currentUser.getId());
        boolean isDepartmentAdmin = role == RoleType.DEPARTMENT_ADMIN
                && complaint != null && complaint.getDepartment() != null
                && currentUser.getDepartment() != null
                && complaint.getDepartment().getId().equals(currentUser.getDepartment().getId());
        boolean isAssignedOfficer = role == RoleType.OFFICER
                && complaint != null
                && complaintAssignmentRepository.findByComplaintIdAndOfficerId(complaint.getId(), currentUser.getId()).isPresent();

        if (!isSuperAdmin && !isOwner && !isDepartmentAdmin && !isAssignedOfficer) {
            throw new AccessDeniedException("You are not allowed to view feedback for this complaint");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackResponseDto> getAllFeedbacks() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private FeedbackResponseDto toDto(Feedback feedback) {
        Complaint complaint = feedback.getComplaint();
        User user = feedback.getUser();

        return FeedbackResponseDto.builder()
                .id(feedback.getId())
                .complaintId(complaint != null ? complaint.getComplaintId() : null)
                .complaintTitle(complaint != null ? complaint.getTitle() : null)
                .userId(user != null ? user.getId() : null)
                .userName(user != null ? user.getFirstName() + " " + user.getLastName() : null)
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}