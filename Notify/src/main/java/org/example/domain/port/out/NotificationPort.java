package org.example.domain.port.out;

import org.example.domain.model.Usuario;

public class NotificationPort {
    public void notify(Usuario payee, String message) {
    }

    public interface NotificationSenderPort {

    void notify(Usuario payee, String message);
}
}
