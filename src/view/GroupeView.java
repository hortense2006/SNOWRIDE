package view;

import model.groupes.Groupe;
import model.groupes.Membre;
import model.map.Sommet;

import java.util.List;
import java.util.Map;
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
                "Retirer un membre d'un groupe",
                "Itinéraire pour tout un groupe",
                "Supprimer un groupe",
                "Retour"});
    }

    // METHODE n°2
    /**
     * Menu de gestion des forfaits.
     * @return 1 consulter, 2 acheter/ajouter, 3 retour
     */
    public int afficherMenuForfaits() {
        return afficherMenu("Mes forfaits", new String[]{"Forfait de chaque membre d'un groupe",
                "Qui doit acheter un forfait ?",
                "Les forfaits de la station (âges, accès, prix)",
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
            afficherMessage("\n " + (i + 1) + ". " + g.getNomGroupe() + " (" + g.getNbMembres() + " membre(s))");
            // détail des membres et niveau commun du groupe
            for (Membre m : g.getMembres()) {
                afficherMessage("      " + decrireMembre(m));
            }
            if (g.getNiveauMinimal() != null) {
                afficherMessage("      niveau du groupe : pistes " + PlanView.nomCouleur(g.getNiveauMinimal()) + "s au maximum");
            }
        }
    }

    // METHODE n°7
    /**
     * Fait choisir un groupe dans la liste.
     * @param groupes groupes de l'usager (non vide)
     * @return groupe choisi
     */
    public Groupe choisirGroupe(List<Groupe> groupes) {
        java.util.List<String> libelles = new java.util.ArrayList<>();
        for (Groupe g : groupes) {
            libelles.add(g.getNomGroupe() + " (" + g.getNbMembres() + " membre(s))");
        }
        return groupes.get(choisirDansListe("Choisissez un groupe", libelles));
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
        int choix = afficherMenu("Niveau du membre (piste la plus difficile qu'il peut descendre)",
                new String[]{"Verte (débutant)", "Bleue", "Rouge", "Noire (expert)"});
        return Membre.NIVEAUX.get(choix - 1);
    }
    // METHODE n°11
    public String saisirTypeGlisse(){
        int choix = afficherMenu("Type de glisse du membre", new String[]{"Ski", "Snowboard", "Luge", "Raquettes"});
        String[] types = {"SKI", "SNOWBOARD", "LUGE", "RAQUETTES"};
        return types[choix - 1];
    }

    // methode n°12 : année de naissance, 0 si l'usager ne veut pas la donner
    public int saisirAnneeNaissance() {
        while (true) {
            int annee = lireEntier("Année de naissance du membre (0 si inconnue) :", 0, java.time.Year.now().getValue());
            if (annee == 0 || annee >= 1900) {
                return annee;
            }
            afficherErreur("Année invalide.");
        }
    }
    // methode n°13 : type d'infrastructure voulu pour le rendez vous, null pour n'importe où
    public String saisirTypeRendezVous() {
        int choix = afficherMenu("Lieu du rendez-vous", new String[]{"N'importe quel point",
                "Restauration", "Salle Hors-sac", "Sanitaire", "Accueil"});
        switch (choix) {
            case 2: return "Restauration";
            case 3: return "Salle Hors-sac";
            case 4: return "Sanitaire";
            case 5: return "Accueil";
            default: return null;
        }
    }
    // methode n°14 : temps ou distance de chaque membre jusqu'au rendez vous
    public void afficherDistancesRendezVous(Map<Membre, Double> distances) {
        for (Map.Entry<Membre, Double> e : distances.entrySet()) {
            afficherMessage(" " + e.getKey().getNom() + " : " + (int) Math.round(e.getValue()) + " min environ");
        }
    }
    // methode n°15 : forfait de chaque membre et pass famille
    public void afficherForfaits(Map<Membre, String> forfaits, boolean passFamille) {
        afficherMessage("\n===== Forfaits du groupe =====");
        if (forfaits.isEmpty()) {
            afficherMessage("Le groupe ne contient aucun membre.");
            return;
        }
        for (Map.Entry<Membre, String> e : forfaits.entrySet()) {
            afficherMessage(" " + e.getKey().getNom() + " : " + e.getValue());
        }
        if (passFamille) {
            afficherMessage("Ce groupe peut bénéficier du Pass Famille+.");
        }
        afficherMessage("Remontées accessibles aux piétons : Grand Jeu et Armoise (forfait piéton).");
    }

    // choix d'un membre du groupe
    public Membre choisirMembre(Groupe g) {
        java.util.List<String> libelles = new java.util.ArrayList<>();
        for (Membre m : g.getMembres()) {
            libelles.add(decrireMembre(m));
        }
        return g.getMembres().get(choisirDansListe("Choisissez un membre", libelles));
    }

    // une ligne lisible pour un membre
    public String decrireMembre(Membre m) {
        String texte = m.getNom() + " : pistes " + PlanView.nomCouleur(m.getNiveau()) + "s max";
        if (m.getTypeGlisse() != null && !m.getTypeGlisse().isBlank()) {
            texte += ", " + m.getTypeGlisse().toLowerCase();
        }
        if (m.isEnfant()) {
            texte += ", enfant";
        }
        if (m.getAnneeNaissance() > 0) {
            texte += ", né(e) en " + m.getAnneeNaissance();
        }
        return texte;
    }

    // niveau commun d'un groupe en toutes lettres
    public String decrireNiveauGroupe(Groupe g) {
        String niveau = g.getNiveauMinimal();
        if (niveau == null) {
            return "de tous niveaux";
        }
        return PlanView.nomCouleur(niveau) + "s au maximum (niveau du membre le moins à l'aise)";
    }

    // fiche d'information sur tous les forfaits de la station
    public void afficherInfosForfaits(java.util.List<model.groupes.InfosForfaits.Info> infos) {
        afficherMessage("\n===== Les forfaits d'Aussois, hiver 2026-2027 =====");
        String sectionCourante = "";
        for (model.groupes.InfosForfaits.Info i : infos) {
            if (!i.getSection().equals(sectionCourante)) {
                sectionCourante = i.getSection();
                afficherMessage("\n--- " + titreSection(sectionCourante) + " ---");
            }
            afficherMessage(" " + i.getNom());
            afficherMessage("    pour qui : " + i.getPourQui());
            afficherMessage("    accès    : " + i.getAcces());
            afficherMessage("    prix     : " + i.getPrix().replace(" | ", ", "));
        }
        afficherMessage("\nTarifs en caisse, avec justificatif d'âge. Des réductions existent en achetant en ligne.");
    }

    // outil : titre lisible d'une section du fichier
    private String titreSection(String section) {
        switch (section.toUpperCase()) {
            case "ALPIN": return "Forfaits ski alpin";
            case "GRATUIT": return "Forfaits gratuits";
            case "PIETON": return "Piétons et raquettes";
            case "FAMILLE": return "Offre famille";
            default: return "Autres offres";
        }
    }
}
