package model.groupes;

import exceptions.ExceptionPersonnalisable;
import model.map.Arc;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.Sommet;

import java.util.*;

/**
 * Cette classe permet de rechercher un point de rendez-vous accessible à tous
 * les membres d'un groupe en tenant compte de leur position,
 * de leur niveau et de leur temps de trajet.
 *
 * Méthode (cf. livrable 2, partie E) : un Dijkstra par membre, chacun sur les pistes adaptées
 * à son niveau. On garde le point où le membre qui arrive en dernier arrive le plus tôt
 * (« centre » du graphe). En cas d'égalité, on départage avec la somme des distances.
 * Complexité : O(k (S + A) log S) pour k membres.
 *
 * Poids d'un arc : sa durée si elle est connue, sinon sa distance, sinon 1
 * (les distances d'Aussois ne sont pas encore renseignées : on compte alors les segments).
 * Il y a des attributs, un constructeur, 3 getters, 2 méthodes et 5 outils privés.
 */
public class PointRendezVous {

    // ATTRIBUTS
    private Plan plan;
    private Groupe groupe;
    private Sommet point;                          // dernier point trouvé (null si aucun)
    private HashMap<Membre, Double> distanceParMembre; // distance de chaque membre vers ce point

    // CONSTRUCTEUR
    public PointRendezVous(Plan plan, Groupe groupe) {
        this.plan = plan;
        this.groupe = groupe;
        this.point = null;
        this.distanceParMembre = new HashMap<Membre, Double>();
    }

    // GETTER n°1
    public Sommet getPoint() {
        return point;
    }
    // GETTER n°2
    public HashMap<Membre, Double> getDistanceParMembre() {
        return distanceParMembre;
    }
    // GETTER n°3 : distance du membre qui arrive en dernier (0 si aucun point)
    public double getDistanceMax() {
        double max = 0;
        for (double d : distanceParMembre.values()) {
            if (d > max) {
                max = d;
            }
        }
        return max;
    }

    // METHODE n°1 : point de rendez-vous n'importe où sur le domaine
    public Sommet rechercherPoint(HashMap<Membre, String> positions) {
        return rechercherPoint(positions, null);
    }

    // METHODE n°2 : point de rendez-vous, éventuellement à une infrastructure d'un type donné
    // (ex : "Restauration", "Salle Hors-sac"). typeInfrastructure = null pour n'importe quel point.
    // positions.get(membre) = identifiant du sommet où se trouve le membre (ex : "S05").
    // Renvoie null si aucun point n'est accessible à tous les membres.
    public Sommet rechercherPoint(HashMap<Membre, String> positions, String typeInfrastructure) {
        point = null;
        distanceParMembre = new HashMap<Membre, Double>();

        // Vérifications
        if (plan == null || plan.getPlanAussois() == null) {
            throw new ExceptionPersonnalisable("Aucun domaine chargé.");
        }
        if (groupe == null || groupe.getMembres().isEmpty()) {
            throw new ExceptionPersonnalisable("Le groupe ne contient aucun membre.");
        }

        // 1) Un Dijkstra par membre, depuis sa position
        // distances.get(membre).get(idSommet) = plus courte distance du membre vers ce sommet
        HashMap<Membre, HashMap<String, Double>> distances = new HashMap<Membre, HashMap<String, Double>>();
        for (Membre m : groupe.getMembres()) {
            Sommet depart = trouverPosition(m, positions);
            distances.put(m, dijkstra(depart, m));
        }

        // 2) On cherche le point où le dernier arrivé arrive le plus tôt
        double meilleurMax = Double.MAX_VALUE;
        double meilleureSomme = Double.MAX_VALUE;
        TreeMap<String, Sommet> sommetsTries = new TreeMap<String, Sommet>(plan.getPlanAussois()); // ordre des id

        for (Sommet s : sommetsTries.values()) {
            if (!estDuBonType(s, typeInfrastructure)) {
                continue;
            }
            double max = 0;     // distance du membre qui arrive en dernier en s
            double somme = 0;   // somme des distances de tous les membres
            boolean accessibleATous = true;
            for (Membre m : groupe.getMembres()) {
                double d = distances.get(m).get(s.getId());
                if (d == Double.MAX_VALUE) {   // ce membre ne peut pas atteindre s
                    accessibleATous = false;
                    break;
                }
                if (d > max) {
                    max = d;
                }
                somme += d;
            }
            if (!accessibleATous) {
                continue;
            }
            if (max < meilleurMax || (max == meilleurMax && somme < meilleureSomme)) {
                meilleurMax = max;
                meilleureSomme = somme;
                point = s;
            }
        }

        // 3) On garde la distance de chaque membre vers le point choisi (pour l'affichage)
        if (point != null) {
            for (Membre m : groupe.getMembres()) {
                distanceParMembre.put(m, distances.get(m).get(point.getId()));
            }
        }
        return point;
    }

    // Outil n°1 : Dijkstra depuis depart, sur les arcs ouverts adaptés au niveau du membre (cf. activité 10)
    // retour : dp.get(idSommet) = plus courte distance depuis depart (Double.MAX_VALUE si inaccessible)
    private HashMap<String, Double> dijkstra(Sommet depart, Membre membre) {
        HashMap<String, Double> dp = new HashMap<String, Double>();       // distance provisoire
        HashMap<String, Boolean> marque = new HashMap<String, Boolean>(); // true quand la distance est définitive
        for (Sommet s : plan.getPlanAussois().values()) {
            dp.put(s.getId(), Double.MAX_VALUE);   // distance infinie pour tous les sommets
            marque.put(s.getId(), false);
        }
        dp.put(depart.getId(), 0.0);

        PriorityQueue<ElementFile> file = new PriorityQueue<ElementFile>();
        file.add(new ElementFile(depart, 0.0));

        while (!file.isEmpty()) {
            Sommet smin = file.poll().getSommet();     // sommet de plus petite distance provisoire
            if (marque.get(smin.getId())) continue;    // élément périmé : sommet déjà marqué
            marque.put(smin.getId(), true);            // sa distance est définitive

            for (Arc a : smin.getArcsSortants()) {
                if (!estPraticable(a, membre)) continue;   // arc fermé ou trop difficile pour ce membre
                Sommet s = a.getArrivee();
                if (marque.get(s.getId())) continue;
                double nouvelleDp = dp.get(smin.getId()) + poids(a);
                if (nouvelleDp < dp.get(s.getId())) {
                    dp.put(s.getId(), nouvelleDp);     // mise à jour de la distance provisoire
                    file.add(new ElementFile(s, nouvelleDp));
                }
            }
        }
        return dp;
    }

    // Outil n°2 : sommet où se trouve le membre (exception si la position est absente ou inconnue)
    private Sommet trouverPosition(Membre m, HashMap<Membre, String> positions) {
        if (positions == null || positions.get(m) == null) {
            throw new ExceptionPersonnalisable("Position non renseignée pour " + m.getNom() + ".");
        }
        String idPosition = positions.get(m).trim().toUpperCase();
        Sommet depart = plan.getSommet(idPosition);
        if (depart == null) {
            throw new ExceptionPersonnalisable("Position inconnue pour " + m.getNom() + " : " + idPosition);
        }
        return depart;
    }

    // Outil n°3 : un arc est praticable s'il est ouvert et, pour une piste, adapté au niveau du membre
    private boolean estPraticable(Arc a, Membre membre) {
        if (!a.isEtat()) {
            return false;
        }
        if (a instanceof SegmentPiste) {
            SegmentPiste piste = (SegmentPiste) a;   // downcasting
            return membre.peutEmprunter(piste.getDifficulte());
        }
        return true;   // une remontée ouverte est praticable par tous
    }

    // Outil n°4 : poids d'un arc (durée, sinon distance, sinon 1 segment)
    private double poids(Arc a) {
        if (!Double.isNaN(a.getDuree()) && a.getDuree() > 0) {
            return a.getDuree();
        }
        if (!Double.isNaN(a.getDistance()) && a.getDistance() > 0) {
            return a.getDistance();
        }
        return 1;
    }

    // Outil n°5 : vrai si s convient comme lieu de rendez-vous
    private boolean estDuBonType(Sommet s, String typeInfrastructure) {
        if (typeInfrastructure == null || typeInfrastructure.isBlank()) {
            return true;   // pas de contrainte : n'importe quel point
        }
        if (!(s instanceof Infrastructure)) {
            return false;
        }
        Infrastructure infra = (Infrastructure) s;   // downcasting
        return infra.getType().equalsIgnoreCase(typeInfrastructure.trim());
    }
}
