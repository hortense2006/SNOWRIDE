package model.utilisateurs;
import model.groupes.Groupe;

import java.util.ArrayList;
import java.util.List;

public class Usager extends Profil {

    /* Profil 2 : Utilisateur de la plateforme, client du domaine*/
    // ATTRIBUTS
    private String niveau;
    private String typeGlisse;
    private List<String> preferencePiste;
    private List<Groupe> groupe;

    //CONSTRUCTEUR
    public Usager(String idProfil, String prenom, String nom, String password) {
        super(idProfil, prenom, nom, password,"USAGER");
        this.preferencePiste = new ArrayList<>();
        this.groupe = new ArrayList<>();
    }
    // GETTER n°1
    public String getNiveau() {
        return niveau;
    }
    // GETTER n°2
    public String getTypeGlisse() {
        return typeGlisse;
    }
    // GETTER n°3
    public List<String> getPreferencePiste() {
        return preferencePiste;
    }
    // GETTER n°4
    public List<Groupe> getGroupe() {
        return groupe;
    }
    // SETTER n°1
    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
    // SETTER n°2
    public void setTypeGlisse(String typeGlisse) {
        this.typeGlisse = typeGlisse;
    }
    // SETTER n°3
    public void setPreferencePiste(List<String> preferencePiste) {
        this.preferencePiste = preferencePiste;
    }
    // METHODE n°1
    public void ajouterGroupe(Groupe groupe) {
        this.groupe.add(groupe);
    }
    // METHODE n°2
    public void supprimerGroupe(Groupe groupe) {
        this.groupe.remove(groupe);
    }

}
