package model.map;
/** Cette classe représente un segment de piste du domaine skiable.
 * On y définit sa difficulté, son type de glisse et la piste associée.
 * Il y a des attributs, un constructeur et 3 getters*/
public class SegmentPiste extends Arc {

    //ATTRIBUTS
    private String difficulte;
    private String idPiste;
    private String typeGlisse; // Skis, luge, snowboard, ski + snowboard...

    //CONSTRUCTEUR
    public SegmentPiste(String idArc, Sommet depart, Sommet arrivee, double distance, boolean etat, double duree,String difficulte, String idPiste, String typeGlisse) {
        super(idArc, depart, arrivee, distance,etat,duree);
        this.difficulte = difficulte;
        this.idPiste = idPiste;
        this.typeGlisse = typeGlisse;
    }
    // GETTER n°1
    public String getDifficulte() {
        return difficulte;
    }
    // GETTER n°2
    public String getTypeGlisse() {
        return typeGlisse;
    }
    // GETTER n°3
    public String getIdPiste() {
        return idPiste;
    }
}
