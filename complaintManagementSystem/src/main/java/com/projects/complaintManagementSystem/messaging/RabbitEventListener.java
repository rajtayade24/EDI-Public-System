package com.projects.complaintManagementSystem.messaging;

import com.projects.complaintManagementSystem.config.RabbitMQConfig;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.NotificationType;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitEventListener {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @RabbitListener(queues = RabbitMQConfig.COMPLAINT_QUEUE)
    @Transactional
    public void handleComplaintEvent(ComplaintEvent event) {
        log.info("Received RabbitMQ complaint event: {}", event);

        if (event == null || event.getEventType() == null) {
            log.warn("Skipping null complaint event");
            return;
        }

        ComplaintEventType eventType = event.getEventType();

        switch (eventType) {
            case COMPLAINT_CREATED -> handleComplaintCreated(event);
            case COMPLAINT_ASSIGNED-> handleComplaintAssigned(event);
            case COMPLAINT_STATUS_UPDATED -> handleComplaintStatusUpdated(event);
            case COMPLAINT_RESOLVED-> handleComplaintResolved(event);
            case COMPLAINT_DELETED -> handleComplaintDeleted(event);
            case COMPLAINT_ANALYZE -> handleComplaintAnalyzed(event);
            default -> log.warn("Unknown complaint event type received: {}", eventType);
        }
    }

    private void handleComplaintCreated(ComplaintEvent event) {
        if (event.getUserId() == null) {
            log.warn("COMPLAINT_CREATED event missing userId: {}", event);
            return;
        }

        User citizen = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new RuntimeException("Citizen not found: " + event.getUserId()));

        notificationService.createAndSendToUser(
                citizen,
                NotificationType.SYSTEM,
                "Complaint Submitted",
                "Your complaint " + event.getComplaintId() + " has been submitted successfully.",
                event.getComplaintId(),
                null,
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_CREATED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", event.getStatus() != null ? event.getStatus().name() : null
                ))
        );

        log.info("Citizen notification sent for complaint created: {}", event.getComplaintId());
    }

    private void handleComplaintAssigned(ComplaintEvent event) {
        if (event.getUserId() == null || event.getOfficerId() == null) {
            log.warn("COMPLAINT_ASSIGNED event missing userId or officerId: {}", event);
            return;
        }

        User citizen = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new RuntimeException("Citizen not found: " + event.getUserId()));

        User officer = userRepository.findById(event.getOfficerId())
                .orElseThrow(() -> new RuntimeException("Officer not found: " + event.getOfficerId()));

        notificationService.createAndSendToUser(
                citizen,
                NotificationType.COMPLAINT_ASSIGNED,
                "Complaint Assigned",
                "Your complaint " + event.getComplaintId() + " has been assigned to an officer.",
                event.getComplaintId(),
                event.getOfficerId(),
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_ASSIGNED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", event.getStatus() != null ? event.getStatus().name() : null,
                        "officerId", event.getOfficerId()
                ))
        );

        notificationService.createAndSendToUser(
                officer,
                NotificationType.COMPLAINT_ASSIGNED,
                "New Complaint Assigned",
                "A new complaint " + event.getComplaintId() + " has been assigned to you.",
                event.getComplaintId(),
                event.getOfficerId(),
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_ASSIGNED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", event.getStatus() != null ? event.getStatus().name() : null,
                        "officerId", event.getOfficerId()
                ))
        );

        log.info("Citizen + officer notifications sent for complaint assigned: {}", event.getComplaintId());
    }

    private void handleComplaintStatusUpdated(ComplaintEvent event) {
        if (event.getUserId() == null) {
            log.warn("COMPLAINT_STATUS_UPDATED event missing userId: {}", event);
            return;
        }

        User citizen = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new RuntimeException("Citizen not found: " + event.getUserId()));

        String statusText = event.getStatus() != null ? event.getStatus().name() : "UPDATED";

        notificationService.createAndSendToUser(
                citizen,
                NotificationType.COMPLAINT_STATUS_UPDATED,
                "Complaint Status Updated",
                "Your complaint " + event.getComplaintId() + " is now " + statusText,
                event.getComplaintId(),
                event.getOfficerId(),
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_STATUS_UPDATED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", statusText,
                        "remarks", safeFromMetadata(event, "remarks")
                ))
        );

        if (event.getOfficerId() != null) {
            User officer = userRepository.findById(event.getOfficerId()).orElse(null);
            if (officer != null) {
                notificationService.createAndSendToUser(
                        officer,
                        NotificationType.COMPLAINT_STATUS_UPDATED,
                        "Complaint Status Changed",
                        "Complaint " + event.getComplaintId() + " is now " + statusText,
                        event.getComplaintId(),
                        event.getOfficerId(),
                        enrichMetadata(event, Map.of(
                                "eventType", "COMPLAINT_STATUS_UPDATED",
                                "complaintId", event.getComplaintId(),
                                "title", safe(event.getTitle()),
                                "department", safe(event.getDepartment()),
                                "category", safe(event.getCategory()),
                                "priority", event.getPriority() != null ? event.getPriority().name() : null,
                                "status", statusText,
                                "remarks", safeFromMetadata(event, "remarks")
                        ))
                );
            }
        }
    }

    private void handleComplaintResolved(ComplaintEvent event) {
        if (event.getUserId() == null) {
            log.warn("COMPLAINT_RESOLVED event missing userId: {}", event);
            return;
        }

        User citizen = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new RuntimeException("Citizen not found: " + event.getUserId()));

        notificationService.createAndSendToUser(
                citizen,
                NotificationType.COMPLAINT_RESOLVED,
                "Complaint Resolved",
                "Your complaint " + event.getComplaintId() + " has been resolved successfully.",
                event.getComplaintId(),
                event.getOfficerId(),
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_RESOLVED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", "RESOLVED"
                ))
        );

        if (event.getOfficerId() != null) {
            User officer = userRepository.findById(event.getOfficerId()).orElse(null);
            if (officer != null) {
                notificationService.createAndSendToUser(
                        officer,
                        NotificationType.COMPLAINT_RESOLVED,
                        "Complaint Resolved",
                        "Complaint " + event.getComplaintId() + " has been resolved.",
                        event.getComplaintId(),
                        event.getOfficerId(),
                        enrichMetadata(event, Map.of(
                                "eventType", "COMPLAINT_RESOLVED",
                                "complaintId", event.getComplaintId(),
                                "title", safe(event.getTitle()),
                                "department", safe(event.getDepartment()),
                                "category", safe(event.getCategory()),
                                "priority", event.getPriority() != null ? event.getPriority().name() : null,
                                "status", "RESOLVED"
                        ))
                );
            }
        }

        log.info("Notifications sent for complaint resolved: {}", event.getComplaintId());
    }

    private void handleComplaintDeleted(ComplaintEvent event) {
        if (event.getUserId() == null) {
            log.warn("COMPLAINT_DELETED event missing userId: {}", event);
            return;
        }

        User citizen = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new RuntimeException("Citizen not found: " + event.getUserId()));

        notificationService.createAndSendToUser(
                citizen,
                NotificationType.COMPLAINT_DELETED,
                "Complaint Deleted",
                "Your complaint " + event.getComplaintId() + " has been deleted.",
                event.getComplaintId(),
                event.getOfficerId(),
                enrichMetadata(event, Map.of(
                        "eventType", "COMPLAINT_DELETED",
                        "complaintId", event.getComplaintId(),
                        "title", safe(event.getTitle()),
                        "department", safe(event.getDepartment()),
                        "category", safe(event.getCategory()),
                        "priority", event.getPriority() != null ? event.getPriority().name() : null,
                        "status", "DELETED",
                        "deletedAt", safeFromMetadata(event, "deletedAt")
                ))
        );

        if (event.getOfficerId() != null) {
            User officer = userRepository.findById(event.getOfficerId()).orElse(null);
            if (officer != null) {
                notificationService.createAndSendToUser(
                        officer,
                        NotificationType.COMPLAINT_DELETED,
                        "Complaint Removed",
                        "Complaint " + event.getComplaintId() + " was removed from the system.",
                        event.getComplaintId(),
                        event.getOfficerId(),
                        enrichMetadata(event, Map.of(
                                "eventType", "COMPLAINT_DELETED",
                                "complaintId", event.getComplaintId(),
                                "title", safe(event.getTitle()),
                                "department", safe(event.getDepartment()),
                                "category", safe(event.getCategory()),
                                "priority", event.getPriority() != null ? event.getPriority().name() : null,
                                "status", "DELETED",
                                "deletedAt", safeFromMetadata(event, "deletedAt")
                        ))
                );
            }
        }

        log.info("Notifications sent for complaint deleted: {}", event.getComplaintId());
    }

    private void handleComplaintAnalyzed(ComplaintEvent event) {
        log.info("Complaint analyzed event received for complaintId={}", event.getComplaintId());
        // optional: indexing, audit, metrics, etc.
    }

    private Map<String, Object> enrichMetadata(ComplaintEvent event, Map<String, Object> base) {
        return base;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String safeFromMetadata(ComplaintEvent event, String key) {
        if (event.getMetadata() == null) {
            return "";
        }
        Object value = event.getMetadata().get(key);
        return value != null ? value.toString() : "";
    }
}