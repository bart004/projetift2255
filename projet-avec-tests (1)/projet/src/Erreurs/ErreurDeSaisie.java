package Erreurs;

public class ErreurDeSaisie extends RuntimeException {
    public ErreurDeSaisie(String message) {
        super(message);
    }
}
