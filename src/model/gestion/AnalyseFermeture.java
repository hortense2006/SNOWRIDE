package model.gestion;
import model.map.Plan;
import model.map.Sommet;
import model.secteurs.Secteurs;
import model.secteurs.SecteursModel;

import java.util.List;

/**
 * Cette classe analyse les conséquences d'une fermeture sur le domaine. On va utiliser
 * la méthode modifierEtatInfrastructure de la classe Plan pour cela.
 * On identifie les sommets et secteurs devenus inaccessibles à cause de
 * la fermeture d'une piste/remontée ou d'un segment de piste/remontée.
 */
public class AnalyseFermeture {
    // ATTRIBUTS
    private Plan plan;
    private SecteursModel sm;
    private List<Sommet> sommetInaccessibles;
    private List<Sommet> impasse;
    private List<Secteurs> secteursInaccessibles;

    // GETTER n°1
    public List<Secteurs> getSecteursInaccessibles() {
        return secteursInaccessibles;
    }
    // GETTER n°2
    public List<Sommet> getImpasse() {
        return impasse;
    }
    // GETTER n°3
    public List<Sommet> getSommetInaccessibles() {
        return sommetInaccessibles;
    }

    //METHODE n°1 : On cherche à savoir les sommets inaccessibles ou les impasses
    public List<Sommet> rechercherSommets(String id){
        return impasse;
    }
    //METHODE n°2 : On cherche à savoir les conséquences de cette fermeture
    public void analyserFermeture(String id){}
    // METHODE n°3 : On cherche les secteurs inaccessibles
    public List<Secteurs> rechercherSecteursInaccessibles(){
        return secteursInaccessibles;
    }
}
