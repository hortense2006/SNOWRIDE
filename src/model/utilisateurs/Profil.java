package model.utilisateurs;
/**
 * Cette classe représente un utilisateur de l'application.
 * Définit les caractéristiques communes aux comptes
 * des usagers et des gestionnaires.
 */
public class Profil {
    // ATTRIBUTS
    private String idProfil;
    private String nom;
    private String prenom;
    private String password;
    private boolean estConnecte;

    // CONSTRUCTEUR
    public Profil(String idProfil, String nom, String prenom, String password){
        this.idProfil = idProfil;
        this.nom = nom;
        this.prenom = prenom;
        this.password = password;
    }
    public Profil(){}
    // GETTER n°1
    public String getIdProfil() {
        return idProfil;
    }
    // GETTER n°2
    public String getNom() {
        return nom;
    }
    // GETTER n°3
    public String getPrenom() {
        return prenom;
    }
    // GETTER n°4
    public String getMdp() {return password;}
    // METHODE n°1
    public boolean verifierPassword(String password) {}
    // SETTER n°1
    public void setPassword(String password) {
        this.password = password;
    }
    // SETTER n°2
    public boolean setEstConnecte(boolean estConnecte)
    {
        this.estConnecte = estConnecte;
        return estConnecte;
    }

}
