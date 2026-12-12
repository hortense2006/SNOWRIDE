package model.utilisateurs;
import model.gestion.Modification;

import java.util.ArrayList;
import java.util.List;

public class Gestionnaire extends Profil {
    /*Profil 1 : Le gestionnaire du domaine*/

    // ATTRIBUTS
    private List<Modification> modifications;
    // CONSTRUCTEUR
    public Gestionnaire(String idProfil, String prenom, String nom, String password) {
        super(idProfil, prenom, nom, password,"GESTIONNAIRE");
        this.modifications = new ArrayList<>();
    }
    // GETTER n°1
    public List<Modification> getModifications() {
        return modifications;
    }
    // METHODE n°1
    public void ajouterModification(Modification modif){
        modifications.add(modif);
    }

}
