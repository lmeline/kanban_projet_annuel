package fr.esgi.fx.kanban.application.user.queries.retrieveuser;

import fr.esgi.fx.kanban.application.shared.queries.Query;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

public record RetreiveUserQuery(UserId userId) implements Query { }
