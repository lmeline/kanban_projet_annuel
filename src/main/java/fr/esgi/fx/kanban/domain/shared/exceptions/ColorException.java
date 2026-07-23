package fr.esgi.fx.kanban.domain.shared.exceptions;

public class ColorException extends RuntimeException {

    private ColorException(String message) { super(message); }

    // Sous-classe pour le cas vide / null
    public static class Empty extends ColorException {
        public Empty() { super("La couleur ne peut pas être nulle ou vide."); }
    }

    // Sous-classe pour le format invalide
    public static class InvalidColor extends ColorException {
        public InvalidColor(String value) { super("La valeur '" + value + "' n'est pas une couleur hexadécimale valide (ex: #FF5733 ou #F53)."); }
    }
}
