package fr.esgi.fx.kanban.domain.shared.exceptions;

public class LabelException extends RuntimeException {
    private LabelException(String message) {
        super(message);
    }

    public static class Empty extends LabelException {
        public Empty() { super("Un label ne peut être vide"); }
    }

    public static class TooShort extends LabelException {
        public TooShort(int limit) { super("Un label doit contenir au moins " + limit + " caractères"); }
    }

    public static class TooLong extends LabelException {
        public TooLong(int limit) { super("Un label doit contenir au maximum " + limit + " caractères"); }
    }

    public static class InvalidFormat extends LabelException {
        public InvalidFormat(String pattern) { super("Format de label invalide, doit matcher ce pattern : " + pattern); }
    }
}
