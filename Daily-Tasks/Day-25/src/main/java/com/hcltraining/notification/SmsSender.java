package com.hcltraining.notification;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component("sms")
@Scope("prototype")
public class SmsSender implements NotificationSender {
    @Override
    public String send(String message) {
        return "SMS | " + message;
    }
}
