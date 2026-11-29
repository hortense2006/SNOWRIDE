package exceptions;
/* Pour la gestion des erreurs, on peut utiliser cette classe pour les exceptions personnalisées*/
public class ExceptionPersonnalisable extends RuntimeException {
    public ExceptionPersonnalisable(String message) {
        super(message);
    }
}
