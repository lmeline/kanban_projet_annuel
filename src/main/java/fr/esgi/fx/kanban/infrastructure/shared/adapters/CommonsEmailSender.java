package fr.esgi.fx.kanban.infrastructure.shared.adapters;

import fr.esgi.fx.kanban.application.shared.ports.EmailMessage;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.domain.user.valueobjects.Email;
import fr.esgi.fx.kanban.infrastructure.shared.config.SmtpConfig;
import org.apache.commons.mail2.core.EmailException;
import org.apache.commons.mail2.jakarta.HtmlEmail;

import java.time.Duration;

public final class CommonsEmailSender implements EmailSender {

    private final SmtpConfig config;

    public CommonsEmailSender(SmtpConfig config) {
        this.config = config;
    }

    @Override
    public void send(Email to, String subject, EmailMessage content) {
        try {
            HtmlEmail email = new HtmlEmail();
            email.setCharset("UTF-8");
            email.setHostName(config.host());
            email.setSSLOnConnect(true);
            email.setSslSmtpPort(String.valueOf(config.port()));
            email.setSSLCheckServerIdentity(true);
            email.setSocketConnectionTimeout(Duration.ofSeconds(10));
            email.setSocketTimeout(Duration.ofSeconds(10));
            if (config.hasAuthentication()) {
                email.setAuthentication(config.username(), config.password());
            }
            email.setFrom(config.from());
            email.addTo(to.value());
            email.setSubject(subject);
            email.setHtmlMsg(content.html());
            email.setTextMsg(content.text());
            email.send();
        } catch (EmailException e) {
            throw new EmailSender.Failure(e);
        }
    }
}
