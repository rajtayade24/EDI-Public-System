    package com.projects.complaintManagementSystem.config;

    import org.springframework.amqp.core.*;
    import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
    import org.springframework.amqp.support.converter.MessageConverter;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;

    @Configuration
    public class RabbitMQConfig {

        public static final String EXCHANGE_NAME = "complaint.exchange";

        public static final String COMPLAINT_QUEUE = "complaint.events.queue";
        public static final String COMPLAINT_ROUTING_KEY = "complaint.*";

        public static final String NOTIFICATION_QUEUE = "notification.jobs.queue";
        public static final String NOTIFICATION_ROUTING_KEY = "notification.*";

        public static final String AUDIT_QUEUE = "audit.events.queue";
        public static final String AUDIT_ROUTING_KEY = "audit.*";

        @Bean
        public TopicExchange complaintExchange() {
            return new TopicExchange(EXCHANGE_NAME);
        }

        @Bean
        public Queue complaintQueue() {
            return QueueBuilder.durable(COMPLAINT_QUEUE).build();
        }

        @Bean
        public Queue notificationQueue() {
            return QueueBuilder.durable(NOTIFICATION_QUEUE).build();
        }

        @Bean
        public Queue auditQueue() {
            return QueueBuilder.durable(AUDIT_QUEUE).build();
        }

        @Bean
        public Binding complaintBinding(Queue complaintQueue, TopicExchange complaintExchange) {
            return BindingBuilder.bind(complaintQueue).to(complaintExchange).with(COMPLAINT_ROUTING_KEY);
        }

        @Bean
        public Binding notificationBinding(Queue notificationQueue, TopicExchange complaintExchange) {
            return BindingBuilder.bind(notificationQueue).to(complaintExchange).with(NOTIFICATION_ROUTING_KEY);
        }

        @Bean
        public Binding auditBinding(Queue auditQueue, TopicExchange complaintExchange) {
            return BindingBuilder.bind(auditQueue).to(complaintExchange).with(AUDIT_ROUTING_KEY);
        }

        @Bean
        public MessageConverter messageConverter() {
            return new Jackson2JsonMessageConverter();
        }
    }