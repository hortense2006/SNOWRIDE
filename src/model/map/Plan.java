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
    final String NOM_FICHIER_ARCS = "src/fichiers_textes/arcs.txt";
    final String NOM_FICHIER_SOMMETS = "src/fichiers_textes/sommets.txt";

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
    public Arc getArc(String idArc) {
        return arcs.get(idArc);
    }

    // GETTER n°4
    public Sommet getSommet(String idSommet) {
        return planAussois.get(idSommet);
    }
    // METHODE n°1 : Pour ouvrir/fermer une piste entière/une remontée, il faut fermer tout les segments avec le même id
    public void modifierEtatInfrastructure(String id, boolean etat){

    }

    // METHODE n°2 : Permet de lire un plan et de le charger dans les elements necessaires
    public void chargerPlan(String nomFichier) throws IOException {
        if(nomFichier.equals(NOM_FICHIER_SOMMETS)){
            this.planAussois = Sommet.chargerSommets(nomFichier);
        }
        else if(nomFichier.equals(NOM_FICHIER_ARCS)){
            this.arcs = Arc.chargerArcs(nomFichier,planAussois);
        }
    }
}
