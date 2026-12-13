package view;

import exceptions.RetourException;

import model.map.Sommet;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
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
    // faux pendant les menus qui ont déjà leur propre sortie (quitter, se déconnecter...)
    private boolean retourActif = true;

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
            // on rappelle qu'on peut revenir en arrière, sauf sur le choix d'un menu
            if (retourActif && !question.equals("Votre choix :")) {
                System.out.println(question + "  (retour = revenir en arrière)");
            } else {
                System.out.println(question);
            }
            saisie = sc.nextLine().trim();
            if (retourActif && saisie.equalsIgnoreCase("retour")) {
                throw new RetourException();
            }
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
        // bouton retour sur les menus qui n'ont pas déjà une sortie
        boolean avecRetour = !aDejaUneSortie(options);
        if (!avecRetour) {
            boolean avant = retourActif;
            retourActif = false;
            try {
                return lireEntier("Votre choix :", 1, options.length);
            } finally {
                retourActif = avant;
            }
        }
        System.out.println(" 0. Retour");
        int choix = lireEntier("Votre choix :", 0, options.length);
        if (choix == 0) {
            throw new RetourException();
        }
        return choix;
    }

    // outil : vrai si le menu a déjà une option pour sortir
    private boolean aDejaUneSortie(String[] options) {
        for (String o : options) {
            String t = o.toLowerCase();
            if (t.contains("retour") || t.contains("quitter") || t.contains("déconnecter") || t.contains("changer de type")) {
                return true;
            }
        }
        return false;
    }

    // choix dans une liste : on peut taper le numéro ou une partie du nom
    // renvoie la position choisie dans la liste
    public int choisirDansListe(String titre, List<String> libelles) {
        if (libelles == null || libelles.isEmpty()) {
            throw new RetourException(); // rien à choisir, on revient au menu
        }
        System.out.println();
        System.out.println("===== " + titre + " =====");
        for (int i = 0; i < libelles.size(); i++) {
            System.out.println(String.format(" %2d. %s", i + 1, libelles.get(i)));
        }
        while (true) {
            String saisie = lireTexte("Numéro ou début du nom :");
            try {
                int n = Integer.parseInt(saisie);
                if (n >= 1 && n <= libelles.size()) {
                    return n - 1;
                }
                afficherErreur("Choisissez un numéro entre 1 et " + libelles.size() + ".");
                continue;
            } catch (NumberFormatException e) {
                // ce n'est pas un numéro, on cherche par le nom
            }
            List<Integer> trouves = new ArrayList<>();
            String cherche = simplifier(saisie);
            for (int i = 0; i < libelles.size(); i++) {
                if (simplifier(libelles.get(i)).contains(cherche)) {
                    trouves.add(i);
                }
            }
            if (trouves.size() == 1) {
                System.out.println("-> " + libelles.get(trouves.get(0)));
                return trouves.get(0);
            }
            if (trouves.isEmpty()) {
                afficherErreur("Aucun résultat pour « " + saisie + " ».");
                continue;
            }
            // plusieurs résultats : on affiche seulement ceux là
            System.out.println("Plusieurs résultats :");
            for (int i : trouves) {
                System.out.println(String.format(" %2d. %s", i + 1, libelles.get(i)));
            }
        }
    }

    // saisie d'un mot de passe
    // pas de masquage : la console java bloque ensuite le scanner sous windows
    public String lireMotDePasse(String question) {
        return lireTexte(question);
    }

    // outil : minuscules sans accents pour comparer les noms
    private static String simplifier(String texte) {
        String t = Normalizer.normalize(texte.toLowerCase().trim(), Normalizer.Form.NFD);
        return t.replaceAll("\\p{M}", "");
    }

    // choix d'un point du domaine dans la liste, du plus haut au plus bas
    public Sommet choisirPoint(String titre, List<Sommet> points) {
        List<String> libelles = new ArrayList<>();
        for (Sommet s : points) {
            libelles.add(String.format("%-40s %4d m", s.getNom(), (int) s.getAltitude()));
        }
        return points.get(choisirDansListe(titre, libelles));
    }

}
