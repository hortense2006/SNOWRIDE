package exceptions;

// erreur bloquante dans un fichier de données, on garde le fichier et la ligne en cause
public class FichierInvalideException extends ExceptionPersonnalisable {

    private final String fichier;
    private final int ligne;

    public FichierInvalideException(String fichier, int ligne, String message) {
        super(fichier + (ligne > 0 ? ", ligne " + ligne : "") + " : " + message);
        this.fichier = fichier;
        this.ligne = ligne;
    }

    public String getFichier() {
        return fichier;
    }

    public int getLigne() {
        return ligne;
    }
}
