package view;

import model.utilisateurs.Usager;

import java.util.Scanner;

/**
 * Vue de la gestion du profil de l'usager : affichage et saisie
 * du niveau, du type de glisse et du mot de passe.
 */
public class UsagerView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public UsagerView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Menu de gestion du profil.
     * @return 1 voir, 2 niveau, 3 type de glisse, 4 mot de passe, 5 retour
     */
    public int afficherMenuProfil() {
        return afficherMenu("Mon profil", new String[]{"Voir mon profil",
                "Modifier mon niveau",
                "Modifier mon type de glisse",
                "Modifier mon mot de passe",
                "Retour"});
    }

    // METHODE n°2
    /**
     * Affiche les informations du profil.
     * @param usager usager connecté
     */
    public void afficherProfil(Usager usager) {
        afficherMessage("\n===== Mon profil =====");
        afficherMessage("Identifiant : " + usager.getIdProfil());
        afficherMessage("Nom : " + usager.getPrenom() + " " + usager.getNom());
        afficherMessage("Niveau : " + valeurOuNonRenseigne(usager.getNiveau()));
        afficherMessage("Type de glisse : " + valeurOuNonRenseigne(usager.getTypeGlisse()));
    }

    // METHODE n°3
    /**
     * Demande le niveau de l'usager (couleurs de pistes accessibles).
     * @return niveau choisi
     */
    public String saisirNiveau() {
        int choix = afficherMenu("Votre niveau (piste la plus difficile acceptée)", new String[]{"Verte", "Bleue", "Rouge", "Noire"});
        switch (choix) {
            case 1: return "VERTE";
            case 2: return "BLEUE";
            case 3: return "ROUGE";
            default: return "NOIRE";
        }
    }

    // METHODE n°4
    /**
     * Demande le type de glisse de l'usager.
     * @return type de glisse choisi
     */
    public String saisirTypeGlisse() {
        int choix = afficherMenu("Votre type de glisse", new String[]{"Ski", "Snowboard", "Luge", "Raquettes"});
        switch (choix) {
            case 1: return "SKI";
            case 2: return "SNOWBOARD";
            case 3: return "LUGE";
            default: return "RAQUETTES";
        }
    }

    // METHODE n°5
    /**
     * Demande le nouveau mot de passe.
     * @return mot de passe saisi
     */
    public String saisirNouveauMdp() {
        while (true) {
            String mdp = lireMotDePasse("Nouveau mot de passe (6 caractères min, lettres et chiffres) :");
            String refus = model.utilisateurs.MotDePasse.verifierRegles(mdp);
            if (refus != null) {
                afficherErreur(refus + ".");
                continue;
            }
            if (mdp.equals(lireMotDePasse("Confirmez le nouveau mot de passe :"))) {
                return mdp;
            }
            afficherErreur("Les deux mots de passe ne correspondent pas.");
        }
    }

    // mot de passe actuel, demandé avant tout changement
    public String saisirAncienMdp() {
        return lireMotDePasse("Mot de passe actuel :");
    }

    // Outil d'affichage
    private String valeurOuNonRenseigne(String valeur) {
        if (valeur == null || valeur.isEmpty()) {
            return "non renseigné";
        }
        return valeur;
    }
}
