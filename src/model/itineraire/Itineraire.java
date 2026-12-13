package model.itineraire;

import exceptions.ExceptionPersonnalisable;
import model.groupes.Membre;
import model.map.Arc;
import model.map.SegmentPiste;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.Sommet;

import java.util.*;

public class Itineraire {
    // ATTRIBUTS
    private String niveau;
    private String typeGlisse;
    private Plan plan;
    private Sommet depart;
    private Sommet arrivee;
    private List<Arc> chemin;
    private boolean ignorerFermetures = false; // sert seulement à expliquer pourquoi aucun chemin n'existe
    // CONSTRUCTEUR n°1
    public Itineraire(Plan plan,Sommet depart,String niveau, String typeGlisse){
        this.niveau = niveau;
        this.typeGlisse = typeGlisse;
        this.plan = plan;
        this.depart = depart;
    }
    // CONSTRUCTEUR n°2
    public Itineraire(Sommet depart, Sommet arrivee, List<Arc> chemin){
        this.depart = depart;
        this.arrivee =  arrivee;
        this.chemin = chemin;
    }
    // GETTER n°1
    public List<Arc> getChemin() {
        return chemin;
    }
    // GETTER n°2
    public Sommet getDepart() {
        return depart;
    }
    // GETTER n°3
    public Sommet getArrivee() {return arrivee;}
    // SETTER n°1
    protected void setNiveau(String niveau) {
        this.niveau = niveau;
    }
    // SETTER n°2
    protected void setTypeGlisse(String typeGlisse) {
        this.typeGlisse = typeGlisse;
    }
    // METHODE n°1
    public Itineraire reconstituerChemin (Sommet depart, Sommet arrivee, Sommet ArriveeTrouvee, Map<Sommet, Arc> predecesseurs) { //méthode qui servira à l'affichage d'un chemin
        if (ArriveeTrouvee == null) {
            return new Itineraire(depart, arrivee, Collections.emptyList());
        }
        LinkedList<Arc> cheminInverse = new LinkedList<>(); //retrace le chemin à l'envers
        Sommet courant = ArriveeTrouvee;
        while (!courant.equals(depart)) { //si on a une information avant
            Arc arcEntrant = predecesseurs.get(courant);
            if(arcEntrant == null){
                return new Itineraire(depart, arrivee, Collections.emptyList());
            }
            cheminInverse.addFirst(arcEntrant);
            courant = arcEntrant.getDepart();
        }
        return new Itineraire(depart, arrivee, new ArrayList<>(cheminInverse)); //retourne pour l'affichage
    }
    // METHODE n°2
    public Itineraire dijkstra(Sommet depart, Sommet arrivee) {
        Map<Sommet, Double> distances = new HashMap<>();
        Map<Sommet, Arc> predecesseurs = new HashMap<>();
        PriorityQueue<Map.Entry<Sommet, Double>> file = new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Sommet s : plan.getPlanAussois().values()) { //initialisation des distance à l'infinie
            distances.put(s, Double.MAX_VALUE);
        }
        distances.put(depart, 0.0);
        file.add(Map.entry(depart, 0.0));
        Sommet arriveeTrouvee = null;

        while (!file.isEmpty()) {
            Map.Entry<Sommet, Double> courant = file.poll(); //position où on se trouve
            Sommet u = courant.getKey();
            if (courant.getValue() > distances.get(u)) {// si on trouve mieux alors on ignore
                continue;
            }
            if (u.equals(arrivee)) {
                arriveeTrouvee = u;
                break;
            }

            for (Arc a : u.getArcsSortants()) { // on explore les voisins par les arcs sortants
                if (!verifierContraintes(a)) {
                    continue;
                }
                    Sommet v = a.getArrivee();
                    double newDist = distances.get(u) + a.getDistance();
                    if (newDist < distances.get(v)) {
                        distances.put(v, newDist);
                        predecesseurs.put(v, a); // on note l'arc utilisé pour arriver ici
                        file.add(Map.entry(v, newDist));
                    }
                }
            }
            return reconstituerChemin(depart, arrivee, arriveeTrouvee, predecesseurs);// retourne l'objet contenant les deux trajets
        }
    // METHODE n°3 : Calcul du plus court chemin (méthode bsf)
    public Itineraire bfs(Sommet depart, Sommet arrivee) throws ExceptionPersonnalisable
    {
        Map<Sommet, Arc> predecesseurs = new HashMap<>(); //mémoire pour garder toutes les stations passées
        Queue<Arc> fileArcs = new LinkedList<>();
        predecesseurs.put(depart, null);
        fileArcs.addAll(depart.getArcsSortants());
        Sommet arriveeTrouvee = null;
        if(depart.equals(arrivee)){
            arriveeTrouvee = depart;
        }
        while (!fileArcs.isEmpty() && arriveeTrouvee == null)
        { // tant que le fichier n'est pas vide et qu'on est pas arrivé
            Arc arcCourant = fileArcs.poll(); //initialise l'arc sur lequel on est
            if(!verifierContraintes(arcCourant)){
                continue;
            }
            Sommet successeur = arcCourant.getArrivee(); // regarde la station qui arrive
            if (!predecesseurs.containsKey(successeur))
            { //pour ne pas tourner en rond
                predecesseurs.put(successeur, arcCourant); //met en mémoir l'arc qu'on vient de fair et la station d'avant
                if (successeur.equals(arrivee))
                { // arrête si l'arrivé est trouver
                    arriveeTrouvee = successeur;
                }
                else
                {
                    fileArcs.addAll(successeur.getArcsSortants()); //sinon on continue
                }
            }
        }
        return reconstituerChemin(depart,arrivee, arriveeTrouvee, predecesseurs);//pour afficher grace à la méthode dans afficher itinéraire
    }
    // METHODE n°4
    private boolean verifierContraintes( Arc arc){
        // un arc fermé n'est jamais pris
        if (arc == null || (!arc.isEtat() && !ignorerFermetures)) {
            return false;
        }
        // les remontées ouvertes sont accessibles à tous
        if (!(arc instanceof SegmentPiste)) {
            return true;
        }
        SegmentPiste piste = (SegmentPiste) arc;
        // la piste ne doit pas être plus difficile que le niveau
        if (niveau != null) {
            int indexNiveau = Membre.NIVEAUX.indexOf(niveau.trim().toUpperCase());
            String difficulte = piste.getDifficulte();
            int indexPiste = difficulte == null ? -1 : Membre.NIVEAUX.indexOf(difficulte.trim().toUpperCase());
            if (indexNiveau != -1 && indexPiste != -1 && indexPiste > indexNiveau) {
                return false;
            }
        }
        // si la piste indique son type de glisse, il doit correspondre
        String glissePiste = piste.getTypeGlisse();
        if (typeGlisse != null && glissePiste != null && !glissePiste.isBlank()
                && !glissePiste.equalsIgnoreCase("INCONNU")
                && !glissePiste.toUpperCase().contains(typeGlisse.trim().toUpperCase())) {
            return false;
        }
        return true;
    }
    // accès aux contraintes pour les classes filles (parcours de glisse)
    protected boolean arcAutorise(Arc arc) {
        return verifierContraintes(arc);
    }
    // METHODE n°5
    public List<Arc> rechercherInfrastructure(String type) {

        List<Arc> meilleurChemin = new ArrayList<>();
        double distanceMin = Double.MAX_VALUE;

        for (Sommet s : plan.getPlanAussois().values()) {

            if (s instanceof Infrastructure) {

                Infrastructure infra = (Infrastructure) s;

                if (!infra.isEtat()) {
                    continue; // infrastructure fermée par le gestionnaire
                }
                if (infra.getType().equalsIgnoreCase(type)) {
                    Itineraire resultat = dijkstra(getDepart(), infra);
                    List<Arc> chemin = resultat.getChemin();
                    if (chemin.isEmpty() && !getDepart().equals(infra)) {
                        continue;
                    }
                    double distance = calculerDistance(chemin);
                    if (distance < distanceMin) {
                        distanceMin = distance;
                        meilleurChemin = chemin;
                    }
                }
            }
        }
        return meilleurChemin;
    }
    // METHODE n°6
    public double calculerDistance(List<Arc> chemin) {
        double distance = 0.0;
        for (Arc a : chemin) {
            distance += a.getDistance();
        }
        return distance;
    }

    // setter : pour tester si un chemin existerait sans les fermetures
    public void setIgnorerFermetures(boolean ignorer) {
        this.ignorerFermetures = ignorer;
    }
}
