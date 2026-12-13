package controller;

import exceptions.ExceptionPersonnalisable;
import model.utilisateurs.*;
import view.ConnexionView;

/**
 * Contrôleur de la connexion, de l'inscription et de la déconnexion.
 * Il récupère les saisies de la ConnexionView et délègue les vérifications
 * au modèle (Authentification). Il n'affiche rien lui-même.
 */
public class AuthentificationController {
    // ATTRIBUTS
    private final Authentification auth;
    private final ConnexionView view;

    // CONSTRUCTEUR
    /**
     * @param auth modèle d'authentification (session active, tentatives)
     * @param view vue de connexion
     */
    public AuthentificationController(Authentification auth, ConnexionView view)
    {
        this.auth = auth;
        this.view = view;
    }

    // METHODE n°1
    /**
     * Renvoie le profil actuellement connecté.
     * @return profil actif, ou null si personne n'est connecté
     */
    public Profil getProfilActif() {
        return auth.getProfilActif();
    }

    // METHODE n°2
    /**
     * Crée un compte usager à partir des informations saisies dans la vue.
     * @return true si le compte a été créé
     */
    public boolean inscription() {
        String nom = view.saisirNom();
        String prenom = view.saisirPrenom();
        // le prénom sert d'identifiant de connexion, il doit être unique
        if (auth.identifiantExiste(prenom)) {
            view.afficherErreur("Un compte existe déjà avec l'identifiant « " + prenom + " ». Connectez-vous ou choisissez un autre prénom.");
            return false;
        }
        String mdp = view.saisirNouveauMdp();
        try {
            // L'identifiant définitif est généré par Authentification.creerCompte()
            auth.creerCompte(new Usager(null, prenom, nom, mdp)); // le constructeur attend le prénom puis le nom
            view.afficherCompteCree();
            return true;
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
            return false;
        }
    }

    // METHODE n°3
    /**
     * Connecte un utilisateur : redemande les identifiants jusqu'à
     * la limite de tentatives fixée par le modèle.
     * @return true si la connexion a réussi
     */
    public boolean connexion(){
        // Blindage de l'identifiant
        while (!auth.limitesTentatives())
        {
            String prenom = view.saisirPrenom();
            String password = view.afficherMdp();

            if (auth.connexion(prenom, password))
            {
                view.afficherMessage("Connexion réussie !");
                return true;
            }
            else
            {
                view.afficherMessage("Identifiants incorrects !");
                if (!auth.limitesTentatives())
                {
                    view.afficherMessage("Il vous reste " + auth.getTentativesRestantes() + " essai(s).");
                }
            }
        }

        view.afficherMessage("Nombre maximal de tentatives atteint !");
        auth.deconnexion(); // remet le compteur à zéro pour la prochaine tentative depuis l'accueil
        return false;
    }

    // METHODE n°4
    /** Déconnecte l'utilisateur actif. */
    public void deconnexion() {
        auth.deconnexion();
        view.afficherMessage("Vous êtes déconnecté.");
    }
}
