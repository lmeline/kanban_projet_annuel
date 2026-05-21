package fr.esgi.fx.kanban.domain.shared.exceptions;

public class PositionException extends RuntimeException {
    private PositionException(String message) {
        super(message);
    }

    public static class NullValue extends PositionException {
        public NullValue() { super("Une position ne peut être null ou égale à zéro");}
    }
}
