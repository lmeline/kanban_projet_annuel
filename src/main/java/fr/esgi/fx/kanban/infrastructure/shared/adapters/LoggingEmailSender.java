package fr.esgi.fx.kanban.infrastructure.shared.adapters;

import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;

public final class LoggingEmailSender implements EmailSender {

    @Override
    public void send(Email to, String subject, String body) {
        System.out.println("📧 EMAIL → " + to.value());
        System.out.println("   Subject: " + subject);
        System.out.println("   Body:\n" + body.indent(4));
    }
}

