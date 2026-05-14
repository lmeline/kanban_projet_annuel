package fr.esgi.fx.kanban.domain.shared.exceptions;

public class TimeStampException extends RuntimeException {
    public static class InvalidRange extends TimeStampException {
        public InvalidRange() {
            super("updatedAt ne peut pas être antérieur à createdAt");
        }
    }

    private TimeStampException(String message) {
        super(message);
    }
}
