package com.projects.complaintManagementSystem.messaging;

import com.projects.complaintManagementSystem.config.RabbitMQConfig;
import com.projects.complaintManagementSystem.entity.AuditLog;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.repository.AuditLogRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditEventConsumer {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE)
    @Transactional
    public void consume(AuditEvent event) {
        if (event == null) {
            log.warn("Received null audit event");
            return;
        }

        User actor = null;
        if (event.getActorId() != null) {
            actor = userRepository.findById(event.getActorId())
                    .orElse(null);
        }

        AuditLog logEntry = AuditLog.builder()
                .actor(actor)
                .actionType(event.getActionType())
                .entityName(event.getEntityName())
                .entityId(event.getEntityId())
                .oldValue(event.getOldValue() != null ? String.valueOf(event.getOldValue()) : null)
                .newValue(event.getNewValue() != null ? String.valueOf(event.getNewValue()) : null)
                .remarks(event.getRemarks())
                .ipAddress(event.getIpAddress())
                .userAgent(event.getUserAgent())
                .build();

        auditLogRepository.save(logEntry);

        log.info("Audit log saved for entity={} id={} action={}",
                event.getEntityName(),
                event.getEntityId(),
                event.getActionType());
    }
}