package fr.esgi.fx.kanban.application.shared.queries.parameters;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pagination Parameter Unit Tests")
class PaginationTest {

    @Test
    @DisplayName("Should create Pagination with custom valid values")
    void shouldCreateWithCustomValues() {
        Pagination pagination = Pagination.create(2, 20);
        assertEquals(2, pagination.page());
        assertEquals(20, pagination.size());
    }

    @Test
    @DisplayName("Should load defaults when page or size is null")
    void shouldLoadDefaultsForNulls() {
        Pagination p1 = new Pagination(null, 15);
        assertEquals(1, p1.page());
        assertEquals(15, p1.size());

        Pagination p2 = new Pagination(3, null);
        assertEquals(3, p2.page());
        assertEquals(4, p2.size());

        Pagination p3 = new Pagination(null, null);
        assertEquals(1, p3.page());
        assertEquals(4, p3.size());
    }

    @Test
    @DisplayName("Should create default pagination")
    void shouldReturnDefaultPagination() {
        Pagination defaultPag = Pagination.defaultPagination();
        assertEquals(1, defaultPag.page());
        assertEquals(4, defaultPag.size());
    }

    @Test
    @DisplayName("Should throw QueryParameterException when page < 1")
    void shouldThrowWhenPageLessThanOne() {
        assertThrows(QueryParameterException.class, () -> Pagination.create(0, 10));
        assertThrows(QueryParameterException.class, () -> Pagination.create(-5, 10));
    }

    @Test
    @DisplayName("Should throw QueryParameterException when size < 1")
    void shouldThrowWhenSizeLessThanOne() {
        assertThrows(QueryParameterException.class, () -> Pagination.create(1, 0));
        assertThrows(QueryParameterException.class, () -> Pagination.create(1, -10));
    }

    @Test
    @DisplayName("Should throw QueryParameterException when size > 100")
    void shouldThrowWhenSizeExceedsMax() {
        assertThrows(QueryParameterException.class, () -> Pagination.create(1, 101));
    }
}
