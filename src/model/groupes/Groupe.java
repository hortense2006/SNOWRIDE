package model.groupes;

import java.util.ArrayList;
import java.util.List;

/**
 * Cette classe représente un groupe d'usagers du domaine skiable.
 * Gère ses membres et détermine les contraintes communes
 * pour la recherche d'itinéraires et de parcours :
 * l'itinéraire d'un groupe se calcule sur son membre le moins avancé.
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
    // METHODE n°1 : ajoute un membre. Renvoie false (et n'ajoute rien) si un membre
    // du même nom est déjà dans le groupe, pour éviter les doublons.
    public boolean ajouterMembre(Membre membre) {
        if (membre == null) {
            return false;
        }
        for (Membre m : membres) {
            if (m.getNom() != null && m.getNom().equalsIgnoreCase(membre.getNom())) {
                return false;
            }
        }
        membres.add(membre);
        return true;
    }
    // METHODE n°2
    public void supprimerMembre(Membre membre) {
        membres.remove(membre);
    }
    // METHODE n°3 : vrai si au moins un membre est un enfant (contraintes en plus possibles)
    public boolean contientEnfant() {
        for (Membre m : membres) {
            if (m.isEnfant()) {
                return true;
            }
        }
        return false;
    }
    // METHODE n°4 : niveau du membre le moins avancé (null si aucun membre n'a de niveau connu)
    public String calculerNiveauMinimal()
    {
        List<String> niveaux = Membre.NIVEAUX;
        niveauMinimal = null;
        for (Membre m : membres)
        {
            if (!niveaux.contains(m.getNiveau())) {
                continue; // niveau non renseigné ou inconnu : on l'ignore
            }
            if (niveauMinimal == null || niveaux.indexOf(m.getNiveau()) < niveaux.indexOf(niveauMinimal))
            {
                niveauMinimal = m.getNiveau();
            }
        }
        return niveauMinimal;
    }
    // METHODE n°5 : vitesse du membre le plus lent, parmi ceux dont la vitesse est renseignée
    // (0 si aucune vitesse n'est renseignée)
    public double calculerVitesseMinimale() {
        double vitesseMin = 0;
        for (Membre m : membres) {
            if (m.getVitesse() <= 0) {
                continue;
            }
            if (vitesseMin == 0 || m.getVitesse() < vitesseMin) {
                vitesseMin = m.getVitesse();
            }
        }
        return vitesseMin;
    }
}
