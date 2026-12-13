package controller;

import exceptions.ExceptionPersonnalisable;
import model.itineraire.Itineraire;
import model.itineraire.RechercheItineraire;
import model.itineraire.RechercheParcours;
import model.map.Plan;
import model.map.Sommet;
import model.map.Arc;
import model.groupes.Groupe;
import model.utilisateurs.Authentification;
import model.utilisateurs.Profil;
import model.utilisateurs.Usager;
import view.ItineraireView;

import java.util.List;

/**
 * Contrôleur des recherches : itinéraire entre deux points, parcours de glisse
 * et infrastructure la plus proche.
 * Il lit les critères dans l'ItineraireView, lance les algorithmes du modèle
 * (RechercheItineraire, RechercheParcours, Itineraire) et renvoie le résultat à la vue.
 */
public class ItineraireController {

    // ATTRIBUTS
    private final Plan plan;
    private final Authentification auth;
    private final ItineraireView view;
    private RechercheItineraire rechercheItineraire;
    private RechercheParcours rechercheParcours;
    // niveau demandé quand l'usager n'en a pas, gardé pour la session en cours
    private String niveauSession;
    private Profil profilSession;

    // CONSTRUCTEUR
    /**
     * @param plan plan du domaine chargé
     * @param auth session active, pour récupérer le niveau et le type de glisse de l'usager
     * @param view vue des recherches
     */
    public ItineraireController(Plan plan, Authentification auth, ItineraireView view) {
        this.plan = plan;
        this.auth = auth;
        this.view = view;
    }

    // METHODE n°1
    /**
     * Lance la recherche d'itinéraire dans le modèle (méthode commune usager seul / groupe).
     * @param depart point de départ
     * @param arrivee point d'arrivée
     * @param niveau niveau de l'usager
     * @param typeGlisse type de glisse de l'usager
     * @param g groupe concerné, ou null pour un usager seul
     * @return liste ordonnée des arcs, vide si aucun chemin
     */
 

    public List<Arc> rechercherItineraire(Sommet depart, Sommet arrivee, String niveau, String typeGlisse, Groupe g) {
        this.rechercheItineraire = new RechercheItineraire(plan, depart, arrivee, niveau, typeGlisse);
        return rechercheItineraire.rechercherItineraire(g);
    }

    // METHODE n°2
    /**
     * Cas d'utilisation « Rechercher un itinéraire » pour l'usager connecté :
     * saisie du départ et de l'arrivée, recherche, puis affichage.
     */
    public void rechercherItineraire() {
        rechercherItineraire(null);
    }

    // METHODE n°3
    /**
     * Cas d'utilisation « Rechercher un itinéraire » pour un groupe
     * (appelé aussi par GroupeController).
     * @param g groupe concerné, ou null pour l'usager seul
     */
    public void rechercherItineraire(Groupe g) {
        Sommet depart = choisirPoint("Point de départ");
        Sommet arrivee = choisirPoint("Point d'arrivée");
        if (depart.equals(arrivee)) {
            view.afficherMessage("Vous êtes déjà à " + depart.getNom() + ".");
            return;
        }

        // pour un groupe, c'est le niveau du membre le moins à l'aise qui compte
        String niveau = (g != null && g.getNiveauMinimal() != null) ? g.getNiveauMinimal() : getNiveau();
        String typeGlisse = getTypeGlisse();
        try {
            List<Arc> chemin = rechercherItineraire(depart, arrivee,
                    niveau, typeGlisse, g);
            if (chemin.isEmpty()) {
                view.afficherAucunChemin(expliquerEchec(depart, arrivee, g == null ? niveau : g.getNiveauMinimal(), typeGlisse));
                return;
            }
            view.afficherItineraire(chemin,
                    rechercheItineraire.calculerDistance(),
                    rechercheItineraire.calculerDuree());
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // METHODE n°4
    /**
     * Cas d'utilisation « Rechercher un parcours » : saisie des critères
     * (distance, durée, nombre de descentes, retour au départ), recherche, affichage.
     */
    public void rechercherParcours() {
        Sommet depart = choisirPoint("Point de départ du parcours");
        double distanceMax = view.saisirDistanceMax();
        double dureeMax = view.saisirDureeMax();
        int nbDescentesMax = view.saisirNombreDescentesMax();
        boolean retourDepart = view.saisirRetourDepart();

        String niveau = getNiveau();
        String typeGlisse = getTypeGlisse();
        try {
            this.rechercheParcours = new RechercheParcours(plan, depart, distanceMax, dureeMax,
                    nbDescentesMax, retourDepart,
                    niveau, typeGlisse);

            List<Arc> parcours;
            if (retourDepart) {
                parcours = rechercheParcours.rechercherParcoursAvecRetour();
            } else {
                parcours = rechercheParcours.rechercherParcoursSansRetour();
            }

            if (parcours.isEmpty()) {
                view.afficherAucunChemin("aucun parcours ne respecte ces limites depuis " + depart.getNom()
                        + (retourDepart ? " avec retour au départ" : "") + ". Essayez d'augmenter la durée ou la distance.");
                return;
            }
            view.afficherItineraire(parcours, rechercheParcours.calculerDistance(), calculerDuree(parcours));
            view.afficherResumeParcours(rechercheParcours.getNombreDescentes(), rechercheParcours.calculerDistance(), calculerDuree(parcours));
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // METHODE n°5
    /**
     * Cas d'utilisation « Rechercher une infrastructure » : trouve le chemin
     * vers l'infrastructure du type demandé la plus proche.
     */
    public void rechercherInfrastructure() {
        Sommet depart = choisirPoint("Où êtes-vous ?");
        String type = view.saisirTypeInfrastructure();
        if (depart instanceof model.map.Infrastructure && ((model.map.Infrastructure) depart).getType().equalsIgnoreCase(type)
                && ((model.map.Infrastructure) depart).isEtat()) {
            view.afficherMessage("Vous y êtes déjà : " + depart.getNom() + ".");
            return;
        }

        String niveau = getNiveau();
        String typeGlisse = getTypeGlisse();
        try {
            Itineraire recherche = new Itineraire(plan, depart,
                    niveau, typeGlisse);
            List<Arc> chemin = recherche.rechercherInfrastructure(type);
            if (chemin.isEmpty()) {
                view.afficherAucunChemin("aucune infrastructure « " + type + " » accessible depuis ce point.");
                return;
            }
            view.afficherItineraire(chemin, recherche.calculerDistance(chemin), calculerDuree(chemin));
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // Outil n°1 : convertit un identifiant saisi en sommet, ou affiche une erreur
    private Sommet demanderSommet(String idSommet) {
        Sommet s = plan.getSommet(idSommet);
        if (s == null) {
            view.afficherErreur("Le point « " + idSommet + " » n'existe pas dans le domaine.");
        }
        return s;
    }

    // Outil n°2 : renvoie l'usager connecté, ou null si le profil actif n'est pas un Usager
    private Usager getUsagerConnecte() {
        Profil p = auth.getProfilActif();
        if (p instanceof Usager) {
            return (Usager) p; // transtypage (downcasting) du Profil en Usager
        }
        return null;
    }

    // Outil n°3 : niveau de l'usager connecté, ou null s'il n'y en a pas
    private String getNiveau() {
        Usager usager = getUsagerConnecte();
        if (usager != null && usager.getNiveau() != null) {
            return usager.getNiveau();
        }
        // pas de niveau connu : on le demande une fois par session
        if (niveauSession == null || profilSession != auth.getProfilActif()) {
            niveauSession = view.saisirNiveauRecherche();
            profilSession = auth.getProfilActif();
            if (usager != null && view.lireOuiNon("Enregistrer ce niveau dans votre profil ?")) {
                usager.setNiveau(niveauSession);
                try {
                    auth.sauvegarderProfils();
                } catch (ExceptionPersonnalisable e) {
                    view.afficherErreur(e.getMessage());
                }
            }
        }
        return niveauSession;
    }

    // Outil n°4 : type de glisse de l'usager connecté, ou null s'il n'y en a pas
    private String getTypeGlisse() {
        Usager usager = getUsagerConnecte();
        if (usager == null) {
            return null;
        }
        return usager.getTypeGlisse();
    }

    // Outil n°5 : durée totale d'un chemin
    private double calculerDuree(List<Arc> chemin) {
        double duree = 0.0;
        for (Arc a : chemin) {
            duree += a.getDuree();
        }
        return duree;
    }

    // accès au plan pour les autres contrôleurs (point de rendez vous)
    public Plan getPlan() {
        return plan;
    }

    // outil : choix d'un point dans la liste des points du domaine
    private Sommet choisirPoint(String titre) {
        return view.choisirPoint(titre, plan.getPointsVisibles());
    }

    // outil : explique pourquoi aucun itinéraire n'a été trouvé
    private String expliquerEchec(Sommet depart, Sommet arrivee, String niveau, String typeGlisse) {
        // existe t il un chemin pour un skieur de tous niveaux
        RechercheItineraire tousNiveaux = new RechercheItineraire(plan, depart, arrivee, "NOIRE", typeGlisse);
        if (!tousNiveaux.rechercherItineraire(null).isEmpty()) {
            return "le seul chemin passe par des pistes trop difficiles pour le niveau choisi (" + niveau + ").";
        }
        // existe t il un chemin si tout était ouvert
        RechercheItineraire sansFermeture = new RechercheItineraire(plan, depart, arrivee, "NOIRE", typeGlisse);
        sansFermeture.setIgnorerFermetures(true);
        if (!sansFermeture.rechercherItineraire(null).isEmpty()) {
            return "des pistes ou remontées fermées coupent le chemin en ce moment.";
        }
        return "on ne peut pas aller de " + depart.getNom() + " à " + arrivee.getNom() + " sur le domaine (sens des pistes et remontées).";
    }
}
