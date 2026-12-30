package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.CitizenCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintCreateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintEscalationRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintPriorityUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.UpdateComplaintStatusRequest;
import com.projects.complaintManagementSystem.dto.response.*;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.*;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiAnalysisResponse;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import com.projects.complaintManagementSystem.entity.*;
import com.projects.complaintManagementSystem.enums.*;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.mapper.ComplaintDomainMapper;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.messaging.ComplaintEventType;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import com.projects.complaintManagementSystem.repository.*;
import com.projects.complaintManagementSystem.service.*;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchSyncService;
import com.projects.complaintManagementSystem.specification.ComplaintAssignmentSpecification;
import com.projects.complaintManagementSystem.util.PageableSupport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private static final long MAX_CITIZEN_ATTACHMENT_BYTES = 5L * 1024L * 1024L;
    private static final int MAX_ATTACHMENTS_PER_COMPLAINT = 5;
    private static final Set<String> ALLOWED_EVIDENCE_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg",
            "image/webp",
            "application/pdf"
    );

    private final ComplaintRepository complaintRepository;
    private final AIAnalysisRepository aiAnalysisRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final ComplaintCommentRepository complaintCommentRepository;
    private final EscalationRepository escalationRepository;
    private final DepartmentRepository departmentRepository;
    private final PythonAiService pythonAiService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final CloudService cloudService;
    private final ComplaintSearchSyncService complaintSearchSyncService;
    private final RabbitEventPublisher rabbitEventPublisher;
    private final OcrService ocrService;
    private final ComplaintVisionService complaintVisionService;
    private final AuditLogService auditLogService;
    private final ComplaintLifecycleService complaintLifecycleService;
    private final ComplaintDomainMapper complaintDomainMapper;
    private final ComplaintSubResourceMapper complaintSubResourceMapper;

    @Override
    @Transactional
    public CitizenComplaintResponse analyzeComplaint(
            ComplaintCreateRequest request,
            MultipartFile image
    ) throws IOException {
        if (request == null) {
            throw new IllegalArgumentException("Complaint payload is required");
        }
        return analyzeComplaint(
                request.getComplaintText(),
                image,
                request.getLatitude(),
                request.getLongitude(),
                request.getLocationHint()
        );
    }

    private void logAiSummary(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return;
        }
        log.debug(
                "AI analysis completed: department={} priority={} fraudLevel={}",
                extractDepartment(aiResponse),
                extractPriority(aiResponse),
                aiResponse.getFraudLevel() != null ? aiResponse.getFraudLevel() : "SAFE"
        );
    }

    @Override
    @Transactional
    public CitizenComplaintResponse analyzeComplaint(
            String complaintText,
            MultipartFile image,
            Double latitude,
            Double longitude,
            String locationHint) throws IOException {

        CloudUploadResult uploadedFile = null;

        try {
            User currentUser = userService.getCurrentUser();

            // 1) Python AI analysis
            AiAnalysisResponse aiResponse = pythonAiService.analyzeComplaint(
                    complaintText,
                    image,
                    latitude,
                    longitude,
                    locationHint);
            logAiSummary(aiResponse);

            Department department = resolveDepartment(aiResponse);
            ComplaintCategoryType category = resolveCategory(aiResponse);

            String complaintId = "CMP-" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase(Locale.ROOT);

            // 2) Build complaint
            Complaint complaint = Complaint.builder()
                    .complaintId(complaintId)
                    .title(buildTitle(complaintText))
                    .description(complaintText)
                    .user(currentUser)
                    .department(department)
                    .category(category)
                    .status(mapStatus(aiResponse))
                    .priority(mapPriority(aiResponse))
                    .latitude(latitude)
                    .longitude(longitude)
                    .locationHint(locationHint)
                    .build();

            // 3) Upload image synchronously with rollback orphan protection
            if (image != null && !image.isEmpty()) {
                uploadedFile = cloudService.uploadFile(image);
                complaintLifecycleService.registerRollbackCleanup(
                        uploadedFile.getPublicId(),
                        uploadedFile.getResourceType()
                );

                ComplaintFile complaintFile = ComplaintFile.builder()
                        .url(uploadedFile.getUrl())
                        .publicId(uploadedFile.getPublicId())
                        .resourceType(uploadedFile.getResourceType())
                        .build();

                complaint.getComplaintFiles().add(complaintFile);
            }

            // 4) OCR
//            if (image != null && !image.isEmpty()) {
//                OcrResponseDto ocrResult = ocrService.extractText(image);
//                log.info("OCR Result: {}", ocrResult);
//
//                if (ocrResult != null
//                        && ocrResult.getExtractedText() != null
//                        && !ocrResult.getExtractedText().isBlank()) {
//                    complaint.setOcrText(ocrResult.getExtractedText());
//                }
//            }

            // 5) Save complaint once
            complaint = complaintRepository.save(complaint);

            // 6) CV analysis
            CvAnalysisResponse cvResponse = null;
            ComplaintStatusType oldStatusBeforeCV = complaint.getStatus();

            if (image != null && !image.isEmpty()) {
                cvResponse = complaintVisionService.analyzeImage(image, complaintText);

                if (cvResponse.isDuplicate() || cvResponse.isTextMismatch()) {
                    complaint.setStatus(ComplaintStatusType.UNDER_REVIEW);
                    complaint = complaintRepository.save(complaint);
                }
            }

            // 7) Save AI analysis
            AIAnalysis analysis = AIAnalysis.builder()
                    .complaint(complaint)
                    .predictedCategory(
                            cvResponse != null && cvResponse.getPredictedLabel() != null
                                    ? cvResponse.getPredictedLabel()
                                    : extractDepartment(aiResponse))
                    .predictedPriority(extractPriority(aiResponse))
                    .sentimentScore(extractSentimentScore(aiResponse))
                    .imageVerified(
                            cvResponse != null
                                    ? cvResponse.isImageValid()
                                    : uploadedFile != null)
                    .confidenceScore(
                            cvResponse != null && cvResponse.getConfidence() != null
                                    ? cvResponse.getConfidence()
                                    : calculateConfidence(aiResponse))
                    .fraudScore(
                            cvResponse != null && cvResponse.getFraudScore() != null
                                    ? cvResponse.getFraudScore()
                                    : extractFraudScore(aiResponse))
                    .fraudLevel(
                            cvResponse != null && cvResponse.getFraudLevel() != null
                                    ? cvResponse.getFraudLevel()
                                    : extractFraudLevel(aiResponse))
                    .build();

            aiAnalysisRepository.save(analysis);

            // 8) Save history
            complaintStatusHistoryRepository.save(
                    ComplaintStatusHistory.builder()
                            .complaint(complaint)
                            .status(complaint.getStatus())
                            .updatedBy(currentUser)
                            .remarks("Complaint created and analyzed by AI")
                            .build());

            // 9) Audit + search + broker events after commit
            Complaint finalComplaint = complaint;
            CloudUploadResult finalUploadedFile = uploadedFile;

                /// OLD STYLE
//                new Runnable() {
//                    @Override
//                    public void run() {
//                        rabbitEventPublisher.publishComplaintEvent(event);
//                    }
//                }
            runAfterCommit(() -> {
                // Audit: complaint created
                rabbitEventPublisher.publishAuditEvent(
                        AuditEvent.builder()
                                .actorId(currentUser.getId())
                                .actionType(ActionType.CREATE)
                                .entityName(EntityNameType.COMPLAINT)
                                .entityId(finalComplaint.getId())
                                .newValue(finalComplaint.getComplaintId())
                                .remarks("Citizen created complaint")
                                .build()
                );

                // Search index
                complaintSearchSyncService.indexComplaint(finalComplaint);


//                ComplaintSearchDocument doc = ComplaintSearchDocument.builder()
//                        .id(String.valueOf(complaint.getId()))
//                        .complaintDbId(complaint.getId())
//                        .complaintId(complaint.getComplaintId())
//                        .title(complaint.getTitle())
//                        .description(complaint.getDescription())
//                        .category(complaint.getCategory())
//                        .status(complaint.getStatus())
//                        .priority(complaint.getPriority())
//                        .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
//                        .departmentName(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
//                        .officerName(complaint.getOfficer() != null ? complaint.getOfficer().getFullName() : null)
//                        .citizenName(complaint.getCitizen() != null ? complaint.getCitizen().getFullName() : null)
//                        .locationHint(complaint.getLocationHint())
//                        .latitude(complaint.getLatitude())
//                        .longitude(complaint.getLongitude())
//                        .createdAt(complaint.getCreatedAt())
//                        .updatedAt(complaint.getUpdatedAt())
//                        .build();


                // Push notification to citizen
                rabbitEventPublisher.publishNotificationJob(
                        PushNotificationEvent.builder()
                                .eventType("COMPLAINT_CREATED")
                                .userId(currentUser.getId())
                                .title("Complaint Submitted")
                                .body("Your complaint " + finalComplaint.getComplaintId() + " has been submitted successfully.")
                                .complaintId(finalComplaint.getComplaintId())
                                .data(Map.of(
                                        "complaintId", finalComplaint.getComplaintId(),
                                        "type", "COMPLAINT_CREATED",
                                        "status", finalComplaint.getStatus().name()))
                                .build()
                );

                // Complaint created event
                rabbitEventPublisher.publishComplaintEvent(
                        ComplaintEvent.builder()
                                .eventType(ComplaintEventType.COMPLAINT_CREATED)
                                .complaintDbId(finalComplaint.getId())
                                .complaintId(finalComplaint.getComplaintId())
                                .userId(currentUser.getId())
                                .title(finalComplaint.getTitle())
                                .description(finalComplaint.getDescription())
                                .department(department != null ? department.getName() : null)
                                .category(finalComplaint.getCategory() != null ? finalComplaint.getCategory().name() : null)
                                .priority(finalComplaint.getPriority())
                                .status(finalComplaint.getStatus())
                                .latitude(finalComplaint.getLatitude())
                                .longitude(finalComplaint.getLongitude())
                                .locationHint(finalComplaint.getLocationHint())
                                .primaryImageUrl(finalUploadedFile != null ? finalUploadedFile.getUrl() : null)
                                .imagePublicId(finalUploadedFile != null ? finalUploadedFile.getPublicId() : null)
                                .resourceType(finalUploadedFile != null ? finalUploadedFile.getResourceType() : null)
                                .createdAt(finalComplaint.getCreatedAt())
                                .metadata(Map.of(
                                        "complaintId", finalComplaint.getComplaintId(),
                                        "title", finalComplaint.getTitle(),
                                        "department", department != null ? department.getName() : null,
                                        "category", finalComplaint.getCategory() != null ? finalComplaint.getCategory().name() : null,
                                        "priority", finalComplaint.getPriority() != null ? finalComplaint.getPriority().name() : null,
                                        "status", finalComplaint.getStatus() != null ? finalComplaint.getStatus().name() : null,
                                        "latitude", finalComplaint.getLatitude(),
                                        "longitude", finalComplaint.getLongitude(),
                                        "locationHint", finalComplaint.getLocationHint()
                                ))
                                .build()
                );
            });

            // 10) Assign officer synchronously
            assignOfficerIfAvailable(complaint, department, aiResponse);

            ComplaintAssignment activeAssignment = complaintAssignmentRepository
                    .findByComplaint_IdAndActiveTrue(complaint.getId())
                    .orElse(null);

            if (activeAssignment != null && activeAssignment.getOfficer() != null) {
                User assignedOfficer = activeAssignment.getOfficer();

                runAfterCommit(() -> {
                    rabbitEventPublisher.publishAuditEvent(
                            AuditEvent.builder()
                                    .actorId(currentUser.getId())
                                    .actionType(ActionType.ASSIGN)
                                    .entityName(EntityNameType.COMPLAINT_ASSIGNMENT)
                                    .entityId(finalComplaint.getId())
                                    .newValue(assignedOfficer.getId())
                                    .remarks("Complaint assigned to officer")
                                    .build()
                    );

                    rabbitEventPublisher.publishNotificationJob(
                            PushNotificationEvent.builder()
                                    .eventType("COMPLAINT_ASSIGNED")
                                    .userId(currentUser.getId())
                                    .officerId(assignedOfficer.getId())
                                    .title("New Complaint Assigned")
                                    .body("Complaint " + finalComplaint.getComplaintId() + " has been assigned.")
                                    .complaintId(finalComplaint.getComplaintId())
                                    .data(Map.of(
                                            "complaintId", finalComplaint.getComplaintId(),
                                            "type", "COMPLAINT_ASSIGNED",
                                            "status", finalComplaint.getStatus().name()))
                                    .build()
                    );

                    rabbitEventPublisher.publishComplaintEvent(
                            ComplaintEvent.builder()
                                    .eventType(ComplaintEventType.COMPLAINT_ASSIGNED)
                                    .complaintDbId(finalComplaint.getId())
                                    .complaintId(finalComplaint.getComplaintId())
                                    .userId(currentUser.getId())
                                    .officerId(assignedOfficer.getId())
                                    .title(finalComplaint.getTitle())
                                    .description(finalComplaint.getDescription())
                                    .department(finalComplaint.getDepartment() != null ? finalComplaint.getDepartment().getName() : null)
                                    .category(finalComplaint.getCategory() != null ? finalComplaint.getCategory().name() : null)
                                    .priority(finalComplaint.getPriority())
                                    .status(finalComplaint.getStatus())
                                    .createdAt(finalComplaint.getCreatedAt())
                                    .metadata(Map.of(
                                            "complaintId", finalComplaint.getComplaintId(),
                                            "title", finalComplaint.getTitle(),
                                            "department", finalComplaint.getDepartment() != null ? finalComplaint.getDepartment().getName() : null,
                                            "category", finalComplaint.getCategory() != null ? finalComplaint.getCategory().name() : null,
                                            "priority", finalComplaint.getPriority() != null ? finalComplaint.getPriority().name() : null,
                                            "status", finalComplaint.getStatus() != null ? finalComplaint.getStatus().name() : null
                                    ))
                                    .build()
                    );
                });
            }

            // 11) CV-based audit after commit
            if (cvResponse != null && (cvResponse.isDuplicate() || cvResponse.isTextMismatch())) {
                ComplaintStatusType finalOldStatus = oldStatusBeforeCV;
                ComplaintStatusType finalNewStatus = complaint.getStatus();

                runAfterCommit(() -> rabbitEventPublisher.publishAuditEvent(
                        AuditEvent.builder()
                                .actorId(currentUser.getId())
                                .actionType(ActionType.UPDATE)
                                .entityName(EntityNameType.COMPLAINT)
                                .entityId(finalComplaint.getId())
                                .oldValue(finalOldStatus)
                                .newValue(finalNewStatus)
                                .remarks("Complaint moved to UNDER_REVIEW due to CV fraud check")
                                .build()
                ));
            }

            return buildComplaintResponseForCitizen(complaint);

        } catch (Exception e) {
            if (!TransactionSynchronizationManager.isSynchronizationActive()
                    && uploadedFile != null
                    && uploadedFile.getPublicId() != null) {
                complaintLifecycleService.safeDeleteCloudFile(
                        uploadedFile.getPublicId(),
                        uploadedFile.getResourceType()
                );
            }
            throw e;
        }
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private String extractDepartment(AiAnalysisResponse aiResponse) {
        if (aiResponse == null || aiResponse.getAnalysis() == null) {
            return null;
        }
        return aiResponse.getAnalysis().getDepartment();
    }

    private String extractPriority(AiAnalysisResponse aiResponse) {
        if (aiResponse == null || aiResponse.getAnalysis() == null) {
            return null;
        }
        return aiResponse.getAnalysis().getPriority();
    }

    private Double extractSentimentScore(AiAnalysisResponse aiResponse) {
        if (aiResponse == null
                || aiResponse.getAnalysis() == null
                || aiResponse.getAnalysis().getSentiment() == null) {
            return 0.0;
        }
        return aiResponse.getAnalysis().getSentiment().getScore();
    }

    private String extractStatus(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return "OPEN";
        }
        return aiResponse.getStatus();
    }

    private Integer extractFraudScore(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return 0;
        }
        return aiResponse.resolveRiskScore();
    }

    private String extractFraudLevel(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return "SAFE";
        }
        return aiResponse.resolveRiskLevel();
    }

    private Department resolveDepartment(AiAnalysisResponse aiResponse) {
        String departmentName = extractDepartment(aiResponse);

        if (departmentName == null || departmentName.isBlank()) {
            return departmentRepository.findByNameIgnoreCase("Other")
                    .orElseThrow(() -> new RuntimeException("Default department 'Other' not found"));
        }

        String normalized = departmentName.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "electricity", "power supply issues", "streetlights & public lighting" ->
                    departmentRepository.findByNameIgnoreCase("Electricity")
                            .orElseThrow(() -> new RuntimeException("Department Electricity not found"));

            case "road & transportation", "road damage & potholes", "parking issues",
                 "footpaths & pedestrian infrastructure" -> departmentRepository.findByNameIgnoreCase("Roads")
                    .orElseThrow(() -> new RuntimeException("Department Roads not found"));

            case "waste management", "garbage dumping & black spots", "garbage collection", "mosquito & pest control",
                 "others" -> departmentRepository.findByNameIgnoreCase("Sanitation")
                    .orElseThrow(() -> new RuntimeException("Department Sanitation not found"));

            case "water leakage", "water supply issues", "water" -> departmentRepository.findByNameIgnoreCase("Water")
                    .orElseThrow(() -> new RuntimeException("Department Water not found"));

            case "health & sanitation", "health" -> departmentRepository.findByNameIgnoreCase("Health")
                    .orElseThrow(() -> new RuntimeException("Department Health not found"));

            case "education" -> departmentRepository.findByNameIgnoreCase("Education")
                    .orElseThrow(() -> new RuntimeException("Department Education not found"));

            case "administration" -> departmentRepository.findByNameIgnoreCase("Administration")
                    .orElseThrow(() -> new RuntimeException("Department Administration not found"));

            default -> departmentRepository.findByNameIgnoreCase("Other")
                    .orElseThrow(() -> new RuntimeException("Department Other not found"));
        };
    }

    private String buildTitle(String text) {
        if (text == null || text.isBlank()) {
            return "Complaint";
        }
        String[] words = text.trim().split("\\s+");
        return String.join(" ", Arrays.copyOfRange(words, 0, Math.min(words.length, 8)));
    }

    private ComplaintCategoryType resolveCategory(AiAnalysisResponse aiResponse) {
        String raw = extractDepartment(aiResponse);

        if (raw == null || raw.isBlank()) {
            return ComplaintCategoryType.OTHER;
        }

        String value = raw.trim().toLowerCase(Locale.ROOT);

        return switch (value) {
            case "road", "roads" -> ComplaintCategoryType.ROAD;
            case "garbage", "sanitation", "drainage", "sewage" -> ComplaintCategoryType.SANITATION;
            case "water" -> ComplaintCategoryType.WATER;
            case "electricity", "power" -> ComplaintCategoryType.ELECTRICITY;
            default -> ComplaintCategoryType.OTHER;
        };
    }

    private PriorityType mapPriority(AiAnalysisResponse aiResponse) {
        String priority = extractPriority(aiResponse);

        if (priority == null) {
            return PriorityType.MEDIUM;
        }

        return switch (priority.trim().toLowerCase(Locale.ROOT)) {
            case "high" -> PriorityType.HIGH;
            case "low" -> PriorityType.LOW;
            default -> PriorityType.MEDIUM;
        };
    }

    private ComplaintStatusType mapStatus(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return ComplaintStatusType.PENDING;
        }

        // AI fraud/NLP signals are strictly advisory and must never auto-reject a complaint.
        if (aiResponse.isManualReviewFlagged()) {
            return ComplaintStatusType.UNDER_REVIEW;
        }

        String legacyStatus = extractStatus(aiResponse);
        if (legacyStatus != null) {
            switch (legacyStatus.trim().toUpperCase(Locale.ROOT)) {
                case "REJECTED", "UNDER_REVIEW", "HIGH_RISK", "MEDIUM_RISK" -> {
                    return ComplaintStatusType.UNDER_REVIEW;
                }
                default -> {
                    // Fall through to PENDING
                }
            }
        }
        return ComplaintStatusType.PENDING;
    }

    private double calculateConfidence(AiAnalysisResponse aiResponse) {
        if (aiResponse == null) {
            return 0.0;
        }
        Double calibrated = aiResponse.resolveCalibratedConfidence();
        return calibrated != null ? calibrated : 0.0;
    }

    private void assignOfficerIfAvailable(
            Complaint complaint,
            Department department,
            AiAnalysisResponse aiResponse) {
        if (department == null || department.getId() == null) {
            throw new RuntimeException("Department not found for complaint routing");
        }

        List<User> officers = userRepository.findByRoleAndDepartment_IdAndAccountStatusType(
                RoleType.OFFICER,
                department.getId(),
                AccountStatusType.ACTIVE);

        if (officers == null || officers.isEmpty()) {
            complaint.setStatus(ComplaintStatusType.PENDING);
            complaintRepository.save(complaint);

            auditLogService.logAudit(
                    userService.getCurrentUser(),
                    ActionType.UPDATE,
                    EntityNameType.COMPLAINT,
                    complaint.getId(),
                    ComplaintStatusType.IN_PROGRESS,
                    ComplaintStatusType.PENDING,
                    "No active officer available, complaint kept pending");

            return;
        }

        User selectedOfficer = selectBestOfficer(officers, complaint, aiResponse);

        if (selectedOfficer == null) {
            complaint.setStatus(ComplaintStatusType.PENDING);
            complaintRepository.save(complaint);
            return;
        }

        boolean alreadyAssigned = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .isPresent();

        if (alreadyAssigned) {
            return;
        }

        ComplaintAssignment assignment = ComplaintAssignment.builder()
                .complaint(complaint)
                .officer(selectedOfficer)
                .assignedBy(null)
                .active(true)
                .assignmentType(AssignmentType.AUTO)
                .assignmentStatus(AssignmentStatusType.PENDING)
                .matchScore(calculateMatchScore(selectedOfficer, complaint, aiResponse))
                .routingReason(buildRoutingReason(selectedOfficer, complaint, aiResponse))
                .remarks("Auto-assigned by system")
                .dueAt(calculateDueAt(complaint.getPriority()))
                .build();

        complaintAssignmentRepository.save(assignment);

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.ASSIGN,
                EntityNameType.COMPLAINT_ASSIGNMENT,
                complaint.getId(),
                null,
                selectedOfficer.getId(),
                "Complaint auto-assigned to officer");

        if (complaint.getStatus() != ComplaintStatusType.UNDER_REVIEW) {
            complaint.setStatus(ComplaintStatusType.IN_PROGRESS);
        }

        complaintRepository.save(complaint);
    }

    private User selectBestOfficer(List<User> officers, Complaint complaint, AiAnalysisResponse aiResponse) {
        return officers.stream()
                .filter(officer -> officer.getDepartment() != null)
                .min((o1, o2) -> {
                    int load1 = complaintAssignmentRepository.countActiveAssignmentsByOfficerId(o1.getId());
                    int load2 = complaintAssignmentRepository.countActiveAssignmentsByOfficerId(o2.getId());

                    if (load1 != load2) {
                        return Integer.compare(load1, load2);
                    }

                    // tie-breaker: choose officer with better match score
                    double score1 = calculateMatchScore(o1, complaint, aiResponse);
                    double score2 = calculateMatchScore(o2, complaint, aiResponse);
                    return Double.compare(score2, score1); // higher score first
                })
                .orElse(null);
    }

    private Double calculateMatchScore(User officer, Complaint complaint, AiAnalysisResponse aiResponse) {
        double score = 50.0;

        if (officer.getDepartment() != null && complaint.getDepartment() != null
                && officer.getDepartment().getId().equals(complaint.getDepartment().getId())) {
            score += 30.0;
        }

        int activeCount = complaintAssignmentRepository.countActiveAssignmentsByOfficerId(officer.getId());
        score -= Math.min(activeCount * 5.0, 30.0);

        if (aiResponse != null && aiResponse.getAnalysis() != null) {
            String predictedDepartment = aiResponse.getAnalysis().getDepartment();
            if (predictedDepartment != null && complaint.getDepartment() != null
                    && predictedDepartment.equalsIgnoreCase(complaint.getDepartment().getName())) {
                score += 20.0;
            }
        }

        return Math.max(0, Math.min(100, score));
    }

    private String buildRoutingReason(User officer, Complaint complaint, AiAnalysisResponse aiResponse) {
        StringBuilder reason = new StringBuilder();

        reason.append("Auto-routed to officer ")
                .append(officer.getFirstName()).append(" ").append(officer.getLastName())
                .append(" based on department match");

        int activeCount = complaintAssignmentRepository.countActiveAssignmentsByOfficerId(officer.getId());
        reason.append(", lowest workload=").append(activeCount);

        if (complaint.getPriority() != null) {
            reason.append(", complaint priority=").append(complaint.getPriority().name());
        }

        if (aiResponse != null && aiResponse.getAnalysis() != null
                && aiResponse.getAnalysis().getKeywords() != null
                && !aiResponse.getAnalysis().getKeywords().isEmpty()) {
            reason.append(", AI keywords=").append(aiResponse.getAnalysis().getKeywords());
        }

        return reason.toString();
    }

    private LocalDateTime calculateDueAt(PriorityType priority) {
        LocalDateTime now = LocalDateTime.now();

        return switch (priority != null ? priority : PriorityType.MEDIUM) {
            case HIGH -> now.plusHours(24);
            case MEDIUM -> now.plusHours(48);
            case LOW -> now.plusHours(72);
        };
    }


    @Override
    @Transactional
    public OfficerComplaintResponse updateComplaintStatusForOfficer(
            String complaintId,
            UpdateComplaintStatusRequest request) {
        return updateComplaintStatusForOfficer(
                complaintId,
                ComplaintStatusUpdateRequest.fromLegacy(request),
                request != null ? request.getImage() : null
        );
    }

    @Override
    @Transactional
    public OfficerComplaintResponse updateComplaintStatusForOfficer(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile image) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = complaintLifecycleService.transitionStatus(complaintId, request, image);
        ComplaintAssignment assignment = complaintAssignmentRepository
                .findFirstByComplaint_IdAndActiveTrueOrderByAssignedAtDesc(complaint.getId())
                .or(() -> complaintAssignmentRepository.findByComplaintIdAndOfficerId(complaint.getId(), currentUser.getId()))
                .or(() -> complaintAssignmentRepository.findByComplaint_Id(complaint.getId()))
                .orElse(null);

        return buildComplaintResponseForOfficer(complaint, assignment);
    }

    @Override
    @Transactional
    public SuperAdminComplaintResponse updateComplaintStatusForSuperAdmin(
            String complaintId,
            UpdateComplaintStatusRequest request) {
        Complaint complaint = complaintLifecycleService.transitionStatus(
                complaintId,
                ComplaintStatusUpdateRequest.fromLegacy(request),
                request != null ? request.getImage() : null
        );
        return buildComplaintResponseForSuperAdmin(complaint);
    }

    @Override
    @Transactional
    public DepartmentAdminComplaintResponse updateComplaintStatusForAdmin(
            String complaintId,
            UpdateComplaintStatusRequest request) {
        return updateComplaintStatusForAdmin(
                complaintId,
                ComplaintStatusUpdateRequest.fromLegacy(request),
                request != null ? request.getImage() : null
        );
    }

    @Override
    @Transactional
    public DepartmentAdminComplaintResponse updateComplaintStatusForAdmin(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile image) {
        Complaint complaint = complaintLifecycleService.transitionStatus(complaintId, request, image);
        ComplaintAssignment assignment = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .or(() -> complaintAssignmentRepository.findByComplaint_Id(complaint.getId()))
                .orElse(null);

        return assignment != null
                ? buildComplaintResponseForDepartmentAdmin(complaint, assignment)
                : buildComplaintResponseForDepartmentAdmin(complaint);
    }

    @Override
    @Transactional
    public void deleteComplaintByComplaintId(String complaintId) {

        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User currentUser = userService.getCurrentUser();
        boolean isOwner = complaint.getUser() != null
                && complaint.getUser().getId().equals(currentUser.getId());
        boolean isSuperAdmin = currentUser.getRole() == RoleType.SUPER_ADMIN;

        if (!isOwner && !isSuperAdmin) {
            throw new AccessDeniedException("You are not allowed to delete this complaint");
        }

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException(
                    "Resolved or rejected complaints cannot be deleted");
        }

        ComplaintAssignment activeAssignment = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .orElse(null);

        Long officerId = (activeAssignment != null && activeAssignment.getOfficer() != null)
                ? activeAssignment.getOfficer().getId()
                : null;

        // delete cloud files only AFTER database delete commits
        complaintLifecycleService.deleteCloudFilesAfterCommit(complaint.getComplaintFiles());

        // detach notifications if needed
        if (complaint.getNotifications() != null) {
            for (Notification notification : complaint.getNotifications()) {
                notification.setComplaint(null);
            }
        }

        Complaint finalComplaint = complaint;
        Long finalOfficerId = officerId;

        // after commit events
        runAfterCommit(() -> {

            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(currentUser.getId())
                            .actionType(ActionType.DELETE)
                            .entityName(EntityNameType.COMPLAINT)
                            .entityId(finalComplaint.getId())
                            .oldValue(finalComplaint.getComplaintId())
                            .newValue(null)
                            .remarks("Complaint deleted")
                            .build()
            );

            // file deletion audit events
            if (finalComplaint.getComplaintFiles() != null) {
                for (ComplaintFile file : finalComplaint.getComplaintFiles()) {
                    if (file.getPublicId() != null) {
                        rabbitEventPublisher.publishAuditEvent(
                                AuditEvent.builder()
                                        .actorId(currentUser.getId())
                                        .actionType(ActionType.DELETE)
                                        .entityName(EntityNameType.COMPLAINT_FILE)
                                        .entityId(finalComplaint.getId())
                                        .oldValue(file.getPublicId())
                                        .newValue(null)
                                        .remarks("Complaint file deleted from cloud storage")
                                        .build()
                        );
                    }
                }
            }

            rabbitEventPublisher.publishComplaintEvent(
                    ComplaintEvent.builder()
                            .eventType(ComplaintEventType.COMPLAINT_DELETED)
                            .complaintDbId(finalComplaint.getId())
                            .complaintId(finalComplaint.getComplaintId())
                            .userId(finalComplaint.getUser() != null ? finalComplaint.getUser().getId() : null)
                            .officerId(finalOfficerId)
                            .title(finalComplaint.getTitle())
                            .description(finalComplaint.getDescription())
                            .department(finalComplaint.getDepartment() != null ? finalComplaint.getDepartment().getName() : null)
                            .category(finalComplaint.getCategory() != null ? finalComplaint.getCategory().name() : null)
                            .priority(finalComplaint.getPriority())
                            .status(finalComplaint.getStatus())
                            .latitude(finalComplaint.getLatitude())
                            .longitude(finalComplaint.getLongitude())
                            .locationHint(finalComplaint.getLocationHint())
                            .createdAt(finalComplaint.getCreatedAt())
                            .metadata(Map.of(
                                    "complaintId", finalComplaint.getComplaintId(),
                                    "title", finalComplaint.getTitle(),
                                    "status", "DELETED",
                                    "deletedAt", LocalDateTime.now().toString()
                            ))
                            .build()
            );

            rabbitEventPublisher.publishNotificationJob(
                    PushNotificationEvent.builder()
                            .eventType("COMPLAINT_DELETED")
                            .userId(finalComplaint.getUser() != null ? finalComplaint.getUser().getId() : null)
                            .officerId(finalOfficerId)
                            .title("Complaint Deleted")
                            .body("Your complaint " + finalComplaint.getComplaintId() + " has been deleted.")
                            .complaintId(finalComplaint.getComplaintId())
                            .data(Map.of(
                                    "complaintId", finalComplaint.getComplaintId(),
                                    "title", finalComplaint.getTitle(),
                                    "status", "DELETED",
                                    "deletedAt", LocalDateTime.now().toString()
                            ))
                            .build()
            );

            complaintSearchSyncService.deleteComplaintIndex(finalComplaint.getId());
        });

        complaintRepository.delete(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SuperAdminComplaintResponse> getAllComplaints(
            String search,
            PriorityType priority,
            ComplaintStatusType complaintStatus,
            AssignmentStatusType assignmentStatus,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        Specification<ComplaintAssignment> spec = (root, query, cb) -> cb.conjunction();

        // Filter by complaint fields through complaint relation
        if (search != null && !search.isBlank()) {
            String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.or(
                        cb.like(cb.lower(complaint.get("title")), like),
                        cb.like(cb.lower(complaint.get("description")), like),
                        cb.like(cb.lower(complaint.get("complaintId")), like));
            });
        }

        if (priority != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("priority"), priority);
            });
        }

        if (complaintStatus != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("status"), complaintStatus);
            });
        }

        if (assignmentStatus != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignmentStatus"), assignmentStatus));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.ASSIGNMENT_SORT_FIELDS, "assignedAt"
        );

        Page<ComplaintAssignment> result = complaintAssignmentRepository.findAll(spec, pageable);

        return result.map(a -> buildComplaintResponseForSuperAdmin(a.getComplaint()));
    }

    public SuperAdminComplaintResponse getComplaintByComplaintIdForSuperAdmin(String complaintId) {
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        return buildComplaintResponseForSuperAdmin(complaint);
    }

    public DepartmentAdminComplaintResponse getComplaintByComplaintIdForDepartmentAdmin(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null
                    || complaint.getDepartment() == null
                    || !currentUser.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                throw new AccessDeniedException("You can only view complaints belonging to your department");
            }
        }
        return buildComplaintResponseForDepartmentAdmin(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public CitizenComplaintResponse getComplaintByComplaintIdForCitizen(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);
        return buildComplaintResponseForCitizen(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentAdminComplaintResponse> getComplaintsAssignedToDepartmentAdmin(
            String search,
            PriorityType priority,
            ComplaintStatusType complaintStatus,
            AssignmentStatusType assignmentStatus,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        // Get current logged-in department admin department
        Long currentDepartmentId = userService.getCurrentUser().getDepartment().getId();

        Specification<ComplaintAssignment> spec = (root, query, cb) -> cb.conjunction();

        // Only complaints from current admin's department
        spec = spec.and((root, query, cb) -> {
            var complaint = root.join("complaint");
            return cb.equal(complaint.get("department").get("id"), currentDepartmentId);
        });

        if (search != null && !search.isBlank()) {
            String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.or(
                        cb.like(cb.lower(complaint.get("title")), like),
                        cb.like(cb.lower(complaint.get("description")), like),
                        cb.like(cb.lower(complaint.get("complaintId")), like));
            });
        }

        if (priority != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("priority"), priority);
            });
        }

        if (complaintStatus != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("status"), complaintStatus);
            });
        }

        if (assignmentStatus != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignmentStatus"), assignmentStatus));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.ASSIGNMENT_SORT_FIELDS, "assignedAt"
        );

        Page<ComplaintAssignment> result = complaintAssignmentRepository.findAll(spec, pageable);

        return result.map(a -> buildComplaintResponseForDepartmentAdmin(a.getComplaint(), a));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OfficerComplaintResponse> getComplaintsAssignedToOfficer(
            String search,
            PriorityType priority,
            ComplaintStatusType complaintStatus,
            AssignmentStatusType assignmentStatus,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        // Get current logged-in officer
        Long currentOfficerId = userService.getCurrentUser().getId();

        Specification<ComplaintAssignment> spec = (root, query, cb) -> cb.conjunction();

        // Only complaints assigned to current officer
        spec = spec.and((root, query, cb) -> cb.equal(root.get("officer").get("id"), currentOfficerId));

        if (search != null && !search.isBlank()) {
            String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.or(
                        cb.like(cb.lower(complaint.get("title")), like),
                        cb.like(cb.lower(complaint.get("description")), like),
                        cb.like(cb.lower(complaint.get("complaintId")), like));
            });
        }

        if (priority != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("priority"), priority);
            });
        }

        if (complaintStatus != null) {
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.equal(complaint.get("status"), complaintStatus);
            });
        }

        if (assignmentStatus != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignmentStatus"), assignmentStatus));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.ASSIGNMENT_SORT_FIELDS, "assignedAt"
        );

        Page<ComplaintAssignment> result = complaintAssignmentRepository.findAll(spec, pageable);

        return result.map(a -> buildComplaintResponseForOfficer(a.getComplaint(), a));
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerComplaintResponse getComplaintsAssignedToOfficerById(String complaintId) {

        // Get current logged-in officer
        Long currentOfficerId = userService.getCurrentUser().getId();

        // Find complaint
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        // Find assignment for current officer
        ComplaintAssignment assignment = complaintAssignmentRepository
                .findByComplaintIdAndOfficerId(complaint.getId(), currentOfficerId)
                .orElseThrow(() -> new AccessDeniedException("Complaint is not assigned to this officer"));

        // Build response
        return buildComplaintResponseForOfficer(complaint, assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentAdminComplaintResponse> getComplaintsOfCurrentUserDepartment(
            String search,
            PriorityType priority,
            ComplaintStatusType status,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        return getComplaintsOfCurrentUserDepartment(
                search, priority, status, null, null, null, null, page, size, sortBy, sortDir
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentAdminComplaintResponse> getComplaintsOfCurrentUserDepartment(
            String search,
            PriorityType priority,
            ComplaintStatusType status,
            ComplaintCategoryType category,
            Long officerId,
            Boolean assigned,
            Boolean overdue,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        User currentUser = userService.getCurrentUser();

        if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN && currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only department admin or super admin can access department complaints");
        }

        if (currentUser.getDepartment() == null || currentUser.getDepartment().getId() == null) {
            throw new AccessDeniedException("Current user does not belong to any department");
        }

        Long departmentId = currentUser.getDepartment().getId();

        Specification<Complaint> spec = (root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId);

        if (search != null && !search.isBlank()) {
            String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like),
                    cb.like(cb.lower(root.get("complaintId")), like),
                    cb.like(cb.lower(root.get("locationHint")), like)));
        }

        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (category != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        }

        if (officerId != null) {
            spec = spec.and((root, query, cb) -> {
                var sub = query.subquery(Long.class);
                var assignmentRoot = sub.from(ComplaintAssignment.class);
                sub.select(assignmentRoot.get("complaint").get("id"))
                        .where(
                                cb.equal(assignmentRoot.get("complaint").get("id"), root.get("id")),
                                cb.isTrue(assignmentRoot.get("active")),
                                cb.equal(assignmentRoot.get("officer").get("id"), officerId)
                        );
                return cb.exists(sub);
            });
        }

        if (assigned != null) {
            spec = spec.and((root, query, cb) -> {
                var sub = query.subquery(Long.class);
                var assignmentRoot = sub.from(ComplaintAssignment.class);
                sub.select(assignmentRoot.get("complaint").get("id"))
                        .where(
                                cb.equal(assignmentRoot.get("complaint").get("id"), root.get("id")),
                                cb.isTrue(assignmentRoot.get("active"))
                        );
                return Boolean.TRUE.equals(assigned) ? cb.exists(sub) : cb.not(cb.exists(sub));
            });
        }

        if (overdue != null) {
            LocalDateTime now = LocalDateTime.now();
            spec = spec.and((root, query, cb) -> {
                var sub = query.subquery(Long.class);
                var assignmentRoot = sub.from(ComplaintAssignment.class);
                sub.select(assignmentRoot.get("complaint").get("id"))
                        .where(
                                cb.equal(assignmentRoot.get("complaint").get("id"), root.get("id")),
                                cb.isTrue(assignmentRoot.get("active")),
                                cb.lessThan(assignmentRoot.get("dueAt"), now)
                        );
                var notClosed = cb.not(root.get("status").in(ComplaintStatusType.RESOLVED, ComplaintStatusType.REJECTED));
                var isOverdue = cb.and(notClosed, cb.exists(sub));
                return Boolean.TRUE.equals(overdue) ? isOverdue : cb.not(isOverdue);
            });
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.COMPLAINT_SORT_FIELDS, "createdAt"
        );

        return complaintRepository.findAll(spec, pageable)
                .map(this::buildComplaintResponseForDepartmentAdmin);
    }

    @Override
    @Transactional
    public DepartmentAdminComplaintResponse updateComplaintPriority(
            String complaintId,
            ComplaintPriorityUpdateRequest request) {
        if (request == null || request.getPriority() == null) {
            throw new BadRequestException("Priority and reason are required");
        }
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadScopedComplaintForAdmin(complaintId, currentUser);

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Closed complaints cannot have their priority changed");
        }

        PriorityType oldPriority = complaint.getPriority();
        PriorityType newPriority = request.getPriority();
        if (oldPriority == newPriority) {
            throw new IllegalStateException("Complaint already has priority " + newPriority.name());
        }

        String trimmedReason = request.getReason().trim();
        complaint.setPriority(newPriority);
        complaint.setUpdatedAt(LocalDateTime.now());
        Complaint savedComplaint = complaintRepository.save(complaint);

        ComplaintStatusHistory history = complaintStatusHistoryRepository.save(
                ComplaintStatusHistory.builder()
                        .complaint(savedComplaint)
                        .status(savedComplaint.getStatus())
                        .remarks("Priority changed from " + oldPriority + " to " + newPriority + ": " + trimmedReason)
                        .updatedBy(currentUser)
                        .build()
        );
        if (history != null && savedComplaint.getStatusHistory() != null) {
            savedComplaint.getStatusHistory().add(history);
        }

        Long complaintDbId = savedComplaint.getId();
        runAfterCommit(() -> {
            complaintSearchSyncService.indexComplaint(savedComplaint);
            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(currentUser.getId())
                            .actionType(ActionType.UPDATE)
                            .entityName(EntityNameType.COMPLAINT)
                            .entityId(complaintDbId)
                            .oldValue(oldPriority != null ? oldPriority.name() : null)
                            .newValue(newPriority.name())
                            .remarks(trimmedReason)
                            .build()
            );
        });

        return buildComplaintResponseForDepartmentAdmin(savedComplaint);
    }

    @Override
    @Transactional
    public EscalationResponseDto escalateComplaint(
            String complaintId,
            ComplaintEscalationRequest request) {
        if (request == null || request.getLevel() == null) {
            throw new BadRequestException("Escalation level and reason are required");
        }
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadScopedComplaintForAdmin(complaintId, currentUser);

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Closed complaints cannot be escalated");
        }

        User escalatedTo = null;
        if (request.getEscalatedToUserId() != null) {
            escalatedTo = userRepository.findById(request.getEscalatedToUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Escalation target user not found"));
            if (escalatedTo.getAccountStatusType() != AccountStatusType.ACTIVE) {
                throw new IllegalStateException("Escalation target user is not active");
            }
            if (escalatedTo.getRole() != RoleType.DEPARTMENT_ADMIN && escalatedTo.getRole() != RoleType.SUPER_ADMIN) {
                throw new BadRequestException("Complaints can only be escalated to a department admin or super admin");
            }
            if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN
                    && escalatedTo.getRole() == RoleType.DEPARTMENT_ADMIN) {
                if (escalatedTo.getDepartment() == null
                        || !escalatedTo.getDepartment().getId().equals(currentUser.getDepartment().getId())) {
                    throw new AccessDeniedException("Cannot escalate complaint to an admin of another department");
                }
            }
        }

        Escalation existing = escalationRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        EscalationLevel previousLevel = existing != null ? existing.getLevel() : null;
        if (existing != null && existing.getLevel() != null
                && existing.getLevel().ordinal() >= request.getLevel().ordinal()) {
            throw new IllegalStateException("Complaint is already escalated at level " + existing.getLevel().name());
        }

        String trimmedReason = request.getReason().trim();
        Escalation target = existing != null
                ? existing
                : Escalation.builder().complaint(complaint).build();
        target.setLevel(request.getLevel());
        target.setEscalatedTo(escalatedTo);
        target.setReason(trimmedReason);

        Escalation savedEscalation = escalationRepository.save(target);
        complaint.setEscalation(savedEscalation);
        complaint.setUpdatedAt(LocalDateTime.now());
        Complaint savedComplaint = complaintRepository.save(complaint);

        ComplaintStatusHistory history = complaintStatusHistoryRepository.save(
                ComplaintStatusHistory.builder()
                        .complaint(savedComplaint)
                        .status(savedComplaint.getStatus())
                        .remarks("Complaint escalated to " + request.getLevel().name() + ": " + trimmedReason)
                        .updatedBy(currentUser)
                        .build()
        );
        if (history != null && savedComplaint.getStatusHistory() != null) {
            savedComplaint.getStatusHistory().add(history);
        }

        Long complaintDbId = savedComplaint.getId();
        String publicComplaintId = savedComplaint.getComplaintId();
        Long escalatedToId = escalatedTo != null ? escalatedTo.getId() : null;
        runAfterCommit(() -> {
            complaintSearchSyncService.indexComplaint(savedComplaint);
            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(currentUser.getId())
                            .actionType(ActionType.ESCALATE)
                            .entityName(EntityNameType.COMPLAINT)
                            .entityId(complaintDbId)
                            .oldValue(previousLevel != null ? previousLevel.name() : null)
                            .newValue(request.getLevel().name())
                            .remarks(trimmedReason)
                            .build()
            );

            if (escalatedToId != null) {
                rabbitEventPublisher.publishNotificationJob(
                        PushNotificationEvent.builder()
                                .eventType("COMPLAINT_ESCALATED")
                                .userId(escalatedToId)
                                .title("Complaint Escalated (" + request.getLevel().name() + ")")
                                .body("Complaint " + publicComplaintId + " has been escalated for attention.")
                                .complaintId(publicComplaintId)
                                .data(Map.of(
                                        "complaintId", publicComplaintId,
                                        "level", request.getLevel().name()
                                ))
                                .build()
                );
            }
        });

        return complaintSubResourceMapper.toEscalationResponseDto(savedEscalation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintCommentResponseDto> getOfficerComments(String complaintId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.OFFICER) {
            throw new AccessDeniedException("Only officers can view officer complaint notes");
        }
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        boolean isAssigned = complaintAssignmentRepository
                .findByComplaintIdAndOfficerId(complaint.getId(), currentUser.getId())
                .isPresent();
        if (!isAssigned) {
            throw new AccessDeniedException("Complaint is not assigned to this officer");
        }

        return complaintCommentRepository.findByComplaint_IdOrderByCreatedAtAsc(complaint.getId())
                .stream()
                .map(complaintSubResourceMapper::toCommentResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintCommentResponseDto addOfficerComment(String complaintId, OfficerCommentCreateRequest request) {
        if (request == null || request.getVisibility() == null) {
            throw new BadRequestException("Comment message and visibility are required");
        }
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.OFFICER) {
            throw new AccessDeniedException("Only officers can add officer complaint work-notes");
        }

        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        ComplaintAssignment activeAssignment = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .orElse(null);
        boolean isActivelyAssigned = activeAssignment != null
                && activeAssignment.getOfficer() != null
                && activeAssignment.getOfficer().getId().equals(currentUser.getId());
        if (!isActivelyAssigned) {
            throw new AccessDeniedException("You are not actively assigned to this complaint");
        }

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Comments cannot be added to closed complaints");
        }

        boolean visibleToCitizen = request.getVisibility() == CommentVisibilityType.CITIZEN_VISIBLE;
        ComplaintComment comment = ComplaintComment.builder()
                .complaint(complaint)
                .author(currentUser)
                .message(request.getMessage().trim())
                .visibleToCitizen(visibleToCitizen)
                .build();

        ComplaintComment saved = complaintCommentRepository.save(comment);

        Long complaintDbId = complaint.getId();
        String publicComplaintId = complaint.getComplaintId();
        Long commentId = saved.getId();
        Long citizenId = complaint.getUser() != null ? complaint.getUser().getId() : null;
        String visibilityName = request.getVisibility().name();

        runAfterCommit(() -> {
            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(currentUser.getId())
                            .actionType(ActionType.CREATE)
                            .entityName(EntityNameType.COMPLAINT)
                            .entityId(complaintDbId)
                            .newValue(commentId)
                            .remarks("Officer added " + visibilityName + " work-note")
                            .build()
            );

            if (visibleToCitizen && citizenId != null) {
                rabbitEventPublisher.publishNotificationJob(
                        PushNotificationEvent.builder()
                                .eventType("COMPLAINT_COMMENT_ADDED")
                                .userId(citizenId)
                                .title("Update on Complaint " + publicComplaintId)
                                .body("An officer added a public note on your complaint.")
                                .complaintId(publicComplaintId)
                                .data(Map.of("complaintId", publicComplaintId, "visibility", visibilityName))
                                .build()
                );
            }
        });

        return complaintSubResourceMapper.toCommentResponseDto(saved);
    }

    private Complaint loadScopedComplaintForAdmin(String complaintId, User currentUser) {
        if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN && currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only department admin or super admin can manage complaints");
        }
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null
                    || complaint.getDepartment() == null
                    || !currentUser.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                throw new AccessDeniedException("You can only manage complaints belonging to your department");
            }
        }
        return complaint;
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintTrackingResponse getComplaintTrackingDetailsForCitizen(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);
        return complaintDomainMapper.toTrackingResponse(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitizenComplaintResponse> getMyComplaints() {
        User currentUser = userService.getCurrentUser();

        return complaintRepository.findByUser_IdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::buildComplaintResponseForCitizen)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CitizenComplaintResponse> getMyComplaintsPaged(
            String search,
            ComplaintStatusType status,
            PriorityType priority,
            ComplaintCategoryType category,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        User currentUser = userService.getCurrentUser();

        Specification<Complaint> spec = (root, query, cb) ->
                cb.equal(root.get("user").get("id"), currentUser.getId());

        if (search != null && !search.isBlank()) {
            String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("complaintId")), like),
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like),
                    cb.like(cb.lower(root.get("locationHint")), like)
            ));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (category != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.COMPLAINT_SORT_FIELDS, "createdAt"
        );

        Page<CitizenComplaintResponse> pageResult = complaintRepository.findAll(spec, pageable)
                .map(this::buildComplaintResponseForCitizen);
        return PagedResponse.from(pageResult);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitizenTimelineEventDto> getCitizenTimeline(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);

        List<ComplaintStatusHistory> histories =
                complaintStatusHistoryRepository.findByComplaint_IdOrderByCreatedAtAsc(complaint.getId());
        List<ComplaintComment> publicComments =
                complaintCommentRepository.findByComplaint_IdAndVisibleToCitizenTrueOrderByCreatedAtAsc(complaint.getId());

        return complaintDomainMapper.toCitizenTimelineEvents(histories, publicComments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintCommentResponseDto> getCitizenComments(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);

        return complaintCommentRepository
                .findByComplaint_IdAndVisibleToCitizenTrueOrderByCreatedAtAsc(complaint.getId())
                .stream()
                .map(complaintSubResourceMapper::toCommentResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintCommentResponseDto addCitizenComment(String complaintId, CitizenCommentCreateRequest request) {
        if (request == null) {
            throw new BadRequestException("Comment request payload is required");
        }
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Follow-up comments cannot be added to closed complaints");
        }

        ComplaintComment comment = ComplaintComment.builder()
                .complaint(complaint)
                .author(currentUser)
                .message(request.getMessage().trim())
                .visibleToCitizen(true)
                .build();

        ComplaintComment saved = complaintCommentRepository.save(comment);

        Complaint finalComplaint = complaint;
        Long commentId = saved.getId();
        runAfterCommit(() -> rabbitEventPublisher.publishAuditEvent(
                AuditEvent.builder()
                        .actorId(currentUser.getId())
                        .actionType(ActionType.CREATE)
                        .entityName(EntityNameType.COMPLAINT)
                        .entityId(finalComplaint.getId())
                        .newValue(commentId)
                        .remarks("Citizen added follow-up comment")
                        .build()
        ));

        return complaintSubResourceMapper.toCommentResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintFileResponseDto> getCitizenAttachments(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);
        if (complaint.getComplaintFiles() == null) {
            return List.of();
        }
        return complaint.getComplaintFiles().stream()
                .map(complaintSubResourceMapper::toComplaintFileDto)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintFileResponseDto addCitizenAttachment(String complaintId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Evidence file is required");
        }
        if (file.getSize() > MAX_CITIZEN_ATTACHMENT_BYTES) {
            throw new BadRequestException("Evidence file exceeds maximum allowed size of 5 MB");
        }
        String contentType = file.getContentType() != null
                ? file.getContentType().trim().toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_EVIDENCE_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Unsupported file type; allowed types are PNG, JPEG, WEBP, or PDF");
        }

        User currentUser = userService.getCurrentUser();
        Complaint complaint = loadOwnedComplaintForCitizen(complaintId, currentUser);

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Additional evidence cannot be added to closed complaints");
        }

        if (complaint.getComplaintFiles() == null) {
            complaint.setComplaintFiles(new ArrayList<>());
        }
        if (complaint.getComplaintFiles().size() >= MAX_ATTACHMENTS_PER_COMPLAINT) {
            throw new IllegalStateException("Maximum number of attachments per complaint reached");
        }

        CloudUploadResult uploaded = cloudService.uploadFile(file);
        if (uploaded == null || uploaded.getUrl() == null || uploaded.getUrl().isBlank()) {
            throw new IllegalStateException("File storage returned an empty upload result");
        }
        complaintLifecycleService.registerRollbackCleanup(uploaded.getPublicId(), uploaded.getResourceType());

        ComplaintFile complaintFile = ComplaintFile.builder()
                .url(uploaded.getUrl())
                .publicId(uploaded.getPublicId())
                .resourceType(uploaded.getResourceType())
                .build();

        complaint.getComplaintFiles().add(complaintFile);
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);

        Complaint finalComplaint = complaint;
        String publicId = uploaded.getPublicId();
        runAfterCommit(() -> rabbitEventPublisher.publishAuditEvent(
                AuditEvent.builder()
                        .actorId(currentUser.getId())
                        .actionType(ActionType.UPLOAD)
                        .entityName(EntityNameType.COMPLAINT_FILE)
                        .entityId(finalComplaint.getId())
                        .newValue(publicId)
                        .remarks("Citizen uploaded additional complaint evidence")
                        .build()
        ));

        return complaintSubResourceMapper.toComplaintFileDto(complaintFile);
    }

    private Complaint loadOwnedComplaintForCitizen(String complaintId, User currentUser) {
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        if (complaint.getUser() == null || !complaint.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to access this complaint");
        }
        return complaint;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SuperAdminComplaintResponse> getComplaintsAssignedToSuperAdmin(
            String search,
            PriorityType priority,
            ComplaintStatusType complaintStatus,
            AssignmentStatusType assignmentStatus,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        User currentUser = userService.getCurrentUser();

        // Build specification (no deprecated API)
        Specification<ComplaintAssignment> spec = (root, query, cb) -> cb.conjunction();

        spec = spec.and(ComplaintAssignmentSpecification.assignedToOfficer(currentUser.getId()));
        spec = spec.and(ComplaintAssignmentSpecification.activeOnly());
        spec = spec.and(ComplaintAssignmentSpecification.search(search));
        spec = spec.and(ComplaintAssignmentSpecification.priority(priority));
        spec = spec.and(ComplaintAssignmentSpecification.complaintStatus(complaintStatus));
        spec = spec.and(ComplaintAssignmentSpecification.assignmentStatus(assignmentStatus));

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.ASSIGNMENT_SORT_FIELDS, "assignedAt"
        );

        Page<ComplaintAssignment> resultPage = complaintAssignmentRepository.findAll(spec, pageable);

        return resultPage.map(a -> buildComplaintResponseForSuperAdmin(a.getComplaint()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuperAdminComplaintResponse> getComplaintsByDepartment(Long departmentId) {
        User currentUser = userService.getCurrentUser();

        if (currentUser.getRole() == RoleType.CITIZEN) {
            throw new AccessDeniedException("Citizens cannot access department complaint lists");
        }

        return complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(departmentId)
                .stream()
                .map(this::buildComplaintResponseForSuperAdmin)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuperAdminComplaintResponse> getComplaintsByStatus(String status) {
        User currentUser = userService.getCurrentUser();

        if (currentUser.getRole() == RoleType.CITIZEN) {
            throw new AccessDeniedException("Citizens cannot access complaint status lists");
        }

        ComplaintStatusType parsedStatus;
        try {
            parsedStatus = ComplaintStatusType.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid complaint status: " + status);
        }

        return complaintRepository.findByStatusOrderByCreatedAtDesc(parsedStatus)
                .stream()
                .map(this::buildComplaintResponseForSuperAdmin)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintStatusHistoryResponse> getComplaintHistory(String complaintId) {
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User currentUser = userService.getCurrentUser();

        boolean isOwner = complaint.getUser() != null
                && complaint.getUser().getId().equals(currentUser.getId());

        boolean isSuperAdmin = currentUser.getRole() == RoleType.SUPER_ADMIN;

        boolean isSameDeptAdmin = currentUser.getRole() == RoleType.DEPARTMENT_ADMIN
                && currentUser.getDepartment() != null
                && complaint.getDepartment() != null
                && currentUser.getDepartment().getId().equals(complaint.getDepartment().getId());

        boolean isAssignedOfficer = currentUser.getRole() == RoleType.OFFICER
                && complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(complaint.getId())
                .map(a -> a.getOfficer() != null && a.getOfficer().getId().equals(currentUser.getId()))
                .orElse(false);

        if (!isOwner && !isSuperAdmin && !isSameDeptAdmin && !isAssignedOfficer) {
            throw new AccessDeniedException("You are not allowed to view this complaint history");
        }

        return complaintStatusHistoryRepository.findByComplaintIdOrderByCreatedAtDesc(complaint.getId())
                .stream()
                .map(this::mapToStatusHistoryResponse)
                .toList();
    }

    private String getPrimaryImageUrl(Complaint complaint) {

        if (complaint.getComplaintFiles() == null
                || complaint.getComplaintFiles().isEmpty()) {
            return null;
        }

        return complaint.getComplaintFiles().get(0).getUrl();
    }

    private List<String> getAllImageUrls(Complaint complaint) {

        if (complaint.getComplaintFiles() == null) {
            return List.of();
        }

        return complaint.getComplaintFiles()
                .stream()
                .map(ComplaintFile::getUrl)
                .toList();
    }

    public SuperAdminComplaintResponse buildComplaintResponseForSuperAdmin(Complaint complaint) {
        AIAnalysis analysis = aiAnalysisRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        ComplaintAssignment assignment = complaintAssignmentRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        return complaintDomainMapper.toSuperAdminResponse(complaint, assignment, analysis);
    }

    private CitizenComplaintResponse buildComplaintResponseForCitizen(Complaint complaint) {
        return complaintDomainMapper.toCitizenResponse(complaint);
    }

    private DepartmentAdminComplaintResponse buildComplaintResponseForDepartmentAdmin(Complaint complaint) {
        ComplaintAssignment assignment = complaintAssignmentRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        return buildComplaintResponseForDepartmentAdmin(complaint, assignment);
    }

    private DepartmentAdminComplaintResponse buildComplaintResponseForDepartmentAdmin(Complaint complaint,
                                                                                      ComplaintAssignment assignment) {
        AIAnalysis analysis = aiAnalysisRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        return complaintDomainMapper.toDepartmentAdminResponse(complaint, assignment, analysis);
    }

    private OfficerComplaintResponse buildComplaintResponseForOfficer(Complaint complaint,
                                                                      ComplaintAssignment assignment) {
        AIAnalysis analysis = aiAnalysisRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        return complaintDomainMapper.toOfficerResponse(complaint, assignment, analysis);
    }

    private ComplaintStatusHistoryResponse mapToStatusHistoryResponse(ComplaintStatusHistory history) {
        return complaintSubResourceMapper.toStatusHistoryResponse(history);
    }
}