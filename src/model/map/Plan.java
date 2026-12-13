package model.map;

import exceptions.ExceptionPersonnalisable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
/** La classe Plan eprésente le graphe du domaine skiable.
 * Elle centralise les sommets et les arcs, leur chargement,
 * leur consultation et la modification de leur état.
 * Elle contient des attributs, un constructeur, 4 getters et deux méthodes :
 * une qui charge le plan, et l'autre qui s'occupe de l'ouverture/fermeture des pistes & remontées*/
public class Plan {

    // ATTRIBUTS
    private Map<String, Sommet> planAussois; //plan du domaine skiable
    private HashMap<String, Arc> arcs; // Arcs (segments de piste ou de remontées)
    final String NOM_FICHIER_ARCS = "src/fichiers_textes/arcs.txt";
    final String NOM_FICHIER_SOMMETS = "src/fichiers_textes/sommets.txt";
    private String fichierArcsCourant = NOM_FICHIER_ARCS; // sert à savoir où sauvegarder l'état

    // vitesses moyennes en mètres par minute, selon le niveau de la piste
    private static final double VITESSE_VERTE = 200;
    private static final double VITESSE_BLEUE = 250;
    private static final double VITESSE_ROUGE = 300;
    private static final double VITESSE_NOIRE = 330;
    private static final double VITESSE_REMONTEE = 150;

    //CONSTRUCTEUR
    public Plan() {
        this.planAussois = new HashMap<>();
        this.arcs = new HashMap<>();
    }

    // GETTER n°1
    public Map<String, Sommet> getPlanAussois() {
        return planAussois;
    }
    // GETTER n°2
    public HashMap<String, Arc> getArcs() {
        return arcs;
    }
    // GETTER n°3
    public Arc getArc(String idArc) {
        return arcs.get(idArc);
    }

    // GETTER n°4
    public Sommet getSommet(String idSommet) {
        return planAussois.get(idSommet);
    }
    // METHODE n°1 : Pour ouvrir/fermer une piste entière/une remontée, il faut fermer tout les segments avec le même id
    public void modifierEtatInfrastructure(String id, boolean etat){
        if (id == null || id.isBlank()) {
            throw new ExceptionPersonnalisable("aucun élément indiqué");
        }
        id = id.trim();
        // cas d'une infrastructure (restaurant, sanitaires...)
        Sommet s = getSommet(id);
        if (s instanceof Infrastructure) {
            Infrastructure infra = (Infrastructure) s;
            if (infra.isEtat() == etat) {
                throw new ExceptionPersonnalisable("l'infrastructure " + id + " est déjà dans cet état");
            }
            infra.setEtat(etat);
            return;
        }
        // cas d'une piste, d'une remontée ou d'un seul segment
        int trouves = 0;
        int changes = 0;
        for (Arc a : arcs.values()) {
            String nom = null;
            if (a instanceof SegmentPiste) {
                nom = ((SegmentPiste) a).getIdPiste();
            } else if (a instanceof SegmentRemontee) {
                nom = ((SegmentRemontee) a).getIdRemontee();
            }
            if (id.equalsIgnoreCase(a.getIdArc()) || id.equalsIgnoreCase(nom)) {
                trouves++;
                if (a.isEtat() != etat) {
                    a.setEtat(etat);
                    changes++;
                }
            }
        }
        if (trouves == 0) {
            throw new ExceptionPersonnalisable("aucun élément " + id + " dans le domaine");
        }
        if (changes == 0) {
            throw new ExceptionPersonnalisable(id + " est déjà dans cet état, rien n'a changé");
        }
    }

    // METHODE n°2 : Permet de lire un plan et de le charger dans les elements necessaires
    public void chargerPlan(String nomFichier) throws IOException {
        if(nomFichier.equals(NOM_FICHIER_SOMMETS)){
            this.planAussois = Sommet.chargerSommets(nomFichier);
        }
        else if(nomFichier.equals(NOM_FICHIER_ARCS)){
            this.arcs = Arc.chargerArcs(nomFichier,planAussois);
        }
    }

    // methode n°3 : charge un autre domaine à partir de ses deux fichiers
    public void chargerDomaine(String fichierSommets, String fichierArcs) throws IOException {
        Map<String, Sommet> nouveauxSommets = Sommet.chargerSommets(fichierSommets);
        HashMap<String, Arc> nouveauxArcs = Arc.chargerArcs(fichierArcs, nouveauxSommets);
        // on remplace seulement si les deux fichiers sont bien lus
        this.planAussois = nouveauxSommets;
        this.arcs = nouveauxArcs;
        this.fichierArcsCourant = fichierArcs;
        calculerDurees();
    }

    // methode n°4 : calcule la durée des arcs qui n'en ont pas (longueur divisée par une vitesse moyenne)
    public void calculerDurees() {
        for (Arc a : arcs.values()) {
            if (!Double.isNaN(a.getDuree()) && a.getDuree() > 0) {
                continue; // durée déjà donnée par le fichier
            }
            if (Double.isNaN(a.getDistance()) || a.getDistance() <= 0) {
                continue; // pas de longueur donc pas de durée possible
            }
            a.setDuree(a.getDistance() / vitesse(a));
        }
    }

    // getter n°5
    public String getFichierArcsCourant() {
        return fichierArcsCourant;
    }

    // outil : vitesse moyenne selon le type d'arc et le niveau
    private double vitesse(Arc a) {
        if (a instanceof SegmentPiste) {
            String niveau = ((SegmentPiste) a).getDifficulte();
            if (niveau == null) {
                return VITESSE_BLEUE;
            }
            switch (niveau.trim().toUpperCase()) {
                case "VERTE": return VITESSE_VERTE;
                case "ROUGE": return VITESSE_ROUGE;
                case "NOIRE": return VITESSE_NOIRE;
                default: return VITESSE_BLEUE;
            }
        }
        return VITESSE_REMONTEE;
    }

    // methode n°5 : vrai pour les points ajoutés seulement pour découper une piste
    public static boolean estPointFictif(Sommet s) {
        return s.getNom() != null && s.getNom().toLowerCase().contains("fictif");
    }

    // methode n°6 : points qu'un usager peut choisir, du plus haut au plus bas
    public List<Sommet> getPointsVisibles() {
        List<Sommet> points = new ArrayList<>();
        for (Sommet s : planAussois.values()) {
            if (!estPointFictif(s)) {
                points.add(s);
            }
        }
        points.sort(Comparator.comparingDouble(Sommet::getAltitude).reversed().thenComparing(Sommet::getNom));
        return points;
    }

    // methode n°7 : segments regroupés par piste, triés par nom
    public TreeMap<String, List<SegmentPiste>> getPistes() {
        TreeMap<String, List<SegmentPiste>> pistes = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Arc a : arcs.values()) {
            if (a instanceof SegmentPiste) {
                SegmentPiste p = (SegmentPiste) a;
                pistes.computeIfAbsent(p.getIdPiste(), k -> new ArrayList<>()).add(p);
            }
        }
        return pistes;
    }

    // methode n°8 : segments regroupés par remontée, triés par nom
    public TreeMap<String, List<SegmentRemontee>> getRemontees() {
        TreeMap<String, List<SegmentRemontee>> remontees = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Arc a : arcs.values()) {
            if (a instanceof SegmentRemontee) {
                SegmentRemontee r = (SegmentRemontee) a;
                remontees.computeIfAbsent(r.getIdRemontee(), k -> new ArrayList<>()).add(r);
            }
        }
        return remontees;
    }

    // methode n°9 : infrastructures (restaurants, sanitaires...) triées par type puis par nom
    public List<Infrastructure> getInfrastructures() {
        List<Infrastructure> infras = new ArrayList<>();
        for (Sommet s : planAussois.values()) {
            if (s instanceof Infrastructure) {
                infras.add((Infrastructure) s);
            }
        }
        infras.sort(Comparator.comparing(Infrastructure::getType).thenComparing(Sommet::getNom));
        return infras;
    }

    // methode n°10 : petites pistes d'accès aux services ajoutées dans les données (acces..., retour...)
    public static boolean estLiaison(String nomPiste) {
        if (nomPiste == null) return false;
        String n = nomPiste.toLowerCase();
        return n.startsWith("acces ") || n.startsWith("retour ");
    }
}
