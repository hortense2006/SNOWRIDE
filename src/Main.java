import model.map.*;
import model.secteurs.*;
import controller.*;
import view.*;
import model.utilisateurs.*;
import model.gestion.AnalyseFermeture;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // ATTRIBUTS
        boolean exitAll = false;
        boolean deconnexion;
        boolean exit = false;
        final String NOM_FICHIER_USERS = "src/fichiers_textes/profils.txt";
        final String NOM_FICHIER_SECTEURS = "src/fichiers_textes/secteurs.txt";
        final String NOM_FICHIER_ARCS = "src/fichiers_textes/arcs.txt";
        final String NOM_FICHIER_SOMMETS = "src/fichiers_textes/sommets.txt";
        final String NOM_FICHIER_MEMBRES = "src/fichiers_textes/membres.txt";
        final String NOM_FICHIER_GROUPES = "src/fichiers_textes/groupes.txt";
        int typeUser;
        int choix;
        Scanner sc = new Scanner(System.in);
        // INITIALISATION DU PLAN
        Plan plan = new Plan();
        try {
            plan.chargerPlan(NOM_FICHIER_SOMMETS);
            plan.chargerPlan(NOM_FICHIER_ARCS);
            System.out.println("Le plan du domaine d'Aussois est chargé.");
        }
        catch (IOException e) {
            System.err.println("Erreur de chargement du plan");
            sc.close();
            return;
        }
        // INITIALISATION DES SECTEURS
        FichiersSecteurs fs = new FichiersSecteurs(NOM_FICHIER_SECTEURS);
        SecteursModel secteursM = new SecteursModel(fs, plan);
        // INITIALISATION DES PROFILS
        Authentification auth = new Authentification(NOM_FICHIER_USERS, null);
        AnalyseFermeture analyse = new AnalyseFermeture(plan,secteursM);

        // INITIALISATION DES VIEWS (un seul Scanner partagé)
        AccueilView accueilV = new AccueilView(sc);
        PlanView planV = new PlanView(sc);
        ItineraireView itineraireV = new ItineraireView(sc);
        ConnexionView connexionV = new ConnexionView(sc);
        UsagerView usagerV = new UsagerView(sc);
        GestionnaireView gestionnaireV = new GestionnaireView(sc);
        GroupeView groupeV = new GroupeView(sc);
        HistoriqueView historiqueV = new HistoriqueView(sc);

        // INITIALISATION DES CONTROLLERS
        AuthentificationController authC = new AuthentificationController(auth, connexionV);
        ItineraireController itineraireC = new ItineraireController(plan, auth, itineraireV);
        UsagerController usagerC = new UsagerController(auth, usagerV);
        GroupeController groupeC = new GroupeController(auth, itineraireC, groupeV);
        GestionnaireController gestionnaireC = new GestionnaireController(plan, analyse, secteursM, auth, gestionnaireV, historiqueV);

        accueilV.afficherBienvenue();
        while (!exitAll)  //permet de faire tourner l'application sans fin tant que exitAll n'a pas été choisi
        {
            typeUser = accueilV.afficherMenuProfil();
            exit = false;
            switch (typeUser)
            {
                case 1: // UTILISATEUR
                {
                    while (!exit)
                    {
                        choix = accueilV.afficherMenuConnexionUsager();
                        switch (choix)
                        {
                            case 1 : // Connexion
                            {
                                deconnexion = !authC.connexion();
                                if (!deconnexion && !(auth.getProfilActif() instanceof Usager))
                                {
                                    System.out.println("Ce compte n'est pas un compte usager.");
                                    authC.deconnexion();
                                    deconnexion = true;
                                }

                                while (!deconnexion)
                                {
                                    choix = accueilV.afficherMenuUsager();
                                    switch (choix)
                                    {
                                        case 1: planV.afficherPlan(plan); break;                 // Consultation du domaine
                                        case 2: itineraireC.rechercherItineraire(); break;       // Recherche d'itinéraire
                                        case 3: itineraireC.rechercherParcours(); break;         // Recherche de parcours
                                        case 4: itineraireC.rechercherInfrastructure(); break;   // Recherche d'infrastructure
                                        case 5: groupeC.gererGroupes(); break;                   // Gestion des groupes
                                        case 6: groupeC.rechercherPointRendezVous(); break;      // Point de rendez-vous
                                        case 7: groupeC.gererForfaits(); break;                  // Gestion des forfaits
                                        case 8: usagerC.modifierProfil(); break;                 // Gestion du profil
                                        case 9: // Déconnexion
                                        {
                                            authC.deconnexion();
                                            deconnexion = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                            case 2 : // Inscription
                            {
                                authC.inscription();
                                break;
                            }
                            case 3 :// Changement d'utilisateur
                            {
                                exit = true;
                                break;
                            }
                        }
                    }
                    break;
                }
                case 2: // GESTIONNAIRE
                {
                    exit = !authC.connexion(); // retour à l'accueil si la connexion échoue
                    if (!exit && !(auth.getProfilActif() instanceof Gestionnaire))
                    {
                        System.out.println("Ce compte n'est pas un compte gestionnaire.");
                        authC.deconnexion();
                        exit = true;
                    }
                    while (!exit)
                    { //permet de faire tourner l'application gestionnaire tant qu'on ne s'est pas déconnecté
                        choix = accueilV.afficherMenuGestionnaire();
                        switch (choix)
                        {
                            case 1: planV.afficherPlan(plan); break;
                            case 2: gestionnaireC.modifierEtatPiste(); break;
                            case 3: gestionnaireC.modifierEtatRemontee(); break;
                            case 4: gestionnaireC.modifierEtatInfrastructure(); break;
                            case 5: gestionnaireC.analyserFermeture(); break;
                            case 6: gestionnaireC.consulterSecteurs(); break;
                            case 7: gestionnaireC.consulterHistorique(); break;
                            case 8:
                            {
                                authC.deconnexion();
                                exit = true;
                                break;
                            }
                        }
                    }
                    break;
                }
                case 3: // sortie du programme
                {
                    exitAll = true;
                    accueilV.afficherAuRevoir();
                    break;
                }
            }
        }
        sc.close();
    }
}
