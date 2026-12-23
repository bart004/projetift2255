package Erreurs;

/** L'utilisateur n'a pas le droit de faire l'opération demandée. */
public class AccesNonAutorise extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AccesNonAutorise(String message) {
        super(message);
    }
}
