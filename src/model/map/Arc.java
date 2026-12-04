package model.map;

import java.io.IOException;
import java.util.HashMap;

/**Le fichier Arc représente les liaisons.
 *Une succession d'arcs peut représenter une piste, ou une remontée.
 *Il définit les caractéristiques communes aux segments de pistes
 * et de remontées mécaniques.
 * Cette classe contient des attributs, un constructeur, 5 getters, un setter, et une méthode
 * permettant de charger les arcs (A COMPLETER)*/
public abstract class Arc {

    //ATTRIBUTS
    private String idArc;
    private final Sommet depart;
    private final Sommet arrivee;
    private double distance;
    private boolean etat; //ouvert ou fermé
    private double duree;

    // CONSTRUCTEUR
    public Arc(String idArc, Sommet depart, Sommet arrivee, double distance,boolean etat, double duree) {
        this.idArc = idArc;
        this.depart = depart;
        this.arrivee = arrivee;
        this.distance = distance;
        this.etat = etat;
        this.duree = duree;
    }

    //GETTER n°1
    public String getIdArc() {
        return idArc;
    }
    //GETTER n°2
    public Sommet getDepart() {
        return depart;
    }
    // GETTER n°3
    public Sommet getArrivee() {
        return arrivee;
    }
    // GETTER n°4
    public double getDistance() {
        return distance;
    }
    // GETTER n°5
    public boolean isEtat() {
        return etat;
    }
    // GETTER n°6
    public void setEtat(boolean etat) {
        this.etat = etat;
    }
    // GETTER n°7
    public double getDuree() {
        return duree;
    }

    // METHODE n°1
    public static HashMap<String,Arc> chargerArcs(String nomFichier) throws IOException{
        return null;
    }
}
