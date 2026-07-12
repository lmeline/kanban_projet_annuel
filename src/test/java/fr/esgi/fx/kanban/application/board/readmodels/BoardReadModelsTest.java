package fr.esgi.fx.kanban.application.board.readmodels;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Board Read Models Unit Tests")
class BoardReadModelsTest {

    @Test
    @DisplayName("Should instantiate and access BoardMemberReadModel correctly")
    void testBoardMemberReadModel() {
        // Test primary constructor
        BoardMemberReadModel member1 = new BoardMemberReadModel("user-1", "Alice", "alice@example.com", "ADMIN", 4);
        assertEquals("user-1", member1.userId());
        assertEquals("Alice", member1.userName());
        assertEquals("alice@example.com", member1.email());
        assertEquals("ADMIN", member1.role());
        assertEquals(4, member1.colorBucket());

        // Test secondary constructor with non-null userId
        BoardMemberReadModel member2 = new BoardMemberReadModel("user-1", "Alice", "alice@example.com", "ADMIN");
        assertEquals("user-1", member2.userId());
        assertEquals("Alice", member2.userName());
        assertEquals("alice@example.com", member2.email());
        assertEquals("ADMIN", member2.role());
        int expectedBucket = Math.floorMod("user-1".hashCode(), 8);
        assertEquals(expectedBucket, member2.colorBucket());

        // Test secondary constructor with null userId
        BoardMemberReadModel memberNullId = new BoardMemberReadModel(null, "Bob", "bob@example.com", "MEMBER");
        assertNull(memberNullId.userId());
        assertEquals(0, memberNullId.colorBucket());

        // Test equals, hashCode, toString
        BoardMemberReadModel member3 = new BoardMemberReadModel("user-1", "Alice", "alice@example.com", "ADMIN", 4);
        assertEquals(member1, member3);
        assertEquals(member1.hashCode(), member3.hashCode());
        assertNotNull(member1.toString());
        assertNotEquals(member1, member2); // different colorBucket
    }

    @Test
    @DisplayName("Should instantiate and access ColumnReadModel correctly")
    void testColumnReadModel() {
        ColumnReadModel column = new ColumnReadModel("col-1", "To Do", "#FF5733", 1);
        assertEquals("col-1", column.id());
        assertEquals("To Do", column.label());
        assertEquals("#FF5733", column.color());
        assertEquals(1, column.position());

        ColumnReadModel columnCopy = new ColumnReadModel("col-1", "To Do", "#FF5733", 1);
        assertEquals(column, columnCopy);
        assertEquals(column.hashCode(), columnCopy.hashCode());
        assertNotNull(column.toString());
    }

    @Test
    @DisplayName("Should instantiate and access TaskTypeReadModel correctly")
    void testTaskTypeReadModel() {
        TaskTypeReadModel taskType = new TaskTypeReadModel("type-1", "Bug", "#FF0000");
        assertEquals("type-1", taskType.id());
        assertEquals("Bug", taskType.label());
        assertEquals("#FF0000", taskType.color());

        TaskTypeReadModel taskTypeCopy = new TaskTypeReadModel("type-1", "Bug", "#FF0000");
        assertEquals(taskType, taskTypeCopy);
        assertEquals(taskType.hashCode(), taskTypeCopy.hashCode());
        assertNotNull(taskType.toString());
    }

    @Test
    @DisplayName("Should instantiate and access BoardReadModel correctly")
    void testBoardReadModel() {
        ColumnReadModel column = new ColumnReadModel("col-1", "To Do", "#FF5733", 1);
        TaskTypeReadModel taskType = new TaskTypeReadModel("type-1", "Bug", "#FF0000");
        BoardMemberReadModel member = new BoardMemberReadModel("user-1", "Alice", "alice@example.com", "ADMIN", 4);

        BoardReadModel board = new BoardReadModel(
                "board-1",
                "Project Alpha",
                "#4A90E2",
                List.of(column),
                List.of(taskType),
                List.of(member)
        );

        assertEquals("board-1", board.id());
        assertEquals("Project Alpha", board.title());
        assertEquals("#4A90E2", board.color());
        assertEquals(List.of(column), board.columns());
        assertEquals(List.of(taskType), board.taskTypes());
        assertEquals(List.of(member), board.members());

        BoardReadModel boardCopy = new BoardReadModel(
                "board-1",
                "Project Alpha",
                "#4A90E2",
                List.of(column),
                List.of(taskType),
                List.of(member)
        );
        assertEquals(board, boardCopy);
        assertEquals(board.hashCode(), boardCopy.hashCode());
        assertNotNull(board.toString());
    }

    @Test
    @DisplayName("Should instantiate and access BoardSummary correctly")
    void testBoardSummary() {
        BoardMemberReadModel member = new BoardMemberReadModel("user-1", "Alice", "alice@example.com", "ADMIN", 4);
        BoardSummary summary = new BoardSummary(
                "board-1",
                "Project Alpha",
                "#4A90E2",
                "2026-07-12T18:30:00Z",
                5,
                List.of(member)
        );

        assertEquals("board-1", summary.id());
        assertEquals("Project Alpha", summary.title());
        assertEquals("#4A90E2", summary.color());
        assertEquals("2026-07-12T18:30:00Z", summary.lastActivityAt());
        assertEquals(5, summary.tasksCount());
        assertEquals(List.of(member), summary.members());

        BoardSummary summaryCopy = new BoardSummary(
                "board-1",
                "Project Alpha",
                "#4A90E2",
                "2026-07-12T18:30:00Z",
                5,
                List.of(member)
        );
        assertEquals(summary, summaryCopy);
        assertEquals(summary.hashCode(), summaryCopy.hashCode());
        assertNotNull(summary.toString());
    }
}
