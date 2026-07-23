package fr.esgi.fx.kanban.domain.shared.valueobjects;

import fr.esgi.fx.kanban.domain.shared.exceptions.LabelException;

public record Label(String value) {
    private static final String VALID_PATTERN = "^[\\p{L}0-9_\\- ]+$";
    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 20;

    public Label {
        if (value == null) {
            throw new LabelException.Empty();
        }

        value = value.trim();

        if (value.length() < MIN_LENGTH) throw new LabelException.TooShort(MIN_LENGTH);
        if (value.length() > MAX_LENGTH) throw new LabelException.TooLong(MAX_LENGTH);

        if (!value.matches(VALID_PATTERN)) throw new LabelException.InvalidFormat(VALID_PATTERN);
    }

    public static Label fromString(String value) { return new Label(value); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Label other)) return false;
        return value.toLowerCase().equals(other.value.toLowerCase());
    }

    @Override
    public int hashCode() {
        return value.toLowerCase().hashCode();
    }
}
