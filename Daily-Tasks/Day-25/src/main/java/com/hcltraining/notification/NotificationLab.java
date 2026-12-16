package com.hcltraining.notification;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = NotificationService.class)
public class NotificationLab {
    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(NotificationLab.class)) {
            var service = context.getBean(NotificationService.class);
            System.out.println("Default | " + service.sendDefault("Your registration is confirmed."));
            System.out.println("Urgent | " + service.sendUrgent("Class starts in five minutes."));

            compare("Email singleton", context.getBean(EmailSender.class),
                    context.getBean(EmailSender.class));
            compare("SMS prototype", context.getBean(SmsSender.class),
                    context.getBean(SmsSender.class));
        }
    }

    private static void compare(String scope, NotificationSender first, NotificationSender second) {
        System.out.printf("%s | IDs %d and %d | same instance = %b%n", scope,
                System.identityHashCode(first), System.identityHashCode(second), first == second);
    }
}
