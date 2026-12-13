package view;

import model.groupes.Membre;
import model.map.Arc;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;

import java.util.List;
import java.util.Map;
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
        // consultation par thème, comme sur le plan d'une station
        int choix = afficherMenu("Consulter le domaine", new String[]{"Les pistes",
                "Les remontées mécaniques",
                "Les services (restaurants, sanitaires, salles hors-sac, accueil)",
                "Tous les points et liaisons (vue détaillée)"});
        switch (choix) {
            case 1: afficherPistes(plan); break;
            case 2: afficherRemontees(plan); break;
            case 3: afficherServices(plan); break;
            default: afficherPlanDetaille(plan); break;
        }
    }

    // ancienne liste complète, gardée comme vue détaillée
    private void afficherPlanDetaille(Plan plan) {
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
            // type de remontée pas toujours connu dans les fichiers
            if (r.getTypeRemontee() == null || r.getTypeRemontee().equalsIgnoreCase("INCONNU")) {
                return "Remontée " + r.getIdRemontee();
            }
            return r.getTypeRemontee() + " " + r.getIdRemontee();
        }
        return "Liaison";
    }

    // liste des pistes par couleur, avec filtre
    public void afficherPistes(Plan plan) {
        int filtre = afficherMenu("Quelles pistes ?", new String[]{"Toutes les pistes",
                "Seulement les pistes ouvertes", "Une couleur en particulier"});
        String couleur = null;
        if (filtre == 3) {
            couleur = Membre.NIVEAUX.get(afficherMenu("Couleur", new String[]{"Vertes", "Bleues", "Rouges", "Noires"}) - 1);
        }
        TreeMap<String, List<SegmentPiste>> pistes = plan.getPistes();
        int affichees = 0;
        for (String niveau : Membre.NIVEAUX) {
            if (couleur != null && !couleur.equals(niveau)) continue;
            boolean titre = false;
            for (Map.Entry<String, List<SegmentPiste>> e : pistes.entrySet()) {
                List<SegmentPiste> segs = e.getValue();
                if (!niveau.equalsIgnoreCase(segs.get(0).getDifficulte())) continue;
                if (filtre == 2 && !etat(segs).equals("ouverte")) continue;
                if (estLiaison(e.getKey())) continue; // petits accès aux services, listés à part
                if (!titre) {
                    afficherMessage("\n--- Pistes " + nomCouleur(niveau) + "s ---");
                    titre = true;
                }
                afficherMessage(String.format("  %-26s %4.1f km  %-21s %s", e.getKey(), longueur(segs) / 1000.0,
                        etat(segs), trajet(segs)));
                affichees++;
            }
        }
        // liaisons courtes vers les services, sur une seule ligne
        if (couleur == null) {
            StringBuilder liaisons = new StringBuilder();
            for (Map.Entry<String, List<SegmentPiste>> e : pistes.entrySet()) {
                if (estLiaison(e.getKey()) && (filtre != 2 || etat(e.getValue()).equals("ouverte"))) {
                    liaisons.append(liaisons.length() == 0 ? "" : ", ").append(e.getKey());
                }
            }
            if (liaisons.length() > 0) {
                afficherMessage("\n--- Liaisons vers les services ---\n  " + liaisons);
            }
        }
        if (affichees == 0) {
            afficherMessage("Aucune piste ne correspond.");
        } else {
            afficherMessage("\n" + affichees + " piste(s). Longueurs estimées.");
        }
    }

    // liste des remontées avec leur état
    public void afficherRemontees(Plan plan) {
        afficherMessage("\n===== Remontées mécaniques =====");
        for (Map.Entry<String, List<SegmentRemontee>> e : plan.getRemontees().entrySet()) {
            List<SegmentRemontee> segs = e.getValue();
            afficherMessage(String.format("  %-26s %-21s %s", e.getKey(), etat(segs), trajet(segs)));
        }
    }

    // services par type avec leur état
    public void afficherServices(Plan plan) {
        String typeCourant = "";
        for (Infrastructure i : plan.getInfrastructures()) {
            if (!i.getType().equals(typeCourant)) {
                typeCourant = i.getType();
                afficherMessage("\n--- " + typeCourant + " ---");
            }
            afficherMessage(String.format("  %-38s %4d m   %s", i.getNom(), (int) i.getAltitude(), i.isEtat() ? "ouvert" : "FERMÉ"));
        }
    }

    // une ligne courte pour choisir une piste ou une remontée dans une liste
    public static String libelle(String nom, List<? extends Arc> segs) {
        String texte = nom;
        if (segs.get(0) instanceof SegmentPiste) {
            texte += " (" + nomCouleur(((SegmentPiste) segs.get(0)).getDifficulte()) + ")";
        }
        return texte + "  [" + etat(segs) + "]";
    }

    // ouverte, fermée ou partiellement fermée selon ses segments
    public static String etat(List<? extends Arc> segs) {
        int ouverts = 0;
        for (Arc a : segs) {
            if (a.isEtat()) ouverts++;
        }
        if (ouverts == segs.size()) return "ouverte";
        if (ouverts == 0) return "FERMÉE";
        return "partiellement fermée";
    }

    // longueur totale en mètres
    public static double longueur(List<? extends Arc> segs) {
        double total = 0;
        for (Arc a : segs) {
            if (!Double.isNaN(a.getDistance())) total += a.getDistance();
        }
        return total;
    }

    // du point le plus haut au point le plus bas de la piste ou de la remontée
    private static String trajet(List<? extends Arc> segs) {
        Sommet haut = null;
        Sommet bas = null;
        for (Arc a : segs) {
            for (Sommet s : new Sommet[]{a.getDepart(), a.getArrivee()}) {
                if (Plan.estPointFictif(s)) continue;
                if (haut == null || s.getAltitude() > haut.getAltitude()) haut = s;
                if (bas == null || s.getAltitude() < bas.getAltitude()) bas = s;
            }
        }
        if (haut == null) return "";
        boolean monte = segs.get(0) instanceof SegmentRemontee;
        Sommet de = monte ? bas : haut;
        Sommet a = monte ? haut : bas;
        return de.getNom() + " (" + (int) de.getAltitude() + " m) -> " + a.getNom() + " (" + (int) a.getAltitude() + " m)";
    }

    // verte, bleue... en minuscules
    public static String nomCouleur(String niveau) {
        if (niveau == null) return "";
        switch (niveau.toUpperCase()) {
            case "VERTE": return "verte";
            case "BLEUE": return "bleue";
            case "ROUGE": return "rouge";
            case "NOIRE": return "noire";
            default: return niveau.toLowerCase();
        }
    }

    // outil : petites pistes d'accès aux services (ajoutées dans les données pour relier les points)
    private static boolean estLiaison(String nomPiste) {
        return Plan.estLiaison(nomPiste);
    }
}
