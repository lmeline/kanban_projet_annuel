package fr.esgi.fx.kanban.application.user.queries;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.application.shared.queries.parameters.Research;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;

import java.util.Optional;

public record SearchUsersQuery(
        Research research,
        Optional<BoardId> excludedBoardId
) implements Query { }
