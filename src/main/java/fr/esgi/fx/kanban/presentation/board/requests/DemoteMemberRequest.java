package fr.esgi.fx.kanban.presentation.board.requests;

import fr.esgi.fx.kanban.application.board.commands.DemoteMemberCommand;
import fr.esgi.fx.kanban.application.board.commands.PromoteMemberCommand;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.TaskTypeId;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

public record DemoteMemberRequest(
        String boardId,
        String memberId
) {
    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardId.fromString(boardId); }
        catch (IdentifierException e) { errors.put("boardId", e.getMessage()); }

        try { TaskTypeId.fromString(memberId); }
        catch (IdentifierException e) { errors.put("memberId", e.getMessage()); }

        return errors;
    }

    public DemoteMemberCommand toCommand(String authorId) {
        return new DemoteMemberCommand(
                UserId.fromString(authorId),
                BoardId.fromString(boardId),
                UserId.fromString(memberId)
        );
    }
}
