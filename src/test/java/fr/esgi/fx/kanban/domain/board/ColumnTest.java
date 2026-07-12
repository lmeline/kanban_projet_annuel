package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.valueobjects.ColumnId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Column Entity Unit Tests")
class ColumnTest {

    private final Label label = Label.fromString("To Do");
    private final Color color = Color.fromString("#FF0000");

    @Test
    @DisplayName("Should create Column with generated ColumnId")
    void shouldCreateColumn() {
        Column column = Column.create(label, color);

        assertNotNull(column.id());
        assertEquals(label, column.label());
        assertEquals(color, column.color());
    }

    @Test
    @DisplayName("Should restore Column with given ColumnId")
    void shouldRestoreColumn() {
        ColumnId id = ColumnId.generate();
        Column column = Column.restore(id, label, color);

        assertEquals(id, column.id());
        assertEquals(label, column.label());
        assertEquals(color, column.color());
    }

    @Test
    @DisplayName("Should rename Column")
    void shouldRenameColumn() {
        Column column = Column.create(label, color);
        Label newLabel = Label.fromString("Done");

        column.rename(newLabel);
        assertEquals(newLabel, column.label());
    }

    @Test
    @DisplayName("Should change Column color")
    void shouldChangeColor() {
        Column column = Column.create(label, color);
        Color newColor = Color.fromString("#00FF00");

        column.changeColor(newColor);
        assertEquals(newColor, column.color());
    }

    @Test
    @DisplayName("Should throw NPE when renaming to null or changing color to null")
    void shouldThrowNpeOnNullUpdates() {
        Column column = Column.create(label, color);

        assertThrows(NullPointerException.class, () -> column.rename(null));
        assertThrows(NullPointerException.class, () -> column.changeColor(null));
    }

    @Test
    @DisplayName("Should support equality by ColumnId")
    void shouldRespectEquality() {
        ColumnId id1 = ColumnId.generate();
        ColumnId id2 = ColumnId.generate();

        Column col1 = Column.restore(id1, label, color);
        Column col2 = Column.restore(id1, Label.fromString("In Progress"), Color.fromString("#0000FF"));
        Column col3 = Column.restore(id2, label, color);

        assertEquals(col1, col2);
        assertNotEquals(col1, col3);
        assertEquals(col1.hashCode(), col2.hashCode());
    }

    @Test
    @DisplayName("Should return false for equality if any ID is null")
    void shouldReturnFalseIfIdIsNull() {
        Column col1 = Column.restore(null, label, color);
        Column col2 = Column.restore(ColumnId.generate(), label, color);
        Column col3 = Column.restore(null, label, color);

        assertNotEquals(col1, col2);
        assertNotEquals(col1, col3); // transient columns only equal by reference
        assertEquals(col1, col1); // self equality
    }
}
