package model.itineraire;
import model.map.Arc;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.Sommet;

import java.util.ArrayList;
import java.util.List;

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
        Itineraire resultat = dijkstra(getDepart(),getArrivee());
        this.parcours = resultat.getChemin();
        return this.parcours;
    }
    // METHODE n°3
    public List<Arc> rechercherParcoursSansRetour(){
        Itineraire resultat = dijkstra(getDepart(),getArrivee());
        this.parcours = resultat.getChemin();
        return this.parcours;
    }
    // METHODE n°4
    public double calculerDistance(){
        return super.calculerDistance(parcours);
    }

}
