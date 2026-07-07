package fr.esgi.fx.kanban.application.shared.ports;

/**
 * Content of an outgoing email: its subject and HTML body.
 *
 * @param subject email subject; must not be blank.
 * @param html    HTML body; must not be blank.
 */
public record EmailContent(String subject, String html) {

    public EmailContent {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Email subject must not be blank");
        }
        if (html == null || html.isBlank()) {
            throw new IllegalArgumentException("Email html body must not be blank");
        }
    }
}
