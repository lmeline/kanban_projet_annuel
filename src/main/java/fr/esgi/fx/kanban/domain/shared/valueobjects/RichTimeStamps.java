package fr.esgi.fx.kanban.domain.shared.valueobjects;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Timestamps métier enrichis avec une dimension "activité".
 *
 * <ul>
 *   <li>{@code createdAt} : instant de création, immuable.</li>
 *   <li>{@code lastModifiedAt} : dernière modification structurelle de l'agrégat
 *       (titre, couleur, membre, colonne, type de tâche…).</li>
 *   <li>{@code lastActivityAt} : dernière activité dans le scope de l'agrégat
 *       (événement métier interne ou cross-agrégat), mise à jour via domain event.</li>
 * </ul>
 *
 * La colonne SQL {@code updated_at} (touchée automatiquement par la base à chaque UPDATE)
 * est purement technique et n'a pas d'équivalent ici.
 */
public record RichTimeStamps(
        LocalDateTime createdAt,
        LocalDateTime lastModifiedAt,
        LocalDateTime lastActivityAt
) {
    public RichTimeStamps {
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(lastModifiedAt, "lastModifiedAt");
        Objects.requireNonNull(lastActivityAt, "lastActivityAt");
    }

    public static RichTimeStamps create() {
        LocalDateTime now = LocalDateTime.now();
        return new RichTimeStamps(now, now, now);
    }

    public RichTimeStamps touchModified() {
        return new RichTimeStamps(createdAt, LocalDateTime.now(), lastActivityAt);
    }

    public RichTimeStamps touchActivity(LocalDateTime at) {
        Objects.requireNonNull(at, "at");
        return new RichTimeStamps(createdAt, lastModifiedAt, at);
    }
}
