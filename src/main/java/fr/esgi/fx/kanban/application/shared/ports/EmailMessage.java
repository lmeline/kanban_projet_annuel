package fr.esgi.fx.kanban.application.shared.ports;

/**
 * Renderable body of an outgoing email, carried as a {@code multipart/alternative}
 * pair: a styled {@code html} part and a plain {@code text} fallback used by clients
 * that do not render HTML. Both parts convey the same information.
 *
 * @param html styled HTML body.
 * @param text plain-text equivalent, shown when HTML is unavailable.
 */
public record EmailMessage(String html, String text) {
}
