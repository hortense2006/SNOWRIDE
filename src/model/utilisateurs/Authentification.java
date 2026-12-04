package model.utilisateurs;

import java.util.HashMap;
import java.util.Map;

/** Fonctionnalités commune au gestionnaire et à l'utilisateur
 * Connexion/déconnexion du gestionnaire ou de l'utilisateur
 * -> gestion des tentatives de connexion, de la session active,
 * de la vérification de l'identifiant et du mot de passe
 * -> Création de compte*/
public class Authentification {
    // ATTRIBUTS
    private Map<String,Profil> profils;
    private int nbTentatives;
    private Profil profilActif;
    private static int MAX_TENTATIVES = 3;
    private String nomFichier;

    // CONSTRUCTEUR
    public Authentification(String nomFichier,Profil profilActif) {
        this.nomFichier = nomFichier;
        Map<String,Profil> profils = new HashMap<String,Profil>();
        this.profilActif = profilActif;
    }
    // GETTER n°1
    public Profil getProfilActif() {
        return profilActif;
    }
    // GETTER n°2
    public int getNbTentative() {
        return nbTentatives;
    }
    // GETTER n°3
    public boolean estConnecte(){}
    // METHODE n°1
    public boolean connexion(String id, String password){}
    // METHODE n°2
    public void deconnexion(){}
    // METHODE n°3
    public boolean creerCompte(Usager user){}
    // METHODE n°4
    private boolean verifierIdentifiants(String id, String password){}
    // METHODE n°5
    public boolean limitesTentatives(){}
    // METHODE n°6
    private void reinitialiserTentatives(){}
    // METHODE n°7
    public void chargerProfils(){}
    // METHODE n°8
    public void sauvegarderProfils(){}
}
