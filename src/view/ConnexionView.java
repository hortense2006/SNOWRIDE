package view;

import java.util.Scanner;

/**
 * Vue de la connexion et de l'inscription.
 * Elle se contente de demander les informations : la vérification
 * est faite par le modèle (Authentification) via AuthentificationController.
 */
public class ConnexionView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public ConnexionView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Demande l'identifiant (utilisé par AuthentificationController.connexion()).
     * @return identifiant saisi
     */
    public String afficherId() {
        return lireTexte("Identifiant :");
    }

    // METHODE n°2
    /**
     * Demande le mot de passe (utilisé par AuthentificationController.connexion()).
     * @return mot de passe saisi
     */
    public String afficherMdp() {
        return lireTexte("Mot de passe :");
    }

    // METHODE n°3
    /**
     * Demande le nom lors de l'inscription.
     * @return nom saisi
     */
    public String saisirNom() {
        return lireTexte("Nom :");
    }

    // METHODE n°4
    /**
     * Demande le prénom lors de l'inscription.
     * @return prénom saisi
     */
    public String saisirPrenom() {
        return lireTexte("Prénom :");
    }

    // METHODE n°5
    /**
     * Demande un nouveau mot de passe et sa confirmation.
     * Redemande tant que les deux saisies sont différentes.
     * @return mot de passe confirmé
     */
    public String saisirNouveauMdp() {
        while (true) {
            String mdp = lireTexte("Choisissez un mot de passe :");
            String confirmation = lireTexte("Confirmez le mot de passe :");
            if (mdp.equals(confirmation)) {
                return mdp;
            }
            afficherErreur("Les deux mots de passe ne correspondent pas.");
        }
    }

    // METHODE n°6
    /** Confirme la création du compte. */
    public void afficherCompteCree() {
        afficherMessage("Votre compte a bien été créé.");
    }
}
