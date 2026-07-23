package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.ports.MemberAssignmentCleaner;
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

@DisplayName("RemoveMemberCommandHandler Unit Tests")
class RemoveMemberCommandHandlerTest {

    private BoardRepository boardRepository;
    private MemberAssignmentCleaner memberAssignmentCleaner;
    private RemoveMemberCommandHandler handler;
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

        memberAssignmentCleaner = (boardId, userId) -> {};

        handler = new RemoveMemberCommandHandler(boardRepository, memberAssignmentCleaner);
    }

    @Test
    @DisplayName("Should remove a member when author is OWNER")
    void shouldRemoveMember() {
        RemoveMemberCommand command = new RemoveMemberCommand(ownerId, board.id(), memberId);

        handler.handle(command);

        assertEquals(1, board.members().size());
        assertFalse(board.members().stream().anyMatch(m -> m.id().equals(memberId)));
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
        handler = new RemoveMemberCommandHandler(boardRepository, memberAssignmentCleaner);

        RemoveMemberCommand command = new RemoveMemberCommand(ownerId, BoardId.generate(), memberId);

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is not OWNER")
    void shouldThrowUnauthorizedForNonOwner() {
        UserId adminId = UserId.generate();
        board.addMember(adminId);
        board.changeMemberRole(adminId, BoardRole.ADMIN);

        RemoveMemberCommand command = new RemoveMemberCommand(adminId, board.id(), memberId);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw OwnerProtected when trying to remove the OWNER")
    void shouldThrowOwnerProtected() {
        RemoveMemberCommand command = new RemoveMemberCommand(ownerId, board.id(), ownerId);

        assertThrows(BoardException.OwnerProtected.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should fail if member doesn't exist in board")
    void shouldThrowMemberNotFoundForNonExistentMember() {
        UserId unknownMemberId = UserId.generate();
        RemoveMemberCommand command = new RemoveMemberCommand(ownerId, board.id(), unknownMemberId);

        assertThrows(BoardException.MemberNotFound.class, () -> handler.handle(command));
    }
}