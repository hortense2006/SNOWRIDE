package view;

import model.groupes.Groupe;
import model.map.Sommet;

import java.util.List;
import java.util.Scanner;

/**
 * Vue de la gestion des groupes, du point de rendez-vous et des forfaits.
 */
public class GroupeView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public GroupeView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Menu de gestion des groupes.
     * @return 1 voir, 2 créer, 3 ajouter un membre, 4 supprimer un groupe, 5 retour
     */
    public int afficherMenuGroupes() {
        return afficherMenu("Mes groupes", new String[]{"Voir mes groupes",
                "Créer un groupe",
                "Ajouter un membre à un groupe",
                "Supprimer un groupe",
                "Retour"});
    }

    // METHODE n°2
    /**
     * Menu de gestion des forfaits.
     * @return 1 consulter, 2 acheter/ajouter, 3 retour
     */
    public int afficherMenuForfaits() {
        return afficherMenu("Mes forfaits", new String[]{"Consulter mes forfaits",
                "Ajouter un forfait",
                "Retour"});
    }

    // METHODE n°3
    /** @return nom du nouveau groupe */
    public String saisirNomGroupe() {
        return lireTexte("Nom du groupe :");
    }

    // METHODE n°4
    /** @return nom du membre à ajouter */
    public String saisirNomMembre() {
        return lireTexte("Nom du membre :");
    }

    // METHODE n°5
    /** @return true si le membre est un enfant */
    public boolean saisirEstEnfant() {
        return lireOuiNon("Ce membre est-il un enfant ?");
    }

    // METHODE n°6
    /**
     * Affiche la liste des groupes, numérotés à partir de 1.
     * @param groupes groupes de l'usager
     */
    public void afficherGroupes(List<Groupe> groupes) {
        if (groupes == null || groupes.isEmpty()) {
            afficherMessage("Vous n'avez aucun groupe.");
            return;
        }
        for (int i = 0; i < groupes.size(); i++) {
            Groupe g = groupes.get(i);
            afficherMessage(" " + (i + 1) + ". " + g.getNomGroupe() + " (" + g.getNbMembres() + " membre(s))");
        }
    }

    // METHODE n°7
    /**
     * Fait choisir un groupe dans la liste.
     * @param groupes groupes de l'usager (non vide)
     * @return groupe choisi
     */
    public Groupe choisirGroupe(List<Groupe> groupes) {
        afficherGroupes(groupes);
        int choix = lireEntier("Numéro du groupe :", 1, groupes.size());
        return groupes.get(choix - 1);
    }

    // METHODE n°8
    /**
     * Demande la position actuelle d'un membre pour le point de rendez-vous.
     * @param nomMembre nom du membre concerné
     * @return identifiant du point où se trouve le membre
     */
    public String saisirPositionMembre(String nomMembre) {
        return lireTexte("Position actuelle de " + nomMembre + " (ex : S05) :").toUpperCase();
    }

    // METHODE n°9
    /**
     * Affiche le point de rendez-vous proposé.
     * @param point point accessible à tous les membres, ou null si aucun
     */
    public void afficherPointRendezVous(Sommet point) {
        if (point == null) {
            afficherMessage("Aucun point de rendez-vous accessible à tous les membres.");
        } else {
            afficherMessage("Point de rendez-vous proposé : " + point.getNom() + " (" + point.getId() + ")");
        }
    }
    // METHODE n°10
    public String saisirNiveau(){
        return lireTexte("Niveau du membre :");
    }
    // METHODE n°11
    public String saisirTypeGlisse(){
        return lireTexte("Type de glisse du membre:");
    }
}
