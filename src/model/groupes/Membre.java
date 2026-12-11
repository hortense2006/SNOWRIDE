package model.groupes;

import java.util.UUID;

/**
 * Cette classe représente un groupe d'usagers du domaine skiable.
 * Gère ses membres et détermine les contraintes communes
 * pour la recherche d'itinéraires et de parcours.
 */
public class Membre {

    // ATTRIBUTS
    private String idMembre;
    private String nom;
    private String niveau;
    private String typeGlisse;
    private double vitesse;
    private boolean enfant;
    // CONSTRUCTEUR
    public Membre(String nom, String niveau, String typeGlisse,boolean enfant) {
        this.nom = nom;
        this.niveau = niveau;
        this.typeGlisse = typeGlisse;
        this.enfant = enfant;
    }
    // GETTER n°1
    public String getIdMembre() {
        return idMembre;
    }
    // GETTER n°2
    public String getNiveau() {
        return niveau;
    }
}
