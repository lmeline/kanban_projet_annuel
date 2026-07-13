package fr.esgi.fx.kanban.infrastructure.purchase.persistence;

import fr.esgi.fx.kanban.domain.board.valueobjects.BoardId;
import fr.esgi.fx.kanban.domain.board.valueobjects.BoardTitle;
import fr.esgi.fx.kanban.domain.purchase.BoardPurchase;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseId;
import fr.esgi.fx.kanban.domain.purchase.valueobjects.PurchaseStatus;
import fr.esgi.fx.kanban.domain.shared.valueobjects.Color;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class BoardPurchaseRowMapper {

    public static BoardPurchase toAggregate(ResultSet rs) throws SQLException {
        return BoardPurchase.restore(
                PurchaseId.fromUuid((UUID) rs.getObject("id")),
                BoardId.fromUuid((UUID) rs.getObject("board_id")),
                UserId.fromString(rs.getString("user_id")),
                BoardTitle.fromString(rs.getString("title")),
                Color.fromString(rs.getString("color")),
                PurchaseStatus.valueOf(rs.getString("status"))
        );
    }
}
