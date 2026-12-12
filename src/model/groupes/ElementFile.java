package model.groupes;

import model.map.Sommet;

/**
 * Élément de la file de priorité utilisée par Dijkstra (cf. activité 10).
 * Associe un sommet à sa distance provisoire depuis le départ.
 * Comparable : la file donne toujours l'élément de plus petite distance.
 */
public class ElementFile implements Comparable<ElementFile> {

    // ATTRIBUTS
    private Sommet sommet;
    private double distance;   // distance provisoire depuis le départ

    // CONSTRUCTEUR
    public ElementFile(Sommet sommet, double distance) {
        this.sommet = sommet;
        this.distance = distance;
    }

    // GETTER n°1
    public Sommet getSommet() {
        return sommet;
    }

    // METHODE n°1 : comparaison selon la distance provisoire
    @Override
    public int compareTo(ElementFile autre) {
        return Double.compare(this.distance, autre.distance);
    }
}
