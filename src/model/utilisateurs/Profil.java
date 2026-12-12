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
    private String type;

    // CONSTRUCTEUR
    public Profil(String idProfil, String prenom, String nom, String password,String type){
        this.idProfil = idProfil;
        this.nom = nom;
        this.prenom = prenom;
        this.password = password;
        this.type=type;
    }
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
    // GETTER n°5
    public String getType() {return type;}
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
