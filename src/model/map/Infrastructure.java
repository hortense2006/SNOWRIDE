package model.map;

public class Infrastructure extends Sommet {
    // ATTRIBUT
    private String type;

    // CONSTRUCTEUR
    public Infrastructure(String nom, String id, double altitude, String type) {
        super(nom, id, altitude);
        this.type = type;
    }
}
