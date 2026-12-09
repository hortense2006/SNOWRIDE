package view;

import model.map.Arc;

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
        return lireReelPositif("Distance maximale du parcours (m) :");
    }

    // METHODE n°5
    /** @return durée maximale du parcours en minutes */
    public double saisirDureeMax() {
        return lireReelPositif("Durée maximale du parcours (min) :");
    }

    // METHODE n°6
    /** @return nombre maximal de descentes */
    public int saisirNombreDescentesMax() {
        return lireEntier("Nombre maximal de descentes :", 1, 100);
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
        afficherMessage("Départ : " + chemin.get(0).getDepart().getNom());
        int etape = 1;
        for (Arc a : chemin) {
            afficherMessage(" " + etape + ". " + PlanView.decrireArc(a)
                    + " jusqu'à " + a.getArrivee().getNom());
            etape++;
        }
        afficherMessage("Arrivée : " + chemin.get(chemin.size() - 1).getArrivee().getNom());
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
            afficherMessage("Distance totale : " + (int) distance + " m | Durée estimée : " + (int) duree + " min");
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
}
