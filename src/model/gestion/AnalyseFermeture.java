package model.gestion;
import model.map.Sommet;
import java.util.List;

/**
 * Cette classe analyse les conséquences d'une fermeture sur le domaine. On va utiliser
 * la méthode modifierEtatInfrastructure de la classe Plan pour cela.
 * On identifie les sommets et secteurs devenus inaccessibles à cause de
 * la fermeture d'une piste/remontée ou d'un segment de piste/remontée.
 */
public class AnalyseFermeture {
    //METHODE n°1 : On cherche à savoir les sommets qui ont été fermés
    public List<Sommet> rechercherSommetsInaccessibles(String id){}
    //METHODE n°2 : On cherche à savoir les conséquences de cette fermeture
    public void analyserFermeture(String id){}
}
