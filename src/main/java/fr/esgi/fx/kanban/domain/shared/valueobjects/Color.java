package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.ColorException;

public record Color(String value) {
    private static final String HEX_PATTERN = "^#([A-F0-9]{3}|[A-F0-9]{6}|[A-F0-9]{8})$";

    public Color {
        if (value == null || value.isBlank()) {
            throw new ColorException.Empty();
        }

        value = value.trim().toUpperCase();

        if (!value.matches(HEX_PATTERN)) {
            throw new ColorException.InvalidColor(value);
        }
    }

    public static Color fromString(String value) { return new Color(value); }
}
