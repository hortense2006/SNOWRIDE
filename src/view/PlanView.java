package view;

import model.map.Arc;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;

import java.util.Scanner;
import java.util.TreeMap;

/**
 * Vue d'affichage du domaine skiable : sommets et arcs (pistes et remontées).
 * Elle lit le Plan sans jamais le modifier.
 */
public class PlanView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public PlanView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Affiche tout le domaine : la liste des points puis la liste des liaisons.
     * @param plan plan du domaine chargé
     */
    public void afficherPlan(Plan plan) {
        if (plan == null || plan.getPlanAussois() == null || plan.getPlanAussois().isEmpty()) {
            afficherErreur("Aucun domaine n'est chargé.");
            return;
        }
        afficherMessage("\n===== Points du domaine =====");
        // Une TreeMap trie automatiquement les points par identifiant (S01, S02, ...)
        TreeMap<String, Sommet> sommetsTries = new TreeMap<String, Sommet>(plan.getPlanAussois());
        for (Sommet s : sommetsTries.values()) {
            afficherSommet(s);
        }

        afficherMessage("\n===== Pistes et remontées =====");
        if (plan.getArcs() == null || plan.getArcs().isEmpty()) {
            afficherMessage("Aucune liaison chargée.");
            return;
        }
        TreeMap<String, Arc> arcsTries = new TreeMap<String, Arc>(plan.getArcs());
        for (Arc a : arcsTries.values()) {
            afficherArc(a);
        }
    }

    // METHODE n°2
    /**
     * Affiche un point du domaine sur une ligne.
     * @param s sommet à afficher
     */
    public void afficherSommet(Sommet s) {
        afficherMessage(" " + s.getId() + " : " + s.getNom() + " (" + (int) s.getAltitude() + " m)");
    }

    // METHODE n°3
    /**
     * Affiche une liaison sur une ligne, avec son type et son état.
     * @param a arc à afficher
     */
    public void afficherArc(Arc a) {
        String etat;
        if (a.isEtat()) {
            etat = " [ouvert]";
        } else {
            etat = " [FERMÉ]";
        }
        afficherMessage(" " + a.getIdArc() + " : " + decrireArc(a)
                + " (" + a.getDepart().getNom() + " -> " + a.getArrivee().getNom() + ")" + etat);
    }

    // METHODE n°4
    /**
     * Construit une description courte d'un arc selon son type.
     * Utilisée aussi par ItineraireView.
     * @param a arc à décrire
     * @return description lisible
     */
    public static String decrireArc(Arc a) {
        if (a instanceof SegmentPiste) {
            SegmentPiste p = (SegmentPiste) a;
            return "Piste " + p.getIdPiste() + " (" + p.getDifficulte() + ")";
        }
        if (a instanceof SegmentRemontee) {
            SegmentRemontee r = (SegmentRemontee) a;
            return r.getTypeRemontee() + " " + r.getIdRemontee();
        }
        return "Liaison";
    }
}
