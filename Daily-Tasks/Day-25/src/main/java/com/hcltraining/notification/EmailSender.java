package com.hcltraining.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class EmailSender implements NotificationSender {
    @Override
    public String send(String message) {
        return "Email | " + message;
    }
}
