package com.projects.complaintManagementSystem.messaging;

import com.projects.complaintManagementSystem.config.RabbitMQConfig;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishComplaintEvent(ComplaintEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "complaint." + event.getEventType().toString().toLowerCase(),
                event
        );
    }

    public void publishNotificationJob(PushNotificationEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "notification." + event.getEventType().toLowerCase(),
                event
        );
    }

    public void publishAuditEvent(AuditEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "audit.created",
                event
        );
    }

    
}