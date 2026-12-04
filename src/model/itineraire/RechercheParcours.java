package model.itineraire;
import model.map.Arc;
import model.map.Plan;
import model.map.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Cette classe permet de rechercher un parcours de glisse selon les contraintes
 * et les préférences de l'usager ou du groupe,
 * avec ou sans retour au point de départ.
 * On va prendre en compte le type de piste, et le type de glisse (snowboard, ski, luge...)
 */
public class RechercheParcours {
    // ATTRIBUTS
    private Plan plan;
    private Sommet depart;
    private List<Arc> parcours;
    private double distanceMax;
    private double dureeMax;
    private int nombreDescentesMax;
    private boolean retourDepart;
    private String niveau;
    private String typeGlisse;

    // CONSTRUCTEUR
    public RechercheParcours(Plan plan,Sommet depart,double distanceMax,double dureeMax,int nombreDescentesMax, boolean retourDepart, String niveau, String typeGlisse) {
        this.plan = plan;
        this.depart = depart;
        this.distanceMax = distanceMax;
        this.dureeMax = dureeMax;
        this.nombreDescentesMax = nombreDescentesMax;
        this.retourDepart = retourDepart;
        this.niveau = niveau;
        this.typeGlisse = typeGlisse;
        List<Arc> parcours = new ArrayList<>();
    }
    // GETTER n°1
     public List<Arc> getParcours() {
        return parcours;
     }
     // METHODE n°1
    public int compterDescentes(){
        return 15;
    }
    // METHODE n°2
    public List<Arc> rechercherParcoursAvecRetour(){}
    // METHODE n°3
    public List<Arc> rechercherParcoursSansRetour(){}
    // METHODE n°4
    public List<Arc> rechercherInfrastructure(String type){}
    // METHODE n°5
    public double calculerDistance(){}
    // METHODE n°6
    private boolean verifierContraintes( Arc arc){}
}
