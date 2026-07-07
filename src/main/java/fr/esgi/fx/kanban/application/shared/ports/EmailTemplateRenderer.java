package fr.esgi.fx.kanban.application.shared.ports;

import java.util.Map;

/**
 * Outgoing port for rendering an HTML email body from a named template and a model.
 * Adapters live in the infrastructure layer (template engines, string builders).
 */
public interface EmailTemplateRenderer {

    /**
     * Renders the template identified by {@code templateName}, binding the entries
     * of {@code model} as template variables, and returns the produced HTML.
     *
     * @param templateName logical name of the template, resolver-relative.
     * @param model        variables made available to the template.
     * @return the rendered HTML body.
     */
    String render(String templateName, Map<String, Object> model);

    /** Thrown when the template cannot be resolved or rendered. */
    final class Failure extends RuntimeException {
        public Failure(Throwable cause) { super(cause); }
    }
}
