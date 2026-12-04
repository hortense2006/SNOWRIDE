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
    // METHODE n°2 : Calcul du plus court chemin  ( méthode bsf)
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
    // METHODE n°3
    public List<Arc> rechercherItineraire(){
        Itineraire resultat = dijkstra(getDepart(),arrivee);
        this.itineraire = resultat.getChemin();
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
