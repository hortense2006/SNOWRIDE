package model.itineraire;
import exceptions.ExceptionPersonnalisable;
import model.map.Arc;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.Sommet;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Cette classe permet de rechercher un parcours de glisse selon les contraintes
 * et les préférences de l'usager ou du groupe,
 * avec ou sans retour au point de départ.
 * On va prendre en compte le type de piste, et le type de glisse (snowboard, ski, luge...)
 */
public class RechercheParcours extends Itineraire{
    // ATTRIBUTS
    private List<Arc> parcours;
    private double distanceMax;
    private double dureeMax;
    private int nombreDescentesMax;
    private boolean retourDepart;
    private int nbDescentes;


    // CONSTRUCTEUR
    public RechercheParcours(Plan plan,Sommet depart,double distanceMax,double dureeMax,int nombreDescentesMax, boolean retourDepart, String niveau, String typeGlisse) {
        super(plan,depart,niveau,typeGlisse);
        this.distanceMax = distanceMax;
        this.dureeMax = dureeMax;
        this.nombreDescentesMax = nombreDescentesMax;
        this.retourDepart = retourDepart;
        this.parcours = new ArrayList<>();
    }
    // GETTER n°1
     public List<Arc> getParcours() {
        return parcours;
     }
     // METHODE n°1
    public int compterDescentes(){
        nbDescentes = 0;

        for (Arc a : parcours)
        {
            if (a instanceof SegmentPiste)
            {
                nbDescentes += 1;
            }
        }
        return nbDescentes  ;
    }
    // METHODE n°2
    public List<Arc> rechercherParcoursAvecRetour(){
        this.parcours = explorer(true);
        return this.parcours;
    }
    // METHODE n°3
    public List<Arc> rechercherParcoursSansRetour(){
        this.parcours = explorer(false);
        return this.parcours;
    }
    // METHODE n°4
    public double calculerDistance(){
        return super.calculerDistance(parcours);
    }


    // methode n°5
    public double calculerDuree(){
        double duree = 0.0;
        for (Arc a : parcours) {
            duree += poids(a);
        }
        return duree;
    }

    // limite de sécurité pour que la recherche ne dure pas trop longtemps
    private static final int ETAPES_MAX = 2_000_000;

    // variables de travail de la recherche
    private List<Arc> meilleur;
    private int meilleurNbDescentes;
    private double meilleureDuree;
    private int etapes;
    private boolean avecRetour;

    // outil n°1 : lance un parcours en profondeur avec retour arrière (backtracking)
    // on garde le parcours qui a le plus de descentes, et à égalité le plus court en temps
    private List<Arc> explorer(boolean retour) {
        Sommet depart = getDepart();
        if (depart == null) {
            throw new ExceptionPersonnalisable("point de départ inconnu");
        }
        this.avecRetour = retour;
        this.meilleur = new ArrayList<>();
        this.meilleurNbDescentes = 0;
        this.meilleureDuree = Double.MAX_VALUE;
        this.etapes = 0;
        profondeur(depart, new ArrayList<>(), new HashSet<>(), 0, 0.0, 0.0);
        return new ArrayList<>(meilleur);
    }

    // outil n°2 : une étape du parcours en profondeur
    // une piste ne peut être prise qu'une fois, une remontée peut être reprise
    private void profondeur(Sommet courant, List<Arc> chemin, Set<String> pistesPrises,
                            int descentes, double duree, double distance) {
        etapes++;
        if (etapes > ETAPES_MAX) {
            return;
        }
        // le chemin actuel est il une solution meilleure que la précédente
        boolean finOk = !avecRetour || courant.equals(getDepart());
        if (finOk && descentes > 0) {
            if (descentes > meilleurNbDescentes || (descentes == meilleurNbDescentes && duree < meilleureDuree)) {
                meilleurNbDescentes = descentes;
                meilleureDuree = duree;
                meilleur = new ArrayList<>(chemin);
            }
        }
        for (Arc a : courant.getArcsSortants()) {
            if (!arcAutorise(a)) {
                continue; // arc fermé ou pas adapté au niveau
            }
            boolean estPiste = a instanceof SegmentPiste;
            if (estPiste && pistesPrises.contains(a.getIdArc())) {
                continue;
            }
            // une nouvelle descente commence à chaque nouvelle piste (les segments a et b d'une même piste comptent pour une)
            // les petites liaisons vers les services ne comptent pas comme des descentes
            boolean debutDescente = estPiste && !model.map.Plan.estLiaison(((SegmentPiste) a).getIdPiste())
                    && (chemin.isEmpty() || !memePiste(chemin.get(chemin.size() - 1), a));
            int nouvellesDescentes = descentes + (debutDescente ? 1 : 0);
            double nouvelleDuree = duree + poids(a);
            double nouvelleDistance = distance + longueur(a);
            // on respecte les limites demandées (0 veut dire pas de limite)
            if (dureeMax > 0 && nouvelleDuree > dureeMax) continue;
            if (distanceMax > 0 && nouvelleDistance > distanceMax) continue;
            if (nombreDescentesMax > 0 && nouvellesDescentes > nombreDescentesMax) continue;
            // sans aucune limite, on borne quand même la taille du parcours
            if (dureeMax <= 0 && distanceMax <= 0 && nombreDescentesMax <= 0 && chemin.size() >= 40) continue;

            chemin.add(a);
            if (estPiste) pistesPrises.add(a.getIdArc());
            profondeur(a.getArrivee(), chemin, pistesPrises, nouvellesDescentes, nouvelleDuree, nouvelleDistance);
            // retour arrière
            chemin.remove(chemin.size() - 1);
            if (estPiste) pistesPrises.remove(a.getIdArc());
        }
    }

    // outil n°3 : durée d'un arc en minutes (si elle est inconnue on compte 1)
    private double poids(Arc a) {
        if (!Double.isNaN(a.getDuree()) && a.getDuree() > 0) {
            return a.getDuree();
        }
        return 1;
    }

    // outil n°4 : longueur d'un arc en mètres (0 si inconnue)
    private double longueur(Arc a) {
        if (!Double.isNaN(a.getDistance()) && a.getDistance() > 0) {
            return a.getDistance();
        }
        return 0;
    }

    // outil n°5 : vrai si les deux arcs sont des segments de la même piste
    private boolean memePiste(Arc precedent, Arc suivant) {
        if (!(precedent instanceof SegmentPiste) || !(suivant instanceof SegmentPiste)) {
            return false;
        }
        String p1 = ((SegmentPiste) precedent).getIdPiste();
        String p2 = ((SegmentPiste) suivant).getIdPiste();
        return p1 != null && p1.equalsIgnoreCase(p2);
    }

    // nombre de descentes du parcours trouvé (une piste = une descente)
    public int getNombreDescentes() {
        return meilleur == null ? 0 : meilleurNbDescentes;
    }
}
