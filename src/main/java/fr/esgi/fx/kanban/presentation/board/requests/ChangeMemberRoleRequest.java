package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.ChangeMemberRoleCommand;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardRoleException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardRole;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record ChangeMemberRoleRequest(
        String boardId,
        String memberId,
        String role
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }

        try { UserId.fromString(memberId); }
        catch (IdentifierException e) { errors.put("memberId", e.getMessage()); }

        try { BoardRole.fromString(role); }
        catch (BoardRoleException e) { errors.put("role", e.getMessage()); }

        return errors;
    }

    public ChangeMemberRoleCommand toCommand(String authorId) {
        return new ChangeMemberRoleCommand(
            UserId.fromString(authorId),
            BoardId.fromString(boardId),
            UserId.fromString(memberId),
            BoardRole.fromString(role)
        );
    }
}
