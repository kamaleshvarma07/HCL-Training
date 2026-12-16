package com.hcltraining.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationSender defaultSender;
    private final NotificationSender urgentSender;

    public NotificationService(NotificationSender defaultSender,
                               @Qualifier("sms") NotificationSender urgentSender) {
        this.defaultSender = defaultSender;
        this.urgentSender = urgentSender;
        System.out.println("Constructor | Both senders injected");
    }

    @PostConstruct
    void initialize() {
        System.out.println("@PostConstruct | Notification service ready");
    }

    public String sendDefault(String message) {
        return defaultSender.send(message);
    }

    public String sendUrgent(String message) {
        return urgentSender.send(message);
    }

    @PreDestroy
    void shutdown() {
        System.out.println("@PreDestroy | Notification service closing");
    }
}
