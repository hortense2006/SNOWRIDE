import model.map.*;
import model.secteurs.*;
import controller.*;
import view.*;
import model.utilisateurs.*;
import java.io.IOException;
import java.util.List;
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
        FichiersProfil f = new FichiersProfil(NOM_FICHIER_USERS);
        Authentification auth = new Authentification(NOM_FICHIER_USERS, null);
        Usager usager = null;

        // INITIALISATION DES VIEWS
        PlanView planV = new PlanView();
        ItineraireView itineraireV = new ItineraireView();
        ConnexionView connexionV = new ConnexionView();
        UsagerView usagerV = new UsagerView();
        GestionnaireView gestionnaireV = new GestionnaireView();
        GroupeView groupeV = new GroupeView();
        HistoriqueView historiqueV = new HistoriqueView();

        // INITIALISATION DES CONTROLLERS
        ItineraireController itineraireC = new ItineraireController(plan);
        AuthentificationController authC = new AuthentificationController(auth,connexionV);
        UsagerController usagerC = new UsagerController();
        GestionnaireController gestionnaireC = new GestionnaireController();
        GroupeController groupeC = new GroupeController();
        while (!exitAll)  //permet de faire tourner l'application sans fin tant que exitAll n'a pas été choisi
        {
            System.out.println("Choisissez votre profil : " +
                    "\n 1. utilisateur" +
                    "\n 2. gestionnaire" +
                    "\n 3. quitter");
            typeUser = sc.nextInt();
            exit = false;
            switch (typeUser)
            {
                case 1: // UTILISATEUR
                {
                    while (!exit)
                    {
                        System.out.println("Que souhaitez-vous faire :");
                        System.out.println("\n 1. Me connecter"+
                                "\n 2. M'inscrire"+
                                "\n 3. Changer de type d'utilisateur");
                        choix = sc.nextInt();
                        sc.nextLine();
                        switch (choix)
                        {
                            case 1 : // Connexion
                            {
                                if (!authC.connexion())
                                {
                                    break;
                                }
                                deconnexion = false;

                                while (!deconnexion)
                                {
                                    System.out.println("Que souhaitez-vous faire :" +
                                            "\n 1. Consulter le domaine skiable" +
                                            "\n 2. Rechercher un itinéraire" +
                                            "\n 3. Rechercher un parcours" +
                                            "\n 4. Rechercher une infrastructure" +
                                            "\n 5. Gérer mes groupes" +
                                            "\n 6. Rechercher un point de rendez-vous" +
                                            "\n 7. Gérer mes forfaits" +
                                            "\n 8. Gérer mon profil" +
                                            "\n 9. Me déconnecter");

                                    choix = sc.nextInt();
                                    sc.nextLine();

                                    switch (choix)
                                    {
                                        case 1: // Consultation du domaine
                                        {
                                            planV.afficherPlan(plan);
                                            break;
                                        }
                                        case 2: // Recherche d'itinéraire
                                        {
                                            System.out.println("Nom du point de départ :");
                                            Sommet depart = plan.getSommet(sc.nextLine());
                                            System.out.println("Nom du point d'arrivée :");
                                            Sommet arrivee = plan.getSommet(sc.nextLine());
                                            Usager usager = (Usager) auth.getProfilActif();
                                            List<Arc> chemin = itineraireC.rechercherItineraire(depart, arrivee, usager.getNiveau(), usager.getTypeGlisse(), null);

                                            itineraireV.afficherItineraire(chemin);
                                            break;
                                        }
                                        case 3: // Recherche de parcours
                                        {
                                            itineraireC.rechercherParcours();
                                            break;
                                        }
                                        case 4: // Recherche d'infrastructure
                                        {
                                            itineraireC.rechercherInfrastructure();
                                            break;
                                        }
                                        case 5: // Gestion des groupes
                                        {
                                            groupeC.gererGroupes();
                                            break;
                                        }
                                        case 6: // Point de rendez-vous
                                        {
                                            groupeC.rechercherPointRendezVous();
                                            break;
                                        }
                                        case 7: // Gestion des forfaits
                                        {
                                            groupeC.gererForfaits();
                                            break;
                                        }
                                        case 8: // Gestion du profil
                                        {
                                            usagerC.modifierProfil();
                                            break;
                                        }
                                        case 9: // Déconnexion
                                        {
                                            auth.deconnexion();
                                            deconnexion = true;
                                            break;
                                        }
                                        default:
                                        {
                                            System.out.println("Choix invalide");
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                            case 2 :
                            {
                                auth.creerCompte(usager);
                                break;
                            }
                            case 3 :// Changement d'utilisateur
                            {
                                exit = true;
                                System.out.println("\n Changement d'utilisateur");
                                sc.nextLine();
                                break;
                            }
                        }
                    }
                    break;
                }
                case 2: // GESTIONNAIRE
                {
                    if (!authC.connexion())// Connexion
                    {
                        break;
                    }
                    while (!exit)
                    { //permet de faire tourner l'application utilisateur tant qu'on a pas demandé de changer de type d'utilisateur
                        System.out.println("Que souhaitez-vous faire :");
                        System.out.println("Que souhaitez-vous faire :" +
                                "\n 1. Consulter le domaine skiable" +
                                "\n 2. Modifier l'état d'une piste" +
                                "\n 3. Modifier l'état d'une remontée" +
                                "\n 4. Modifier l'état d'une infrastructure" +
                                "\n 5. Analyser les conséquences d'une fermeture" +
                                "\n 6. Consulter les secteurs" +
                                "\n 7. Consulter l'historique des modifications" +
                                "\n 8. Me déconnecter");
                        choix = sc.nextInt();
                        sc.nextLine();
                        switch (choix)
                        {
                            case 1:// Affichage du plan
                            {
                                planV.afficherPlan(plan);
                                break;
                            }
                            case 2:
                            {
                                gestionnaireC.modifierEtatPiste();
                                break;
                            }
                            case 3:
                            {
                                gestionnaireC.modifierEtatRemontee();
                                break;
                            }
                            case 4:
                            {
                                gestionnaireC.modifierEtatInfrastructure();
                                break;
                            }
                            case 5:
                            {
                                gestionnaireC.analyserFermeture();
                                break;
                            }
                            case 6:
                            {
                                gestionnaireC.consulterSecteurs();
                                break;
                            }
                            case 7:
                            {
                                Gestionnaire gestionnaire = (Gestionnaire) auth.getProfilActif();

                                historiqueV.afficherHistorique(gestionnaire.getModifications());
                                break;
                            }
                            case 8:
                            {
                                auth.deconnexion();
                                exit = true;
                                break;
                            }
                            default:
                            {
                                System.out.println("Choix invalide");
                                break;
                            }
                        }
                    }
                    break;
                }
                case 3: // sortie du programme
                {
                    exitAll = true;
                    System.out.println("\n Au revoir. ");
                    break;
                }
            }
        }
    }
}