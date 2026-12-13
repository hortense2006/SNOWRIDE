package model.map;

public class Infrastructure extends Sommet {
    // ATTRIBUT
    private String type;
    private boolean etat = true; // ouverte par défaut

    // CONSTRUCTEUR
    public Infrastructure(String nom, String id, double altitude, String type) {
        super(nom, id, altitude);
        this.type = type;
    }
    // GETTER n°1
    public String getType() {
        return type;
    }
    // getter n°2
    public boolean isEtat() {
        return etat;
    }
    // setter n°1
    public void setEtat(boolean etat) {
        this.etat = etat;
    }
}
