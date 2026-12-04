package model.itineraire;
import exceptions.ExceptionPersonnalisable;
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
        this.itineraire = new ArrayList<>();
    }

    // GETTER n°1
    public List<Arc> getItineraire(){
        return this.itineraire;
    }
    public void setItineraire(List<Arc> itineraire){
        this.itineraire = itineraire;
    }
    // METHODE n°1 : recherche d'un itinéraire, méthode commune à un usager seul et à un groupe
    // Si usager seul : rechercherItineraire(null), sinon rechercherItineraire(g)
    public List<Arc> rechercherItineraire(Groupe g) {

        if (g != null) {
            setNiveau(g.getNiveauMinimal());
            // Vérifier la compatibilité des types de glisse
        }
        Itineraire resultat = dijkstra(getDepart(), arrivee);
        this.itineraire = resultat.getChemin();

        return this.itineraire;
    }
    // METHODE n°2
    public double calculerDistance(){
        return super.calculerDistance(itineraire);
    }
    // METHODE n°3
    public double calculerDuree(){
        double duree = 0.0;
        for (Arc a : itineraire) {
            duree += a.getDuree();
        }
        return duree;
    }
}
