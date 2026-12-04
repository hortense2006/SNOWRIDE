package model.itineraire;
import model.groupes.Groupe;
import model.map.Arc;
import model.map.Plan;
import model.map.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Cette classe permet de rechercher un itinéraire dans le domaine skiable selon
 * les critères de l'usager ou du groupe.
 * Permet également de rechercher une infrastructure accessible.
 * On va utiliser des algorithmes comme Dijkstra et BFS.
 */
public class RechercheItineraire {
    // ATTRIBUTS
    private Plan plan;
    private Sommet depart;
    private Sommet arrivee;
    private List<Arc>  itineraire;
    private String niveau;
    private String typeGlisse;

    // CONSTRUCTEUR
    public RechercheItineraire(Plan plan, Sommet depart, Sommet arrivee, String niveau, String typeGlisse){
        this.plan = plan;
        this.depart = depart;
        this.arrivee = arrivee;
        List<Arc> itineraire = new ArrayList<>();
        this.niveau = niveau;
        this.typeGlisse = typeGlisse;
    }

    // GETTER n°1
    public List<Arc> getItineraire(){}
    public void setItineraire(List<Arc> itineraire){}
    // METHODE n°1
    public List<Arc> dijkstra(){}
    // METHODE n°2
    public List<Arc> bfs(){}
    // METHODE n°3
    public List<Arc> rechercherItineraire(){}
    // METHODE n°4
    public List<Arc> rechercherInfrastructure(String type){}
    // METHODE n°5
    public double calculerDistance(){}
    // METHODE n°6
    private boolean verifierContraintes( Arc arc){}
    // METHODE n°7
    public double calculerDuree(){}
    // METHODE n°8
    public List<Arc> rechercherItinéraireGroupe(Groupe g){}
}
