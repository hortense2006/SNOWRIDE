package controller;

import exceptions.ExceptionPersonnalisable;
import model.groupes.GestionForfaits;
import model.groupes.InfosForfaits;
import model.groupes.Groupe;
import model.groupes.Membre;
import model.groupes.PointRendezVous;
import model.map.Sommet;
import model.utilisateurs.Authentification;
import model.utilisateurs.Profil;
import model.utilisateurs.Usager;
import view.GroupeView;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur des groupes : création et suppression de groupes, ajout de membres,
 * recherche d'un point de rendez-vous et gestion des forfaits.
 */
public class GroupeController {

    // ATTRIBUTS
    private final Authentification auth;
    private final ItineraireController itineraireC;
    private final GroupeView view;

    // CONSTRUCTEUR
    /**
     * @param auth session active (pour récupérer l'usager et ses groupes)
     * @param itineraireC contrôleur des recherches, réutilisé pour l'itinéraire de groupe
     * @param view vue des groupes
     */
    public GroupeController(Authentification auth, ItineraireController itineraireC, GroupeView view) {
        this.auth = auth;
        this.itineraireC = itineraireC;
        this.view = view;
    }

    // METHODE n°1
    /**
     * Cas d'utilisation « Gérer mes groupes » : boucle sur le menu des groupes.
     */
    public void gererGroupes() {
        Usager usager = getUsagerConnecte();
        if (usager == null) {
            view.afficherErreur("Aucun usager connecté.");
            return;
        }
        boolean retour = false;
        while (!retour) {
            try { // le bouton retour ramène à ce menu
                switch (view.afficherMenuGroupes()) {
                    case 1:
                        view.afficherGroupes(usager.getGroupe());
                        break;
                    case 2:
                        creerGroupe(usager);
                        break;
                    case 3:
                        ajouterMembre(usager);
                        break;
                    case 4:
                        retirerMembre(usager);
                        break;
                    case 5:
                        rechercherItineraireGroupe();
                        break;
                    case 6:
                        supprimerGroupe(usager);
                        break;
                    default:
                        retour = true;
                        break;
                }
            } catch (exceptions.RetourException e) {
                view.afficherMessage("Retour au menu.");
            }
        }
    }

    // METHODE n°2
    /**
     * Crée un groupe et l'ajoute aux groupes de l'usager.
     * @param usager usager connecté
     */
    public void creerGroupe(Usager usager) {
        if (usager.getGroupe() == null) {
            view.afficherErreur("La liste des groupes de l'usager n'est pas initialisée.");
            return;
        }
        String nom = view.saisirNomGroupe();
        // deux groupes du même nom seraient impossibles à distinguer
        for (Groupe existant : usager.getGroupe()) {
            if (existant.getNomGroupe().equalsIgnoreCase(nom)) {
                view.afficherErreur("Vous avez déjà un groupe « " + nom + " ».");
                return;
            }
        }
        Groupe g = new Groupe(UUID.randomUUID().toString(), nom);
        usager.ajouterGroupe(g);
        sauvegarderGroupes(); // enregistré tout de suite, même si le programme est coupé
        view.afficherMessage("Groupe « " + g.getNomGroupe() + " » créé.");
        // l'usager fait en général partie de son groupe
        if (view.lireOuiNon("Vous ajouter vous même au groupe ?")) {
            String niveau = usager.getNiveau() != null ? usager.getNiveau() : view.saisirNiveau();
            String glisse = usager.getTypeGlisse() != null ? usager.getTypeGlisse() : view.saisirTypeGlisse();
            Membre moi = new Membre(usager.getPrenom(), niveau, glisse, false);
            moi.setAnneeNaissance(view.saisirAnneeNaissance()); // sert au calcul des forfaits
            g.ajouterMembre(moi);
            sauvegarderGroupes();
        }
        while (view.lireOuiNon("Ajouter un autre membre maintenant ?")) {
            ajouterMembreA(g);
        }
    }

    // METHODE n°3
    /**
     * Ajoute un membre à un groupe choisi par l'usager.
     * @param usager usager connecté
     */
    public void ajouterMembre(Usager usager) {
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        ajouterMembreA(g);
    }

    // METHODE n°4
    /**
     * Supprime un groupe choisi par l'usager, après confirmation.
     * @param usager usager connecté
     */
    public void supprimerGroupe(Usager usager) {
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        if (view.lireOuiNon("Supprimer le groupe « " + g.getNomGroupe() + " » ?")) {
            usager.supprimerGroupe(g);
            sauvegarderGroupes();
            view.afficherMessage("Groupe supprimé.");
        }
    }

    // METHODE n°5
    /**
     * Lance une recherche d'itinéraire adaptée à tous les membres d'un groupe.
     */
    public void rechercherItineraireGroupe() {
        Usager usager = getUsagerConnecte();
        if (usager == null) return;
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        if (g.getNbMembres() == 0) {
            view.afficherErreur("Le groupe « " + g.getNomGroupe() + " » n'a aucun membre.");
            return;
        }
        view.afficherMessage("L'itinéraire n'utilisera que des pistes " + view.decrireNiveauGroupe(g) + ".");
        itineraireC.rechercherItineraire(g);
    }

    // METHODE n°6
    /**
     * Cas d'utilisation « Rechercher un point de rendez-vous » pour un groupe.
     */
    public void rechercherPointRendezVous() {
        Usager usager = getUsagerConnecte();
        if (usager == null) {
            view.afficherErreur("Aucun usager connecté.");
            return;
        }
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        if (g.getNbMembres() < 2) {
            view.afficherErreur("Il faut au moins deux membres pour chercher un point de rendez-vous.");
            return;
        }
        // position de chaque membre, choisie dans la liste des points
        HashMap<Membre, String> positions = new HashMap<>();
        List<Sommet> points = itineraireC.getPlan().getPointsVisibles();
        for (Membre m : g.getMembres()) {
            positions.put(m, view.choisirPoint("Où se trouve " + m.getNom() + " ?", points).getId());
        }
        String type = view.saisirTypeRendezVous();
        try {
            PointRendezVous rdv = new PointRendezVous(itineraireC.getPlan(), g);
            Sommet point = rdv.rechercherPoint(positions, type);
            view.afficherPointRendezVous(point);
            if (point != null) {
                view.afficherDistancesRendezVous(rdv.getDistanceParMembre());
            }
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // METHODE n°7
    /**
     * Cas d'utilisation « Gérer mes forfaits ».
     */
    public void gererForfaits() {
        boolean retour = false;
        while (!retour) {
            try { // le bouton retour ramène à ce menu
                int choixForfait = view.afficherMenuForfaits();
                switch (choixForfait) {
                    case 1:
                    case 2: {
                        Usager usager = getUsagerConnecte();
                        if (usager == null) {
                            view.afficherErreur("Aucun usager connecté.");
                            break;
                        }
                        Groupe g = choisirGroupe(usager);
                        if (g == null) break;
                        GestionForfaits forfaits = chargerForfaits();
                        java.util.LinkedHashMap<Membre, String> liste = forfaits.forfaitsDuGroupe(g);
                        ajouterPrix(liste); // prix de la catégorie à côté de chaque membre
                        if (choixForfait == 2) {
                            // on garde seulement ceux qui paient
                            liste.keySet().removeIf(m -> !forfaits.besoinForfait(m));
                            if (liste.isEmpty() && g.getNbMembres() > 0) {
                                view.afficherMessage("Personne dans ce groupe n'a besoin d'acheter un forfait.");
                                break;
                            }
                        }
                        view.afficherForfaits(liste, forfaits.eligiblePassFamille(g));
                        break;
                    }
                    case 3:
                        afficherInfosForfaits();
                        break;
                    default:
                        retour = true;
                        break;
                }
            } catch (exceptions.RetourException e) {
                view.afficherMessage("Retour au menu.");
            }
        }
    }

    // Outil n°1 : fait choisir un groupe, ou renvoie null si l'usager n'en a aucun
    private Groupe choisirGroupe(Usager usager) {
        List<Groupe> groupes = usager.getGroupe();
        if (groupes == null || groupes.isEmpty()) {
            view.afficherMessage("Vous n'avez aucun groupe. Créez-en un d'abord.");
            return null;
        }
        return view.choisirGroupe(groupes);
    }

    // Outil n°2 : renvoie l'usager connecté, ou null si le profil actif n'est pas un Usager
    private Usager getUsagerConnecte() {
        Profil p = auth.getProfilActif();
        if (p instanceof Usager) {
            return (Usager) p; // transtypage (downcasting) du Profil en Usager
        }
        return null;
    }

    // outil n°3 : règles de forfait lues dans le fichier, sinon règles par défaut
    private GestionForfaits chargerForfaits() {
        GestionForfaits forfaits = new GestionForfaits();
        try {
            forfaits.chargerRegles(FICHIER_FORFAITS);
        } catch (IOException | ExceptionPersonnalisable e) {
            view.afficherMessage("Règles de forfait par défaut utilisées (" + e.getMessage() + ").");
        }
        return forfaits;
    }

    // fichier des règles de forfait de la saison
    private static final String FICHIER_FORFAITS = "src/fichiers_textes/forfaits.txt";

    // outil n°4 : saisie d'un membre puis ajout au groupe, sans doublon de nom
    private void ajouterMembreA(Groupe g) {
        Membre m = new Membre(view.saisirNomMembre(),view.saisirNiveau(),view.saisirTypeGlisse(),view.saisirEstEnfant());
        m.setAnneeNaissance(view.saisirAnneeNaissance()); // sert au calcul des forfaits
        if (g.ajouterMembre(m)) {
            sauvegarderGroupes();
            view.afficherMessage(m.getNom() + " a été ajouté(e) au groupe « " + g.getNomGroupe() + " ».");
        } else {
            view.afficherErreur("Il y a déjà un membre qui s'appelle " + m.getNom() + " dans ce groupe.");
        }
    }

    // methode n°8 : retire un membre d'un groupe après confirmation
    public void retirerMembre(Usager usager) {
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        if (g.getNbMembres() == 0) {
            view.afficherMessage("Ce groupe n'a aucun membre.");
            return;
        }
        Membre m = view.choisirMembre(g);
        if (view.lireOuiNon("Retirer " + m.getNom() + " du groupe « " + g.getNomGroupe() + " » ?")) {
            g.supprimerMembre(m);
            sauvegarderGroupes();
            view.afficherMessage(m.getNom() + " a été retiré(e) du groupe.");
        }
    }

    // methode n°9 : fiche des forfaits de la station, accessible même sans compte
    public void afficherInfosForfaits() {
        InfosForfaits infos = new InfosForfaits();
        try {
            infos.charger(InfosForfaits.NOM_FICHIER);
            view.afficherInfosForfaits(infos.getInfos());
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // outil n°5 : ajoute le prix à la catégorie de chaque membre quand on le connaît
    private void ajouterPrix(java.util.LinkedHashMap<Membre, String> liste) {
        InfosForfaits infos = new InfosForfaits();
        try {
            infos.charger(InfosForfaits.NOM_FICHIER);
        } catch (ExceptionPersonnalisable e) {
            return; // sans fichier de prix on affiche seulement les catégories
        }
        for (java.util.Map.Entry<Membre, String> e : liste.entrySet()) {
            String prix = infos.prixCourt(e.getValue());
            if (prix != null) {
                e.setValue(e.getValue() + " (" + prix + ")");
            }
        }
    }

    // outil n°6 : écrit tous les groupes dans les fichiers après chaque changement
    private void sauvegarderGroupes() {
        try {
            new model.groupes.FichiersGroupes(model.groupes.FichiersGroupes.FICHIER_GROUPES,
                    model.groupes.FichiersGroupes.FICHIER_MEMBRES).sauvegarder(auth.getProfils().values());
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur("Groupes non enregistrés : " + e.getMessage());
        }
    }
}
