package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.application.board.ports.UserExistenceChecker;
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

@DisplayName("AddMemberCommandHandler Unit Tests")
class AddMemberCommandHandlerTest {

    private BoardRepository boardRepository;
    private UserExistenceChecker userExistenceChecker;
    private AddMemberCommandHandler handler;
    private Board board;
    private UserId ownerId;

    @BeforeEach
    void setUp() {
        ownerId = UserId.generate();
        board = Board.restore(
                BoardId.generate(),
                BoardTitle.fromString("Test Board"),
                Color.fromString("#FFFFFF"),
                new ArrayList<>(List.of(BoardMember.of(ownerId, BoardRole.OWNER))),
                new ArrayList<>(List.of(Column.create(Label.fromString("To Do"), Color.fromString("#FF0000")))),
                new ArrayList<>(List.of(TaskType.create(Label.fromString("Task"), Color.fromString("#00FF00"))))
        );

        boardRepository = new BoardRepository() {
            public void create(Board board) {}
            @Override
            public Optional<Board> findById(BoardId id) {
                return Optional.of(board);
            }
            @Override
            public void save(Board b) {}
        };

        userExistenceChecker = new UserExistenceChecker() {
            @Override
            public boolean exists(UserId id) { return true; }
        };

        handler = new AddMemberCommandHandler(boardRepository, userExistenceChecker);
    }

    @Test
    @DisplayName("Should add a member when user exists and author is OWNER")
    void shouldAddMember() {
        UserId newMemberId = UserId.generate();
        AddMemberCommand command = new AddMemberCommand(ownerId, board.id(), newMemberId);

        UserId result = handler.handle(command);

        assertEquals(newMemberId, result);
        assertEquals(2, board.members().size());
        assertTrue(board.members().stream().anyMatch(m -> m.id().equals(newMemberId)));
    }

    @Test
    @DisplayName("Should throw UnknownUser when user to add doesn't exist")
    void shouldThrowUnknownUser() {
        userExistenceChecker = new UserExistenceChecker() {
            @Override
            public boolean exists(UserId id) { return false; }
        };
        handler = new AddMemberCommandHandler(boardRepository, userExistenceChecker);

        UserId newMemberId = UserId.generate();
        AddMemberCommand command = new AddMemberCommand(ownerId, board.id(), newMemberId);

        assertThrows(BoardException.UnknownUser.class, () -> handler.handle(command));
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
        handler = new AddMemberCommandHandler(boardRepository, userExistenceChecker);

        UserId newMemberId = UserId.generate();
        AddMemberCommand command = new AddMemberCommand(ownerId, BoardId.generate(), newMemberId);

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is not OWNER")
    void shouldThrowUnauthorizedForNonOwner() {
        UserId adminId = UserId.generate();
        board.addMember(adminId);
        board.changeMemberRole(adminId, BoardRole.ADMIN);

        UserId newMemberId = UserId.generate();
        AddMemberCommand command = new AddMemberCommand(adminId, board.id(), newMemberId);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        UserId newMemberId = UserId.generate();
        AddMemberCommand command = new AddMemberCommand(memberId, board.id(), newMemberId);

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw MemberAlreadyPresent when user is already a member")
    void shouldThrowMemberAlreadyPresent() {
        UserId existingMemberId = UserId.generate();
        board.addMember(existingMemberId);

        AddMemberCommand command = new AddMemberCommand(ownerId, board.id(), existingMemberId);

        assertThrows(BoardException.MemberAlreadyPresent.class, () -> handler.handle(command));
    }
}