import model.map.*;
import model.secteurs.*;
import controller.*;
import view.*;
import model.utilisateurs.*;
import model.gestion.AnalyseFermeture;
import model.gestion.FichiersHistorique;
import model.groupes.FichiersGroupes;
import exceptions.ExceptionPersonnalisable;
import exceptions.RetourException;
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
        // vérification des fichiers avant le chargement
        ValidateurDomaine validateur = new ValidateurDomaine();
        try {
            validateur.validerDomaine(NOM_FICHIER_SOMMETS, NOM_FICHIER_ARCS, NOM_FICHIER_SECTEURS);
        }
        catch (ExceptionPersonnalisable e) {
            System.err.println("Domaine non chargé, " + e.getMessage());
            sc.close();
            return;
        }
        for (String avertissement : validateur.getAvertissements()) {
            System.out.println("Avertissement : " + avertissement);
        }
        try {
            plan.chargerPlan(NOM_FICHIER_SOMMETS);
            plan.chargerPlan(NOM_FICHIER_ARCS);
            plan.calculerDurees();                 // durée de chaque arc à partir de sa longueur
            if (SauvegardeDomaine.charger(plan)) { // état ouvert ou fermé sauvegardé la dernière fois
                System.out.println("Dernier état du domaine rechargé.");
            }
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
        // préférences, groupes et historique enregistrés
        FichiersPreferences.charger(auth.getProfils());
        FichiersGroupes fichiersGroupes = new FichiersGroupes(NOM_FICHIER_GROUPES, NOM_FICHIER_MEMBRES);
        fichiersGroupes.charger(auth.getProfils());
        FichiersHistorique.charger(auth.getProfils());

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
                        try // le bouton retour ramène à ce menu
                        {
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
                                        try // le bouton retour ramène à ce menu
                                        {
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
                                                    fichiersGroupes.sauvegarder(auth.getProfils().values()); // groupes gardés pour la prochaine fois
                                                    authC.deconnexion();
                                                    deconnexion = true;
                                                    break;
                                                }
                                                case 10: // Quitter directement l'application
                                                {
                                                    fichiersGroupes.sauvegarder(auth.getProfils().values());
                                                    authC.deconnexion();
                                                    deconnexion = true;
                                                    exit = true;
                                                    exitAll = true;
                                                    accueilV.afficherAuRevoir();
                                                    break;
                                                }
                                            }
                                        }
                                        catch (RetourException e)
                                        {
                                            System.out.println("Retour au menu.");
                                        }
                                    }
                                    break;
                                }
                                case 2 : // Inscription
                                {
                                    authC.inscription();
                                    break;
                                }
                                case 3 : // Sans compte : consultation et recherches seulement
                                {
                                    boolean finInvite = false;
                                    while (!finInvite)
                                    {
                                        try
                                        {
                                            switch (accueilV.afficherMenuInvite())
                                            {
                                                case 1: planV.afficherPlan(plan); break;
                                                case 2: itineraireC.rechercherItineraire(); break;
                                                case 3: itineraireC.rechercherParcours(); break;
                                                case 4: itineraireC.rechercherInfrastructure(); break;
                                                case 5: groupeC.afficherInfosForfaits(); break;
                                                case 7: // Quitter directement l'application
                                                    finInvite = true;
                                                    exit = true;
                                                    exitAll = true;
                                                    accueilV.afficherAuRevoir();
                                                    break;
                                                default: finInvite = true; break;
                                            }
                                        }
                                        catch (RetourException e)
                                        {
                                            System.out.println("Retour au menu.");
                                        }
                                    }
                                    break;
                                }
                                case 4 :// Changement d'utilisateur
                                {
                                    exit = true;
                                    break;
                                }
                                case 5 : // Quitter directement l'application
                                {
                                    exit = true;
                                    exitAll = true;
                                    accueilV.afficherAuRevoir();
                                    break;
                                }
                            }
                        }
                        catch (RetourException e)
                        {
                            System.out.println("Retour au menu.");
                        }
                    }
                    break;
                }
                case 2: // GESTIONNAIRE
                {
                    try
                    {
                        exit = !authC.connexion(); // retour à l'accueil si la connexion échoue
                    }
                    catch (RetourException e)
                    {
                        exit = true; // retour pendant la connexion
                    }
                    if (!exit && !(auth.getProfilActif() instanceof Gestionnaire))
                    {
                        System.out.println("Ce compte n'est pas un compte gestionnaire.");
                        authC.deconnexion();
                        exit = true;
                    }
                    while (!exit)
                    { //permet de faire tourner l'application gestionnaire tant qu'on ne s'est pas déconnecté
                        choix = accueilV.afficherMenuGestionnaire();
                        try // le bouton retour ramène à ce menu
                        {
                            switch (choix)
                            {
                                case 1: planV.afficherPlan(plan); break;
                                case 2: gestionnaireC.modifierEtatPiste(); break;
                                case 3: gestionnaireC.modifierEtatRemontee(); break;
                                case 4: gestionnaireC.modifierEtatInfrastructure(); break;
                                case 5: gestionnaireC.analyserFermeture(); break;
                                case 6: gestionnaireC.consulterSecteurs(); break;
                                case 7: gestionnaireC.consulterHistorique(); break;
                                case 8: gestionnaireC.chargerDomaine(); break; // autre domaine skiable
                                case 9:
                                {
                                    authC.deconnexion();
                                    exit = true;
                                    break;
                                }
                                case 10: // Quitter directement l'application
                                {
                                    authC.deconnexion();
                                    exit = true;
                                    exitAll = true;
                                    accueilV.afficherAuRevoir();
                                    break;
                                }
                            }
                        }
                        catch (RetourException e)
                        {
                            System.out.println("Retour au menu.");
                        }
                    }
                    break;
                }
                case 3: // sortie du programme
                {
                    exitAll = true;
                    fichiersGroupes.sauvegarder(auth.getProfils().values());
                    accueilV.afficherAuRevoir();
                    break;
                }
            }
        }
        sc.close();
    }
}
