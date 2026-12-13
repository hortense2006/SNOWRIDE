package exceptions;

// levée quand l'utilisateur demande à revenir en arrière, rattrapée par le menu précédent
public class RetourException extends RuntimeException {
    public RetourException() {
        super("retour au menu précédent");
    }
}
