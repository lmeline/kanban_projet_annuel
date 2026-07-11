package fr.esgi.fx.kanban.application.board.commands;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.BoardMember;
import fr.esgi.fx.kanban.domain.board.Column;
import fr.esgi.fx.kanban.domain.board.TaskType;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardException;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;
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

@DisplayName("UpdateBoardInfosCommandHandler Unit Tests")
class UpdateBoardInfosCommandHandlerTest {

    private BoardRepository boardRepository;
    private UpdateBoardInfosCommandHandler handler;
    private Board board;
    private UserId adminId;

    @BeforeEach
    void setUp() {
        UserId ownerId = UserId.generate();
        adminId = UserId.generate();

        board = Board.restore(
                BoardId.generate(),
                BoardTitle.fromString("Test Board"),
                Color.fromString("#FFFFFF"),
                new ArrayList<>(List.of(
                        BoardMember.of(ownerId, BoardRole.OWNER),
                        BoardMember.of(adminId, BoardRole.ADMIN)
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

        handler = new UpdateBoardInfosCommandHandler(boardRepository);
    }

    @Test
    @DisplayName("Should update board title and color when author is ADMIN")
    void shouldUpdateBoardInfos() {
        BoardTitle newTitle = BoardTitle.fromString("Updated Board");
        Color newColor = Color.fromString("#0000FF");
        UpdateBoardInfosCommand command = new UpdateBoardInfosCommand(adminId, board.id(), newTitle, newColor);

        handler.handle(command);

        assertEquals(newTitle, board.title());
        assertEquals(newColor, board.color());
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
        handler = new UpdateBoardInfosCommandHandler(boardRepository);

        UpdateBoardInfosCommand command = new UpdateBoardInfosCommand(adminId, BoardId.generate(), BoardTitle.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.NotFound.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw Unauthorized when author is MEMBER")
    void shouldThrowUnauthorizedForMember() {
        UserId memberId = UserId.generate();
        board.addMember(memberId);

        UpdateBoardInfosCommand command = new UpdateBoardInfosCommand(memberId, board.id(), BoardTitle.fromString("New"), Color.fromString("#123456"));

        assertThrows(BoardException.Unauthorized.class, () -> handler.handle(command));
    }

    @Test
    @DisplayName("Should throw BoardTitleException.Empty for invalid title")
    void shouldThrowEmptyTitle() {
        assertThrows(BoardTitleException.Empty.class, () -> {
            UpdateBoardInfosCommand command = new UpdateBoardInfosCommand(adminId, board.id(), BoardTitle.fromString(""), Color.fromString("#123456"));
        });
    }
}