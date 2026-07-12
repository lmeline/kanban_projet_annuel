package fr.esgi.fx.kanban.application.shared.readmodels;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Paginator Unit Tests")
class PaginatorTest {

    @Test
    @DisplayName("Should instantiate and access Paginator correctly")
    void testPaginator() {
        List<String> items = List.of("item1", "item2");
        Paginator<String> paginator = new Paginator<>(items, true);

        assertEquals(items, paginator.items());
        assertTrue(paginator.hasNext());

        Paginator<String> copy = new Paginator<>(items, true);
        assertEquals(paginator, copy);
        assertEquals(paginator.hashCode(), copy.hashCode());
        assertNotNull(paginator.toString());
    }
}
