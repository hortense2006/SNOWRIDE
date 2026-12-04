package model.map;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
/** La classe Plan eprésente le graphe du domaine skiable.
 * Elle centralise les sommets et les arcs, leur chargement,
 * leur consultation et la modification de leur état.
 * Elle contient des attributs, un constructeur, 4 getters et deux méthodes :
 * une qui charge le plan, et l'autre qui s'occupe de l'ouverture/fermeture des pistes & remontées*/
public class Plan {

    // ATTRIBUTS
    private Map<String, Sommet> planAussois; //plan du domaine skiable
    private HashMap<String, Arc> arcs; // Arcs (segments de piste ou de remontées)
    private String idArc;
    private String idSommet;

    //CONSTRUCTEUR
    public Plan() {
        this.planAussois = new HashMap<>();
        this.arcs = new HashMap<>();
    }

    // GETTER n°1
    public Map<String, Sommet> getPlanAussois() {
        return planAussois;
    }
    // GETTER n°2
    public HashMap<String, Arc> getArcs() {
        return arcs;
    }
    // GETTER n°3
    public Arc getArc() {
        return arcs.get(idArc);
    }

    // GETTER n°4
    public Sommet getSommet() {
        return planAussois.get(idSommet);
    }
    // METHODE n°1 : Pour ouvrir/fermer une piste entière/une remontée, il faut fermer tout les segments avec le même id
    public void modifierEtatInfrastructure(String id, boolean etat){

    }

    // METHODE n°2 : Permet de lire un plan et de le charger dans les elements necessaires
    public void chargerPlan(String nomFichier) throws IOException {
        if(nomFichier.equals("sommets")){
            this.planAussois = Sommet.chargerSommets("sommets.txt");
        }
        else if(nomFichier.equals("arcs")){
            this.arcs = Arc.chargerArcs("arcs.txt");
        }
    }
}
