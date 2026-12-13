package view;

import model.map.Arc;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Vue de la recherche d'itinéraires, de parcours et d'infrastructures :
 * saisie des points et des critères, puis affichage du résultat.
 */
public class ItineraireView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public ItineraireView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Demande l'identifiant du point de départ (ex : S01).
     * @return identifiant saisi
     */
    public String saisirDepart() {
        return lireTexte("Identifiant du point de départ (ex : S01) :").toUpperCase();
    }

    // METHODE n°2
    /**
     * Demande l'identifiant du point d'arrivée.
     * @return identifiant saisi
     */
    public String saisirArrivee() {
        return lireTexte("Identifiant du point d'arrivée (ex : S15) :").toUpperCase();
    }

    // METHODE n°3
    /**
     * Demande le type d'infrastructure recherchée.
     * @return type saisi (Sanitaire, Salle Hors-sac, Restauration, Accueil)
     */
    public String saisirTypeInfrastructure() {
        int choix = afficherMenu("Type d'infrastructure", new String[]{"Sanitaire", "Salle Hors-sac", "Restauration", "Accueil"});
        switch (choix) {
            case 1: return "Sanitaire";
            case 2: return "Salle Hors-sac";
            case 3: return "Restauration";
            default: return "Accueil";
        }
    }

    // METHODE n°4
    /** @return distance maximale du parcours en mètres */
    public double saisirDistanceMax() {
        return lireReelPositif("Distance maximale du parcours en mètres (0 = pas de limite) :");
    }

    // METHODE n°5
    /** @return durée maximale du parcours en minutes */
    public double saisirDureeMax() {
        return lireReelPositif("Durée maximale du parcours en minutes (0 = pas de limite) :");
    }

    // METHODE n°6
    /** @return nombre maximal de descentes */
    public int saisirNombreDescentesMax() {
        return lireEntier("Nombre maximal de descentes (0 = pas de limite) :", 0, 100);
    }

    // METHODE n°7
    /** @return true si l'usager veut revenir à son point de départ */
    public boolean saisirRetourDepart() {
        return lireOuiNon("Souhaitez-vous revenir au point de départ ?");
    }

    // METHODE n°8
    /**
     * Affiche un itinéraire étape par étape (signature utilisée par le Main).
     * @param chemin liste ordonnée des arcs empruntés
     */
    public void afficherItineraire(List<Arc> chemin) {
        if (chemin == null || chemin.isEmpty()) {
            afficherAucunChemin("Aucun chemin praticable avec ces critères (fermeture, niveau ou point isolé).");
            return;
        }
        afficherMessage("\n===== Itinéraire proposé =====");
        Sommet depart = chemin.get(0).getDepart();
        afficherMessage("Départ : " + depart.getNom() + " (" + (int) depart.getAltitude() + " m)");
        // les segments a et b d'une même piste sont regroupés en une seule étape
        int etape = 1;
        for (List<Arc> groupe : regrouper(chemin)) {
            Arc premier = groupe.get(0);
            Sommet fin = groupe.get(groupe.size() - 1).getArrivee();
            double minutes = 0;
            for (Arc a : groupe) {
                if (!Double.isNaN(a.getDuree())) minutes += a.getDuree();
            }
            String action;
            if (premier instanceof SegmentRemontee) {
                action = "Prendre la remontée " + ((SegmentRemontee) premier).getIdRemontee();
            } else if (premier instanceof SegmentPiste) {
                SegmentPiste p = (SegmentPiste) premier;
                action = "Descendre la piste " + p.getIdPiste() + " (" + PlanView.nomCouleur(p.getDifficulte()) + ")";
            } else {
                action = PlanView.decrireArc(premier);
            }
            afficherMessage(String.format(" %2d. %-45s jusqu'à %s (%d m), environ %d min", etape, action,
                    fin.getNom(), (int) fin.getAltitude(), Math.max(1, Math.round(minutes))));
            etape++;
        }
        Sommet arrivee = chemin.get(chemin.size() - 1).getArrivee();
        afficherMessage("Arrivée : " + arrivee.getNom() + " (" + (int) arrivee.getAltitude() + " m)");
    }

    // outil : regroupe les segments consécutifs d'une même piste ou remontée
    private List<List<Arc>> regrouper(List<Arc> chemin) {
        List<List<Arc>> groupes = new ArrayList<>();
        for (Arc a : chemin) {
            if (!groupes.isEmpty() && memeElement(groupes.get(groupes.size() - 1).get(0), a)) {
                groupes.get(groupes.size() - 1).add(a);
            } else {
                List<Arc> nouveau = new ArrayList<>();
                nouveau.add(a);
                groupes.add(nouveau);
            }
        }
        return groupes;
    }

    // outil : vrai si les deux arcs appartiennent à la même piste ou à la même remontée
    private boolean memeElement(Arc a, Arc b) {
        if (a instanceof SegmentPiste && b instanceof SegmentPiste) {
            return ((SegmentPiste) a).getIdPiste().equalsIgnoreCase(((SegmentPiste) b).getIdPiste());
        }
        if (a instanceof SegmentRemontee && b instanceof SegmentRemontee) {
            return ((SegmentRemontee) a).getIdRemontee().equalsIgnoreCase(((SegmentRemontee) b).getIdRemontee());
        }
        return false;
    }

    // METHODE n°9
    /**
     * Affiche un itinéraire avec sa distance et sa durée totales.
     * @param chemin liste ordonnée des arcs empruntés
     * @param distance distance totale en mètres
     * @param duree durée totale en minutes
     */
    public void afficherItineraire(List<Arc> chemin, double distance, double duree) {
        afficherItineraire(chemin);
        if (chemin != null && !chemin.isEmpty()) {
            afficherMessage("Distance totale : " + (int) distance + " m | Durée estimée : " + Math.round(duree) + " min");
        }
    }

    // METHODE n°10
    /**
     * Explique pourquoi aucun résultat n'a été trouvé.
     * @param raison cause lisible par l'usager
     */
    public void afficherAucunChemin(String raison) {
        afficherMessage("Aucun résultat : " + raison);
    }

    // niveau pour la recherche quand l'usager n'en a pas encore
    public String saisirNiveauRecherche() {
        int choix = afficherMenu("Pistes que vous acceptez", new String[]{"Vertes seulement (débutant)",
                "Jusqu'aux bleues", "Jusqu'aux rouges", "Toutes, noires comprises"});
        switch (choix) {
            case 1: return "VERTE";
            case 2: return "BLEUE";
            case 3: return "ROUGE";
            default: return "NOIRE";
        }
    }

    // résumé d'un parcours de glisse
    public void afficherResumeParcours(int descentes, double distance, double duree) {
        afficherMessage(descentes + " descente(s), " + (int) distance + " m, environ " + Math.round(duree) + " min.");
    }
}
