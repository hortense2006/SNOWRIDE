package model.map;
/** Cette classe représente un segment de remontée mécanique.
 * On y définit son type, sa capacité et la remontée associée.
 * Il y a les attributs associés à un segment de remontée, un constructeur, et 3 getters.*/
public class SegmentRemontee extends Arc {

    //ATTRIBUTS
    private String typeRemontee;
    private String idRemontee;
    private int capacite;
    //CONSTRUCTEUR
    public SegmentRemontee(String idArc, Sommet depart, Sommet arrivee, double distance, boolean etat,double duree, String  typeRemontee, String idRemontee, int capacite) {
        super(idArc, depart, arrivee, distance, etat,duree);
        this.typeRemontee = typeRemontee;
        this.idRemontee = idRemontee;
        this.capacite = capacite;
    }
    // GETTER n°1
    public String getTypeRemontee() {
        return typeRemontee;
    }
    // GETTER n°2
    public String getIdRemontee() {
        return idRemontee;
    }
    // GETTER n°3
    public int getCapacite() {
        return capacite;
    }
}
