package fr.esgi.fx.kanban.domain.shared.valueobjects;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Timestamps métier enrichis avec une dimension "activité".
 *
 * <ul>
 *   <li>{@code createdAt} : instant de création, immuable.</li>
 *   <li>{@code lastModifiedAt} : dernière modification structurelle de l'agrégat
 *       (titre, couleur, membre, colonne, type de tâche…).</li>
 *   <li>{@code lastActivityAt} : dernière activité dans le scope de l'agrégat
 *       (événement métier interne ou cross-agrégat), mise à jour via domain event.
 *       Optionnel : un agrégat sans dimension activité (ex. {@link
 *       fr.esgi.fx.kanban.domain.user.User}) renvoie {@link Optional#empty()}.</li>
 * </ul>
 *
 * La colonne SQL {@code updated_at} (touchée automatiquement par la base à chaque UPDATE)
 * est purement technique et n'a pas d'équivalent ici.
 */
public record TimeStamps(
        LocalDateTime createdAt,
        LocalDateTime lastModifiedAt,
        LocalDateTime lastActivityAt
) {
    public TimeStamps {
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(lastModifiedAt, "lastModifiedAt");
        Objects.requireNonNull(lastActivityAt, "lastActivityAt");
    }

    public static TimeStamps create() {
        LocalDateTime now = LocalDateTime.now();
        return new TimeStamps(now, now, now);
    }

    public TimeStamps touchModified() {
        return new TimeStamps(createdAt, LocalDateTime.now(), lastActivityAt);
    }

    public TimeStamps touchActivity(LocalDateTime lastActivityAt) {
        Objects.requireNonNull(lastActivityAt, "lastActivityAt");
        return new TimeStamps(createdAt, lastModifiedAt, lastActivityAt);
    }
}
