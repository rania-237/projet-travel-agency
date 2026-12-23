package tn.isamm.travelagency.exception;

/** Levee quand une operation entre en conflit avec l'etat actuel des donnees (HTTP 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
