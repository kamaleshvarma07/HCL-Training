package com.hcltraining.notification;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class NotificationLabTest {
    @Test
    void constructorUsesPrimaryAndQualifiedSenders() {
        try (var context = new AnnotationConfigApplicationContext(NotificationLab.class)) {
            var service = context.getBean(NotificationService.class);
            assertEquals("Email | Welcome", service.sendDefault("Welcome"));
            assertEquals("SMS | Reminder", service.sendUrgent("Reminder"));
        }
    }

    @Test
    void lookupsRespectBeanScopes() {
        try (var context = new AnnotationConfigApplicationContext(NotificationLab.class)) {
            assertSame(context.getBean(EmailSender.class), context.getBean(EmailSender.class));
            assertNotSame(context.getBean(SmsSender.class), context.getBean(SmsSender.class));
        }
    }
}
