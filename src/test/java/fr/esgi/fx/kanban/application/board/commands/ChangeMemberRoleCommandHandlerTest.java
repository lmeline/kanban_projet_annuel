package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.*;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Label;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ChangeMemberRoleCommandHandler Unit Tests")
class ChangeMemberRoleCommandHandlerTest {

    private BoardRepository boardRepository;
    private ChangeMemberRoleCommandHandler handler;
    private Board board;
    private UserId ownerId;
    private UserId memberId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
        memberId = UserId.generate();

        board = Board.restore(
                BoardId.generate(),
                BoardTitle.fromString("Test Board"),
                Color.fromString("#FFFFFF"),
                new ArrayList<>(List.of(
                        BoardMember.of(ownerId, BoardRole.OWNER),
                        BoardMember.of(memberId, BoardRole.MEMBER)
                )),
                new ArrayList<>(List.of(Column.create(Label.fromString("To Do"), Color.fromString("#FF0000")))),
                new ArrayList<>(List.of(TaskType.create(Label.fromString("Task"), Color.fromString("#00FF00"))))
        );

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.of(board); }
            @Override
            public void save(Board b) {}
        };

        handler = new ChangeMemberRoleCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should change member role when author is OWNER")
    void shouldChangeRole() {
        ChangeMemberRoleCommand command = new ChangeMemberRoleCommand(ownerId, board.id(), memberId, BoardRole.ADMIN);

        handler.handle(command);

        BoardRole newRole = board.members().stream()
                .filter(m -> m.id().equals(memberId))
                .map(BoardMember::role)
                .findFirst()
                .get();
        assertEquals(BoardRole.ADMIN, newRole);
    }

    @Test
    @DisplayName("Should throw NotFound when board doesn't exist")
    void shouldThrowBoardNotFound() {
        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) { return Optional.empty(); }
            @Override
            public void save(Board b) {}
        };
        handler = new ChangeMemberRoleCommandHandler(boardRepository);

        ChangeMemberRoleCommand command = new ChangeMemberRoleCommand(ownerId, BoardId.generate(), memberId, BoardRole.ADMIN);

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is not OWNER")
    void shouldThrowUnauthorizedForNonOwner() {
        UserId adminId = UserId.generate();
        board.addMember(adminId);
        board.changeMemberRole(adminId, BoardRole.ADMIN);

        ChangeMemberRoleCommand command = new ChangeMemberRoleCommand(adminId, board.id(), memberId, BoardRole.MEMBER);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw OwnerAssignmentForbidden when trying to change role to OWNER")
    void shouldThrowOwnerAssignmentForbidden() {
        ChangeMemberRoleCommand command = new ChangeMemberRoleCommand(ownerId, board.id(), memberId, BoardRole.OWNER);

        assertThrows(BoardException.OwnerAssignmentForbidden.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw MemberNotFound when member doesn't exist in board")
    void shouldThrowMemberNotFoundForNonExistentMember() {
        UserId unknownMemberId = UserId.generate();
        ChangeMemberRoleCommand command = new ChangeMemberRoleCommand(ownerId, board.id(), unknownMemberId, BoardRole.ADMIN);

        assertThrows(BoardException.MemberNotFound.class, () -> handler.handle(command));
    }
}