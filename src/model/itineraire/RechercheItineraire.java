package model.itineraire;
import model.groupes.Groupe;
import model.map.Arc;
import model.map.Plan;
import model.map.Sommet;

import java.util.*;

/**
 * Cette classe permet de rechercher un itinéraire dans le domaine skiable selon
 * les critères de l'usager ou du groupe.
 * Permet également de rechercher une infrastructure accessible.
 * On va utiliser des algorithmes comme Dijkstra et BFS.
 */
public class RechercheItineraire extends Itineraire {
    // ATTRIBUTS

    private Sommet arrivee;
    private List<Arc>  itineraire;


    // CONSTRUCTEUR
    public RechercheItineraire(Plan plan, Sommet depart, Sommet arrivee, String niveau, String typeGlisse){
        super(plan,depart,niveau,typeGlisse);
        this.arrivee = arrivee;
        List<Arc> itineraire = new ArrayList<>();
    }

    // GETTER n°1
    public List<Arc> getItineraire(){}
    public void setItineraire(List<Arc> itineraire){}
    // METHODE n°2
    public List<Arc> bfs(){}
    // METHODE n°3
    public List<Arc> rechercherItineraire(){
        Sommet sommetTrouve = null;

        if (resultat.distances.getOrDefault(arrivee, Double.MAX_VALUE) != Double.MAX_VALUE) {
            sommetTrouve = arrivee;
        }
        Itineraire cheminTrouve = reconstituerChemin(getDepart(), arrivee, sommetTrouve, resultat.predecesseurs);
        this.itineraire = cheminTrouve.getChemin();
        return this.itineraire;
    }
    // METHODE n°4
    public List<Arc> rechercherInfrastructure(String type){}
    // METHODE n°5
    public double calculerDistance(){}
    // METHODE n°6
    public double calculerDuree(){}
    // METHODE n°7
    public List<Arc> rechercherItinéraireGroupe(Groupe g){}
}
