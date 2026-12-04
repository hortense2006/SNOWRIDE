package model.groupes;

import java.util.ArrayList;
import java.util.List;

/**
 * Cette classe représente un membre d'un groupe.
 * Contient ses caractéristiques individuelles, son niveau
 * de glisse et ses éventuelles restrictions.
 */
public class Groupe {
    // ATTRIBUTS
    private String idGroupe;
    private String nomGroupe;
    private List<Membre> membres;

    // CONSTRUCTEUR
    public Groupe(String idGroupe, String nomGroupe) {
        this.idGroupe = idGroupe;
        this.nomGroupe = nomGroupe;
        List<Membre> membres = new ArrayList<Membre>();
    }

    // GETTER n°1
    public String getIdGroupe() {
        return idGroupe;
    }

    // GETTER n°2
    public String getNomGroupe() {
        return nomGroupe;
    }

    // GETTER n°3
    public List<Membre> getMembres() {
        return membres;
    }

    // GETTER n°4
    public int getNbMembres() {
        return membres.size();
    }

    //GETTER n°5
    public String getNiveauMinimal() {
        return niveauMinimal;
    }

    // GETTER n°6
    public double getVitesseMinimale() {
    }

    // SETTER n°1
    public void setNomGroupe(String nomGroupe) {
        this.nomGroupe = nomGroupe;
    }

    // METHODE n°1
    public void ajouterMembre(Membre membre) {
        membres.add(membre);
    }
    // METHODE n°2
    public void supprimerMembre(Membre membre) {
        membres.remove(membre);
    }
    // METHODE n°3
    public boolean contientEnfant(){}
}
