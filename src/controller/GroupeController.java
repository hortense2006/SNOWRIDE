package controller;

import model.groupes.Groupe;
import model.groupes.Membre;
import model.utilisateurs.Authentification;
import model.utilisateurs.Profil;
import model.utilisateurs.Usager;
import view.GroupeView;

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
                    supprimerGroupe(usager);
                    break;
                default:
                    retour = true;
                    break;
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
        Groupe g = new Groupe(UUID.randomUUID().toString(), view.saisirNomGroupe());
        usager.ajouterGroupe(g);
        view.afficherMessage("Groupe « " + g.getNomGroupe() + " » créé.");
    }

    // METHODE n°3
    /**
     * Ajoute un membre à un groupe choisi par l'usager.
     * @param usager usager connecté
     */
    public void ajouterMembre(Usager usager) {
        Groupe g = choisirGroupe(usager);
        if (g == null) return;
        // TODO : créer le Membre (nom, niveau, type de glisse, enfant) quand
        Membre m = new Membre(UUID.randomUUID().toString(), view.saisirNomMembre(),view.saisirNiveau(),view.saisirTypeGlisse());
        // la classe Membre aura un constructeur, puis appeler g.ajouterMembre(membre)
        g.ajouterMembre(m);
        view.afficherMessage("Ajout de membre : fonctionnalité pas encore disponible.");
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
        // TODO : demander la position de chaque membre (view.saisirPositionMembre),
        // appeler le calcul de PointRendezVous puis view.afficherPointRendezVous(point)
        view.afficherMessage("Point de rendez-vous : fonctionnalité pas encore disponible.");
    }

    // METHODE n°7
    /**
     * Cas d'utilisation « Gérer mes forfaits ».
     */
    public void gererForfaits() {
        boolean retour = false;
        while (!retour) {
            switch (view.afficherMenuForfaits()) {
                case 1:
                case 2:
                    // TODO : brancher sur GestionForfaits quand la classe sera écrite
                    view.afficherMessage("Gestion des forfaits : fonctionnalité pas encore disponible.");
                    break;
                default:
                    retour = true;
                    break;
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
}
