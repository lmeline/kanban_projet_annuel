package fr.esgi.fx.kanban.presentation.purchase.requests;

import fr.esgi.fx.kanban.application.purchase.commands.InitiateBoardPurchaseCommand;
import fr.esgi.fx.kanban.domain.board.exceptions.BoardTitleException;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP body of the board checkout request. A board only needs a name and a color;
 * columns and task types are generic defaults set by the domain.
 */
public record BoardCheckoutRequest(String name, String color) {

    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        try { BoardTitle.fromString(name); }
        catch (BoardTitleException e) { errors.put("name", e.getMessage()); }

        try { Color.fromString(color); }
        catch (ColorException e) { errors.put("color", e.getMessage()); }

        return errors;
    }

    public InitiateBoardPurchaseCommand toCommand(String userId) {
        return new InitiateBoardPurchaseCommand(
                UserId.fromString(userId),
                BoardTitle.fromString(name),
                Color.fromString(color));
    }
}
