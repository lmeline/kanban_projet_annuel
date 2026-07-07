package fr.esgi.fx.kanban.infrastructure.shared.adapters;

import fr.esgi.fx.kanban.application.shared.ports.EmailMessage;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;

public final class LoggingEmailSender implements EmailSender {

    @Override
    public void send(Email to, String subject, EmailMessage content) {
        System.out.println("📧 EMAIL → " + to.value());
        System.out.println("   Subject: " + subject);
        System.out.println("   Body:\n" + content.text().indent(4));
    }
}

