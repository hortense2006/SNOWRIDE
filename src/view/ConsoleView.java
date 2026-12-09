package view;

import java.util.Scanner;

/**
 * Classe de base de toutes les vues en mode console.
 * Elle centralise les saisies clavier (avec blindage) et l'affichage des messages,
 * pour que toutes les vues partagent le même {@link Scanner} sur System.in.
 * Aucune vue ne modifie le modèle : elles affichent et renvoient des saisies au contrôleur.
 */
public abstract class ConsoleView {

    // ATTRIBUTS
    /** Scanner partagé par toutes les vues (un seul Scanner sur System.in). */
    protected final Scanner sc;

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé, créé une seule fois dans le Main
     */
    protected ConsoleView(Scanner sc) {
        this.sc = sc;
    }

    // METHODE n°1
    /**
     * Affiche un message d'information.
     * @param message texte à afficher
     */
    public void afficherMessage(String message) {
        System.out.println(message);
    }

    // METHODE n°2
    /**
     * Affiche un message d'erreur compréhensible pour l'utilisateur.
     * @param message texte de l'erreur
     */
    public void afficherErreur(String message) {
        System.out.println("[Erreur] " + message);
    }

    // METHODE n°3
    /**
     * Demande un texte non vide à l'utilisateur.
     * @param question question affichée
     * @return texte saisi, sans espaces superflus
     */
    public String lireTexte(String question) {
        String saisie;
        do {
            System.out.println(question);
            saisie = sc.nextLine().trim();
            if (saisie.isEmpty()) {
                afficherErreur("La saisie ne peut pas être vide.");
            }
        } while (saisie.isEmpty());
        return saisie;
    }

    // METHODE n°4
    /**
     * Demande un entier compris entre min et max (bornes incluses).
     * Redemande tant que la saisie est invalide, sans faire planter le programme.
     * @param question question affichée
     * @param min valeur minimale acceptée
     * @param max valeur maximale acceptée
     * @return entier saisi
     */
    public int lireEntier(String question, int min, int max) {
        while (true) {
            String saisie = lireTexte(question);
            try {
                int valeur = Integer.parseInt(saisie);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
                afficherErreur("Veuillez saisir un nombre entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                afficherErreur("Veuillez saisir un nombre entier.");
            }
        }
    }

    // METHODE n°5
    /**
     * Demande un réel positif ou nul. Une saisie vide n'est pas acceptée.
     * @param question question affichée
     * @return réel saisi
     */
    public double lireReelPositif(String question) {
        while (true) {
            String saisie = lireTexte(question).replace(',', '.');
            try {
                double valeur = Double.parseDouble(saisie);
                if (valeur >= 0) {
                    return valeur;
                }
                afficherErreur("La valeur doit être positive.");
            } catch (NumberFormatException e) {
                afficherErreur("Veuillez saisir un nombre.");
            }
        }
    }

    // METHODE n°6
    /**
     * Pose une question fermée oui/non.
     * @param question question affichée
     * @return true si l'utilisateur répond oui
     */
    public boolean lireOuiNon(String question) {
        while (true) {
            String saisie = lireTexte(question + " (o/n)").toLowerCase();
            if (saisie.equals("o") || saisie.equals("oui")) {
                return true;
            }
            if (saisie.equals("n") || saisie.equals("non")) {
                return false;
            }
            afficherErreur("Répondez par o ou n.");
        }
    }

    // METHODE n°7
    /**
     * Affiche un menu numéroté à partir de 1 et renvoie le choix de l'utilisateur.
     * @param titre titre du menu
     * @param options tableau des libellés des options, dans l'ordre
     * @return numéro de l'option choisie (entre 1 et options.length)
     */
    public int afficherMenu(String titre, String[] options) {
        System.out.println();
        System.out.println("===== " + titre + " =====");
        for (int i = 0; i < options.length; i++) {
            System.out.println(" " + (i + 1) + ". " + options[i]);
        }
        return lireEntier("Votre choix :", 1, options.length);
    }
}
