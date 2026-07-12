package fr.esgi.fx.kanban.infrastructure.shared.adapters;

import fr.esgi.fx.kanban.application.shared.ports.EmailTemplateRenderer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ThymeleafEmailTemplateRenderer Unit Tests")
class ThymeleafEmailTemplateRendererTest {

    @Test
    @DisplayName("Should process existing template successfully with model variables")
    void shouldRenderTemplate() {
        ThymeleafEmailTemplateRenderer renderer = new ThymeleafEmailTemplateRenderer();
        
        Map<String, Object> model = Map.of(
                "userName", "Alice",
                "taskTitle", "Design DB Schema"
        );

        String html = renderer.render("task-assigned", model);

        assertNotNull(html);
        assertTrue(html.contains("Bonjour"));
        assertTrue(html.contains("Alice"));
        assertTrue(html.contains("Design DB Schema"));
        assertTrue(html.contains("Nouvelle assignation"));
    }

    @Test
    @DisplayName("Should throw Failure when template does not exist")
    void shouldThrowFailureForMissingTemplate() {
        ThymeleafEmailTemplateRenderer renderer = new ThymeleafEmailTemplateRenderer();
        
        assertThrows(EmailTemplateRenderer.Failure.class, () -> 
                renderer.render("non-existent-template", Map.of())
        );
    }
}
