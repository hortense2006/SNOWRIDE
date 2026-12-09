package controller;
import model.utilisateurs.*;
import view.ConnexionView;
public class AuthentificationController {
    // ATTRIBUTS
    private final Authentification auth;
    private final ConnexionView view;
    // CONSTRUCTEUR
    public AuthentificationController(Authentification auth, ConnexionView view)
    {
        this.auth = auth;
        this.view = view;
    }
    // METHODE n°3
    public boolean connexion(){
        // Blindage de l'identifiant
        while (!auth.limitesTentatives())
        {
            String id = view.afficherId();
            String password = view.afficherMdp();

            if (auth.connexion(id, password))
            {
                view.afficherMessage("Connexion réussie !");
                return true;
            }
            else
            {
                view.afficherMessage("Identifiants incorrects !");
            }
        }

        view.afficherMessage("Nombre maximal de tentatives atteint !");
        return false;
    }
}
