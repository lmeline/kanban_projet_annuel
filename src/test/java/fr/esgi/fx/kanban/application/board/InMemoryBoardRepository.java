package fr.esgi.fx.kanban.application.board;

import fr.esgi.fx.kanban.domain.board.Board;
import fr.esgi.fx.kanban.domain.board.ports.BoardRepository;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryBoardRepository implements BoardRepository {
    private final Map<BoardId, Board> store = new HashMap<>();

    public void add(Board board) {
        store.put(board.id(), board);
    }

    @Override
    public Optional<Board> findById(BoardId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void create(Board board) {
        store.put(board.id(), board);
    }

    @Override
    public void save(Board board) {
        store.put(board.id(), board);
    }

    public void delete(BoardId id) {
        store.remove(id);
    }

    public void clear() {
        store.clear();
    }
}