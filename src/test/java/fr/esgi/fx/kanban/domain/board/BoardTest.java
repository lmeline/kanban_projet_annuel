package fr.esgi.fx.kanban.domain.board;

import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Board Aggregate Unit Tests")
class BoardTest {

    // --- Helpers to create valid components ---

    private BoardId anyBoardId() { return BoardId.generate(); }
    private BoardTitle anyTitle() { return BoardTitle.fromString("Project Board"); }
    private Color anyColor() { return Color.fromString("#FFFFFF"); }
    private UserId anyUserId() { return UserId.generate(); }
    private Label anyLabel(String text) { return Label.fromString(text); }

    private List<BoardMember> withOwner() {
        return new ArrayList<>(List.of(BoardMember.of(anyUserId(), BoardRole.OWNER)));
    }

    private List<Column> withOneColumn() {
        return new ArrayList<>(List.of(Column.create(anyLabel("To Do"), Color.fromString("#FF0000"))));
    }

    private List<TaskType> withOneTaskType() {
        return new ArrayList<>(List.of(TaskType.create(anyLabel("Task"), Color.fromString("#00FF00"))));
    }

    // --- Test Groups ---

    @Nested
    @DisplayName("Invariants & Creation")
    class Invariants {

        @Test
        @DisplayName("Should fail if board has no columns")
        void shouldFailNoColumns() {
            assertThrows(BoardException.NoColumns.class, () ->
                Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), List.of(), withOneTaskType())
            );
        }

        @Test
        @DisplayName("Should fail if board has no task types")
        void shouldFailNoTaskTypes() {
            assertThrows(BoardException.NoTaskTypes.class, () ->
                Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), List.of())
            );
        }

        @Test
        @DisplayName("Should fail if board has no owner")
        void shouldFailNoOwner() {
            List<BoardMember> members = List.of(BoardMember.of(anyUserId(), BoardRole.MEMBER));
            assertThrows(BoardException.NoOwner.class, () ->
                Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType())
            );
        }

        @Test
        @DisplayName("Should correctly restore a board with valid state")
        void shouldRestoreBoard() {
            BoardId id = anyBoardId();
            BoardTitle title = anyTitle();
            Color color = anyColor();
            List<BoardMember> members = withOwner();
            List<Column> columns = withOneColumn();
            List<TaskType> taskTypes = withOneTaskType();

            Board board = Board.restore(id, title, color, members, columns, taskTypes);

            assertEquals(id, board.id());
            assertEquals(title, board.title());
            assertEquals(color, board.color());
            assertEquals(1, board.members().size());
            assertEquals(1, board.columns().size());
            assertEquals(1, board.taskTypes().size());
        }
    }

    @Nested
    @DisplayName("Member Management")
    class Members {

        @Test
        @DisplayName("Should add a new member with role MEMBER by default")
        void shouldAddMember() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            UserId newUserId = anyUserId();

            board.addMember(newUserId);

            assertEquals(2, board.members().size());
            assertTrue(board.members().stream().anyMatch(m -> m.id().equals(newUserId) && m.role() == BoardRole.MEMBER));
        }

        @Test
        @DisplayName("Should fail when adding a member already present")
        void shouldFailDuplicateMember() {
            UserId existingId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(BoardMember.of(existingId, BoardRole.OWNER)));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            assertThrows(BoardException.MemberAlreadyPresent.class, () -> board.addMember(existingId));
        }

        @Test
        @DisplayName("Should change member role")
        void shouldChangeRole() {
            UserId memberId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(
                    BoardMember.of(anyUserId(), BoardRole.OWNER),
                    BoardMember.of(memberId, BoardRole.MEMBER)
            ));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            board.changeMemberRole(memberId, BoardRole.ADMIN);

            assertEquals(BoardRole.ADMIN, board.members().stream()
                    .filter(m -> m.id().equals(memberId)).findFirst().get().role());
        }

        @Test
        @DisplayName("Should fail when changing role to OWNER (transfer is reserved)")
        void shouldFailChangeToOwner() {
            UserId memberId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(
                    BoardMember.of(anyUserId(), BoardRole.OWNER),
                    BoardMember.of(memberId, BoardRole.MEMBER)
            ));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            assertThrows(BoardException.OwnerAssignmentForbidden.class, () -> board.changeMemberRole(memberId, BoardRole.OWNER));
        }

        @Test
        @DisplayName("Should remove a member")
        void shouldRemoveMember() {
            UserId memberId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(
                    BoardMember.of(anyUserId(), BoardRole.OWNER),
                    BoardMember.of(memberId, BoardRole.MEMBER)
            ));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            board.removeMember(memberId);

            assertEquals(1, board.members().size());
        }

        @Test
        @DisplayName("Should fail when removing the OWNER")
        void shouldFailRemoveOwner() {
            UserId ownerId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(BoardMember.of(ownerId, BoardRole.OWNER)));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            assertThrows(BoardException.OwnerProtected.class, () -> board.removeMember(ownerId));
        }
    }

    @Nested
    @DisplayName("Column Management")
    class Columns {

        @Test
        @DisplayName("Should add a column")
        void shouldAddColumn() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Label label = anyLabel("In Progress");
            Color color = Color.fromString("#0000FF");

            ColumnId id = board.addColumn(label, color);

            assertNotNull(id);
            assertEquals(2, board.columns().size());
            assertEquals(label, board.columns().get(1).label());
        }

        @Test
        @DisplayName("Should fail when adding more than 5 columns")
        void shouldFailMaxColumns() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            for (int i = 0; i < 4; i++) {
                board.addColumn(anyLabel("Col " + i), Color.fromString("#00000" + i));
            }

            assertThrows(BoardException.MaxColumnReached.class, () -> board.addColumn(anyLabel("Too Many"), anyColor()));
        }

        @Test
        @DisplayName("Should fail on duplicate column label")
        void shouldFailDuplicateLabel() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Label existingLabel = board.columns().get(0).label();

            assertThrows(BoardException.ColumnLabelAlreadyTaken.class, () -> board.addColumn(existingLabel, Color.fromString("#ABCDEF")));
        }

        @Test
        @DisplayName("Should fail on duplicate column color")
        void shouldFailDuplicateColor() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Color existingColor = board.columns().get(0).color();

            assertThrows(BoardException.ColumnColorAlreadyTaken.class, () -> board.addColumn(anyLabel("New"), existingColor));
        }

        @Test
        @DisplayName("Should fail when updating column to an existing label")
        void shouldFailUpdateDuplicateLabel() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            board.addColumn(anyLabel("Col 2"), Color.fromString("#111111"));
            ColumnId col1 = board.columns().get(0).id();
            Label label2 = board.columns().get(1).label();

            assertThrows(BoardException.ColumnLabelAlreadyTaken.class, () -> board.updateColumnInfos(col1, label2, Color.fromString("#222222")));
        }

        @Test
        @DisplayName("Should fail when updating column to an existing color")
        void shouldFailUpdateDuplicateColor() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            board.addColumn(anyLabel("Col 2"), Color.fromString("#111111"));
            ColumnId col1 = board.columns().get(0).id();
            Color color2 = board.columns().get(1).color();

            assertThrows(BoardException.ColumnColorAlreadyTaken.class, () -> board.updateColumnInfos(col1, anyLabel("New"), color2));
        }

        @Test
        @DisplayName("Should rearrange columns")
        void shouldRearrange() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            ColumnId col1 = board.columns().get(0).id();
            ColumnId col2 = board.addColumn(anyLabel("Done"), Color.fromString("#222222"));

            board.rearrangeColumns(List.of(col2, col1));

            assertEquals(col2, board.columns().get(0).id());
            assertEquals(col1, board.columns().get(1).id());
        }

        @Test
        @DisplayName("Should fail when rearranging with missing or extra IDs")
        void shouldFailRearrangeMismatch() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            assertThrows(BoardException.ColumnReorderMismatch.class, () -> board.rearrangeColumns(List.of(ColumnId.generate())));
        }

        @Test
        @DisplayName("Should fail when removing the last column")
        void shouldFailRemoveLastColumn() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            ColumnId lastId = board.columns().get(0).id();

            assertThrows(BoardException.LastColumnProtected.class, () -> board.removeColumn(lastId));
        }
    }

    @Nested
    @DisplayName("Task Type Management")
    class TaskTypes {

        @Test
        @DisplayName("Should add a task type")
        void shouldAddTaskType() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Label label = anyLabel("Bug");
            Color color = Color.fromString("#999999");

            TaskTypeId id = board.addTaskType(label, color);

            assertNotNull(id);
            assertEquals(2, board.taskTypes().size());
        }

        @Test
        @DisplayName("Should update task type infos")
        void shouldUpdateTaskType() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            TaskTypeId id = board.taskTypes().get(0).id();
            Label newLabel = anyLabel("New Label");
            Color newColor = Color.fromString("#123456");

            board.updateTaskTypeInfos(id, newLabel, newColor);

            TaskType tt = board.findTaskTypeById(id);
            assertEquals(newLabel, tt.label());
            assertEquals(newColor, tt.color());
        }

        @Test
        @DisplayName("Should fail on duplicate task type label")
        void shouldFailDuplicateLabel() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Label existingLabel = board.taskTypes().get(0).label();

            assertThrows(BoardException.TaskTypeLabelAlreadyTaken.class, () -> board.addTaskType(existingLabel, Color.fromString("#998877")));
        }

        @Test
        @DisplayName("Should fail on duplicate task type color")
        void shouldFailDuplicateColor() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            Color existingColor = board.taskTypes().get(0).color();

            assertThrows(BoardException.TaskTypeColorAlreadyTaken.class, () -> board.addTaskType(anyLabel("New"), existingColor));
        }

        @Test
        @DisplayName("Should fail when updating task type to an existing label")
        void shouldFailUpdateDuplicateLabel() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            board.addTaskType(anyLabel("Type 2"), Color.fromString("#111111"));
            TaskTypeId id1 = board.taskTypes().get(0).id();
            Label label2 = board.taskTypes().get(1).label();

            assertThrows(BoardException.TaskTypeLabelAlreadyTaken.class, () -> board.updateTaskTypeInfos(id1, label2, Color.fromString("#222222")));
        }

        @Test
        @DisplayName("Should fail when updating task type to an existing color")
        void shouldFailUpdateDuplicateColor() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            board.addTaskType(anyLabel("Type 2"), Color.fromString("#111111"));
            TaskTypeId id1 = board.taskTypes().get(0).id();
            Color color2 = board.taskTypes().get(1).color();

            assertThrows(BoardException.TaskTypeColorAlreadyTaken.class, () -> board.updateTaskTypeInfos(id1, anyLabel("New"), color2));
        }


        @Test
        @DisplayName("Should fail when removing the last task type")
        void shouldFailRemoveLastTaskType() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            TaskTypeId id = board.taskTypes().get(0).id();

            assertThrows(BoardException.LastTaskTypeProtected.class, () -> board.removeTaskType(id));
        }
    }

    @Nested
    @DisplayName("Role Verification")
    class Roles {

        @Test
        @DisplayName("Should allow action when user has required role")
        void shouldAllowRole() {
            UserId ownerId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(BoardMember.of(ownerId, BoardRole.OWNER)));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            assertDoesNotThrow(() -> board.requireRole(ownerId, BoardRole.MEMBER));
            assertDoesNotThrow(() -> board.requireRole(ownerId, BoardRole.OWNER));
        }

        @Test
        @DisplayName("Should throw when user lacks required role")
        void shouldThrowWhenRoleTooLow() {
            UserId memberId = anyUserId();
            List<BoardMember> members = new ArrayList<>(List.of(
                    BoardMember.of(anyUserId(), BoardRole.OWNER),
                    BoardMember.of(memberId, BoardRole.MEMBER)
            ));
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), members, withOneColumn(), withOneTaskType());

            assertThrows(BoardException.Unauthorized.class, () -> board.requireRole(memberId, BoardRole.ADMIN));
        }

        @Test
        @DisplayName("Should throw when user is not a member")
        void shouldThrowWhenNotMember() {
            Board board = Board.restore(anyBoardId(), anyTitle(), anyColor(), withOwner(), withOneColumn(), withOneTaskType());
            assertThrows(BoardException.Unauthorized.class, () -> board.requireRole(anyUserId(), BoardRole.MEMBER));
        }
    }
}
