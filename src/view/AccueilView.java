package view;

import java.util.Scanner;

/**
 * Vue des menus principaux : choix du rôle, menu de connexion de l'usager,
 * menu de l'usager connecté et menu du gestionnaire.
 * Les numéros renvoyés correspondent à l'ordre des options affichées.
 */
public class AccueilView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public AccueilView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /** Affiche le message de bienvenue au lancement. */
    public void afficherBienvenue() {
        afficherMessage("\n*** Bienvenue sur SNOWRIDE ***");
    }

    // METHODE n°2
    /**
     * Menu d'accueil : choix du type d'utilisateur.
     * @return 1 usager, 2 gestionnaire, 3 quitter
     */
    public int afficherMenuProfil() {
        return afficherMenu("Choisissez votre profil", new String[]{"Usager",
                "Gestionnaire",
                "Quitter"});
    }

    // METHODE n°3
    /**
     * Menu de l'usager non connecté.
     * @return 1 connexion, 2 inscription, 3 sans compte, 4 changer de type d'utilisateur
     */
    public int afficherMenuConnexionUsager() {
        return afficherMenu("Espace usager", new String[]{"Me connecter",
                "M'inscrire",
                "Continuer sans compte",
                "Changer de type d'utilisateur",
                "Quitter SnowRide"});
    }

    // METHODE n°4
    /**
     * Menu de l'usager connecté.
     * @return numéro de l'action choisie (1 à 9)
     */
    public int afficherMenuUsager() {
        return afficherMenu("Que souhaitez-vous faire ?", new String[]{"Consulter le domaine skiable",
                "Rechercher un itinéraire",
                "Rechercher un parcours",
                "Rechercher une infrastructure",
                "Gérer mes groupes",
                "Rechercher un point de rendez-vous",
                "Gérer mes forfaits",
                "Gérer mon profil",
                "Me déconnecter",
                "Quitter SnowRide"});
    }

    // METHODE n°5
    /**
     * Menu du gestionnaire connecté.
     * @return numéro de l'action choisie (1 à 9)
     */
    public int afficherMenuGestionnaire() {
        return afficherMenu("Espace gestionnaire", new String[]{"Consulter le domaine skiable",
                "Modifier l'état d'une piste",
                "Modifier l'état d'une remontée",
                "Modifier l'état d'une infrastructure",
                "Analyser les conséquences d'une fermeture",
                "Consulter les secteurs",
                "Consulter l'historique des modifications",
                "Charger un autre domaine skiable",
                "Me déconnecter",
                "Quitter SnowRide"});
    }

    // METHODE n°6
    /** Message affiché à la fermeture du programme. */
    public void afficherAuRevoir() {
        afficherMessage("\nAu revoir.");
    }

    // menu sans compte : consultation et recherches, sans groupes ni profil
    public int afficherMenuInvite() {
        return afficherMenu("Espace usager sans compte", new String[]{"Consulter le domaine skiable",
                "Rechercher un itinéraire",
                "Rechercher un parcours",
                "Rechercher une infrastructure",
                "Les forfaits et leurs prix",
                "Retour",
                "Quitter SnowRide"});
    }
}
