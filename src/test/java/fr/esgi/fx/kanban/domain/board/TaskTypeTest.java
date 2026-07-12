package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TaskType Entity Unit Tests")
class TaskTypeTest {

    private final Label label = Label.fromString("Bug");
    private final Color color = Color.fromString("#FF0000");

    @Test
    @DisplayName("Should create TaskType with generated TaskTypeId")
    void shouldCreateTaskType() {
        TaskType taskType = TaskType.create(label, color);

        assertNotNull(taskType.id());
        assertEquals(label, taskType.label());
        assertEquals(color, taskType.color());
    }

    @Test
    @DisplayName("Should restore TaskType with given TaskTypeId")
    void shouldRestoreTaskType() {
        TaskTypeId id = TaskTypeId.generate();
        TaskType taskType = TaskType.restore(id, label, color);

        assertEquals(id, taskType.id());
        assertEquals(label, taskType.label());
        assertEquals(color, taskType.color());
    }

    @Test
    @DisplayName("Should rename TaskType")
    void shouldRenameTaskType() {
        TaskType taskType = TaskType.create(label, color);
        Label newLabel = Label.fromString("Feature");

        taskType.rename(newLabel);
        assertEquals(newLabel, taskType.label());
    }

    @Test
    @DisplayName("Should change TaskType color")
    void shouldChangeColor() {
        TaskType taskType = TaskType.create(label, color);
        Color newColor = Color.fromString("#00FF00");

        taskType.changeColor(newColor);
        assertEquals(newColor, taskType.color());
    }

    @Test
    @DisplayName("Should throw NPE when renaming to null or changing color to null")
    void shouldThrowNpeOnNullUpdates() {
        TaskType taskType = TaskType.create(label, color);

        assertThrows(NullPointerException.class, () -> taskType.rename(null));
        assertThrows(NullPointerException.class, () -> taskType.changeColor(null));
    }

    @Test
    @DisplayName("Should support equality by TaskTypeId")
    void shouldRespectEquality() {
        TaskTypeId id1 = TaskTypeId.generate();
        TaskTypeId id2 = TaskTypeId.generate();

        TaskType tt1 = TaskType.restore(id1, label, color);
        TaskType tt2 = TaskType.restore(id1, Label.fromString("Feature"), Color.fromString("#0000FF"));
        TaskType tt3 = TaskType.restore(id2, label, color);

        assertEquals(tt1, tt2);
        assertNotEquals(tt1, tt3);
        assertEquals(tt1.hashCode(), tt2.hashCode());
    }

    @Test
    @DisplayName("Should return false for equality if any ID is null")
    void shouldReturnFalseIfIdIsNull() {
        TaskType tt1 = TaskType.restore(null, label, color);
        TaskType tt2 = TaskType.restore(TaskTypeId.generate(), label, color);
        TaskType tt3 = TaskType.restore(null, label, color);

        assertNotEquals(tt1, tt2);
        assertNotEquals(tt1, tt3);
        assertEquals(tt1, tt1); // self equality
    }
}
