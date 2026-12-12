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
    private String niveauMinimal;

    // CONSTRUCTEUR
    public Groupe(String idGroupe, String nomGroupe) {
        this.idGroupe = idGroupe;
        this.nomGroupe = nomGroupe;
        this.membres = new ArrayList<Membre>();
        this.niveauMinimal = null;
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
        return calculerNiveauMinimal();
    }

    // GETTER n°6
    public double getVitesseMinimale() {
        return calculerVitesseMinimale();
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
    // METHODE n°4
    public String calculerNiveauMinimal()
    {
        List<String> niveaux = List.of("VERTE", "BLEUE", "ROUGE", "NOIRE");
        niveauMinimal = null;
        for (Membre m : membres)
        {
            if (niveauMinimal == null || niveaux.indexOf(m.getNiveau()) < niveaux.indexOf(niveauMinimal))
            {
                niveauMinimal = m.getNiveau();
            }
        }
        return niveauMinimal;
    }
    // METHODE n°5
    public double calculerVitesseMinimale(){}
}
