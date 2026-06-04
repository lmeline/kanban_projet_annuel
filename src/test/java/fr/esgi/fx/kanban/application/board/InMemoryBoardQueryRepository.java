package fr.esgi.fx.kanban.application.board;

import fr.esgi.fx.kanban.application.board.ports.BoardQueryRepository;
import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQuery;
import fr.esgi.fx.kanban.application.board.readmodels.BoardReadModel;
import fr.esgi.fx.kanban.application.board.readmodels.BoardSummary;
import fr.esgi.fx.kanban.application.shared.readmodels.Paginator;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryBoardQueryRepository implements BoardQueryRepository {
    private final Map<BoardId, BoardReadModel> boardStore = new HashMap<>();
    private final Map<UserId, Set<BoardId>> userBoardsIndex = new HashMap<>();

    public void addBoard(BoardId boardId, BoardReadModel boardReadModel, UserId... memberIds) {
        boardStore.put(boardId, boardReadModel);
        for (UserId memberId : memberIds) {
            userBoardsIndex.computeIfAbsent(memberId, k -> new HashSet<>()).add(boardId);
        }
    }

    @Override
    public Optional<BoardReadModel> retrieveBoardById(BoardId id) {
        return Optional.ofNullable(boardStore.get(id));
    }

    @Override
    public Paginator<BoardSummary> retrieveUserBoards(RetrieveUserBoardsQuery query) {
        Set<BoardId> boardIds = userBoardsIndex.getOrDefault(query.connectedUser(), new HashSet<>());

        List<BoardSummary> boards = boardIds.stream()
                .map(boardStore::get)
                .filter(Objects::nonNull)
                .map(b -> new BoardSummary(b.id(), b.title(), b.color(), null, 0, List.of()))
                .collect(Collectors.toList());

        int start = (query.pagination().page() - 1) * query.pagination().size();
        int end = Math.min(start + query.pagination().size(), boards.size());
        
        if (start > boards.size()) {
            return new Paginator<>(new ArrayList<>(), false);
        }

        List<BoardSummary> paginated = boards.subList(start, end);

        return new Paginator<>(paginated, end < boards.size());
    }
}