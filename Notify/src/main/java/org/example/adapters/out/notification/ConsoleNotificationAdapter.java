package org.example.adapters.out.notification;

import org.example.application.port.out.NotificationPort;
import org.springframework.stereotype.Component;

@Component
public class ConsoleNotificationAdapter implements NotificationPort {

    @Override
    public void notify(String email, String message) {
        System.out.printf("[%s] %s%n", email, message);
    }
}
