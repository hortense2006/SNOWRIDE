package controller;

import model.utilisateurs.Authentification;
import model.utilisateurs.Profil;
import model.utilisateurs.Usager;
import view.UsagerView;

/**
 * Contrôleur de la gestion du profil de l'usager connecté
 * (niveau, type de glisse, mot de passe).
 */
public class UsagerController {

    // ATTRIBUTS
    private final Authentification auth;
    private final UsagerView view;

    // CONSTRUCTEUR
    /**
     * @param auth session active
     * @param view vue du profil
     */
    public UsagerController(Authentification auth, UsagerView view) {
        this.auth = auth;
        this.view = view;
    }

    // METHODE n°1
    /**
     * Cas d'utilisation « Gérer mon profil » : boucle sur le menu du profil
     * jusqu'au retour au menu principal.
     */
    public void modifierProfil() {
        Usager usager = getUsagerConnecte();
        if (usager == null) {
            view.afficherErreur("Aucun usager connecté.");
            return;
        }
        boolean retour = false;
        while (!retour) {
            try { // le bouton retour ramène à ce menu
                switch (view.afficherMenuProfil()) {
                    case 1:
                        view.afficherProfil(usager);
                        break;
                    case 2:
                        usager.setNiveau(view.saisirNiveau());
                        view.afficherMessage("Niveau mis à jour.");
                        break;
                    case 3:
                        usager.setTypeGlisse(view.saisirTypeGlisse());
                        view.afficherMessage("Type de glisse mis à jour.");
                        break;
                    case 4:
                        // on vérifie l'ancien mot de passe avant de le changer
                        if (!model.utilisateurs.MotDePasse.verifier(view.saisirAncienMdp(), usager.getMdp())) {
                            view.afficherErreur("Mot de passe actuel incorrect.");
                            break;
                        }
                        usager.setPassword(model.utilisateurs.MotDePasse.hacher(view.saisirNouveauMdp()));
                        view.afficherMessage("Mot de passe mis à jour.");
                        break;
                    default:
                        retour = true;
                        break;
                }
            } catch (exceptions.RetourException e) {
                view.afficherMessage("Retour au menu.");
            }
        }
        // enregistre les changements dans profils.txt et preferences.txt
        try {
            auth.sauvegarderProfils();
        } catch (exceptions.ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // METHODE n°2
    /** Affiche le profil de l'usager connecté. */
    public void afficherProfil() {
        Usager usager = getUsagerConnecte();
        if (usager == null) {
            view.afficherErreur("Aucun usager connecté.");
            return;
        }
        view.afficherProfil(usager);
    }

    // Outil : renvoie l'usager connecté, ou null si le profil actif n'est pas un Usager
    private Usager getUsagerConnecte() {
        Profil p = auth.getProfilActif();
        if (p instanceof Usager) {
            return (Usager) p; // transtypage (downcasting) du Profil en Usager
        }
        return null;
    }
}
