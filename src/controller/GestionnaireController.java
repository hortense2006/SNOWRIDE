package controller;

import exceptions.ExceptionPersonnalisable;
import model.gestion.AnalyseFermeture;
import model.gestion.FichiersHistorique;
import model.gestion.Modification;
import model.map.*;
import model.secteurs.SecteursModel;
import model.utilisateurs.Authentification;
import model.utilisateurs.Gestionnaire;
import model.utilisateurs.Profil;
import view.GestionnaireView;
import view.PlanView;
import view.HistoriqueView;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Contrôleur du gestionnaire : ouverture et fermeture des pistes, remontées
 * et infrastructures, analyse d'impact, secteurs et historique.
 * Déroulé d'une fermeture (cf. rapport) : choix de l'élément, analyse d'impact,
 * confirmation, puis application dans le Plan.
 */
public class GestionnaireController {

    // ATTRIBUTS
    private final Plan plan;
    private final AnalyseFermeture analyse;
    private final SecteursModel secteursModel;
    private final Authentification auth;
    private final GestionnaireView view;
    private final HistoriqueView historiqueView;

    // CONSTRUCTEUR
    /**
     * @param plan plan du domaine
     * @param analyse modèle d'analyse des conséquences d'une fermeture
     * @param secteursModel modèle des secteurs (adjacence, Welsh-Powell)
     * @param auth session active (pour récupérer le gestionnaire)
     * @param view vue du gestionnaire
     * @param historiqueView vue de l'historique
     */
    public GestionnaireController(Plan plan, AnalyseFermeture analyse, SecteursModel secteursModel, Authentification auth, GestionnaireView view, HistoriqueView historiqueView) {
        this.plan = plan;
        this.analyse = analyse;
        this.secteursModel = secteursModel;
        this.auth = auth;
        this.view = view;
        this.historiqueView = historiqueView;
    }

    // METHODE n°1
    /** Cas d'utilisation « Modifier l'état d'une piste ». */
    public void modifierEtatPiste() {
        String id = choisirPiste(); // choix dans la liste des pistes
        if (!pisteExiste(id)) {
            view.afficherErreur("Aucune piste « " + id + " » dans le domaine.");
            return;
        }
        modifierEtat("la piste", id);
    }

    // METHODE n°2
    /** Cas d'utilisation « Modifier l'état d'une remontée ». */
    public void modifierEtatRemontee() {
        String id = choisirRemontee(); // choix dans la liste des remontées
        if (!remonteeExiste(id)) {
            view.afficherErreur("Aucune remontée « " + id + " » dans le domaine.");
            return;
        }
        modifierEtat("la remontée", id);
    }

    // METHODE n°3
    /** Cas d'utilisation « Modifier l'état d'une infrastructure ». */
    public void modifierEtatInfrastructure() {
        String id = choisirInfrastructure(); // choix dans la liste des services
        Sommet s = plan.getSommet(id);
        if (!(s instanceof Infrastructure)) {
            view.afficherErreur("Aucune infrastructure « " + id + " » dans le domaine.");
            return;
        }
        modifierEtat("l'infrastructure", id);
    }

    // METHODE n°4
    /**
     * Cas d'utilisation « Analyser les conséquences d'une fermeture » :
     * simulation sans rien modifier.
     */
    public void analyserFermeture() {
        String id = view.afficherMenu("Analyser la fermeture de", new String[]{"Une piste", "Une remontée"}) == 1
                ? choisirPiste() : choisirRemontee();
        afficherAnalyse(id);
    }

    // METHODE n°5
    /** Cas d'utilisation « Consulter les secteurs ». */
    public void consulterSecteurs() {
        try {
            secteursModel.welshPowell();
            view.afficherSecteurs(secteursModel.getSecteurs(), secteursModel.getAdjacence());
        } catch (IOException e) {
            view.afficherErreur("Impossible de lire le fichier des secteurs : " + e.getMessage());
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur("Impossible de charger les secteurs : " + e.getMessage());
        }
    }

    // METHODE n°6
    /** Cas d'utilisation « Consulter l'historique des modifications ». */
    public void consulterHistorique() {
        Profil p = auth.getProfilActif();
        if (!(p instanceof Gestionnaire)) {
            view.afficherErreur("Aucun gestionnaire connecté.");
            return;
        }
        historiqueView.afficherHistorique(((Gestionnaire) p).getModifications());
    }

    // Outil n°1 : déroulé commun ouverture/fermeture
    private void modifierEtat(String libelle, String id) {
        boolean ouvrir = view.saisirNouvelEtat();
        if (!ouvrir) {
            afficherAnalyse(id); // le gestionnaire voit l'impact avant de confirmer
        }
        String raison = view.saisirRaison();
        String action;
        if (ouvrir) {
            action = "ouvrir " + libelle + " " + id;
        } else {
            action = "fermer " + libelle + " " + id;
        }
        if (!view.confirmer(action)) {
            view.afficherMessage("Modification annulée.");
            return;
        }
        try {
            plan.modifierEtatInfrastructure(id, ouvrir);
            // Création et ajout de la modification
            Modification modif = new Modification(LocalDate.now(),auth.getProfilActif().getIdProfil(),id,raison);
            ((Gestionnaire) auth.getProfilActif()).ajouterModification(modif);
            FichiersHistorique.ajouter(modif);   // historique gardé dans un fichier
            SauvegardeDomaine.sauvegarder(plan); // état retrouvé au prochain lancement
            view.afficherMessage("Modification enregistrée : " + action + " (" + raison + ").");
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // Outil n°2 : lance l'analyse d'impact et l'affiche
    private void afficherAnalyse(String id) {
        try {
            analyse.analyserFermeture(id);
            view.afficherAnalyse(analyse.getSommetInaccessibles(), analyse.getImpasse(), analyse.getSecteursInaccessibles());
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // Outil n°3 : vrai si au moins un segment appartient à cette piste
    private boolean pisteExiste(String id) {
        if (plan.getArcs() == null) return false;
        for (Arc a : plan.getArcs().values()) {
            if (a instanceof SegmentPiste && id.equalsIgnoreCase(((SegmentPiste) a).getIdPiste())) {
                return true;
            }
        }
        return false;
    }

    // Outil n°4 : vrai si au moins un segment appartient à cette remontée
    private boolean remonteeExiste(String id) {
        if (plan.getArcs() == null) return false;
        for (Arc a : plan.getArcs().values()) {
            if (a instanceof SegmentRemontee && id.equalsIgnoreCase(((SegmentRemontee) a).getIdRemontee())) {
                return true;
            }
        }
        return false;
    }

    // methode n°7
    // cas d'utilisation charger un domaine skiable
    public void chargerDomaine() {
        String fichierSommets = view.saisirFichier("sommets");
        String fichierArcs = view.saisirFichier("arcs");
        // on vérifie les fichiers avant de toucher au domaine actuel
        ValidateurDomaine validateur = new ValidateurDomaine();
        try {
            validateur.validerSommets(fichierSommets);
            validateur.validerArcs(fichierArcs);
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur("Domaine non chargé, " + e.getMessage());
            return;
        }
        for (String avertissement : validateur.getAvertissements()) {
            view.afficherMessage("Avertissement : " + avertissement);
        }
        try {
            plan.chargerDomaine(fichierSommets, fichierArcs);
            SauvegardeDomaine.charger(plan);
            view.afficherMessage("Domaine chargé : " + plan.getPlanAussois().size() + " points et "
                    + plan.getArcs().size() + " arcs.");
        } catch (IOException | ExceptionPersonnalisable e) {
            view.afficherErreur("Domaine non chargé : " + e.getMessage());
        }
    }

    // outil : choix d'une piste dans la liste, renvoie son nom
    private String choisirPiste() {
        java.util.TreeMap<String, java.util.List<SegmentPiste>> pistes = plan.getPistes();
        java.util.List<String> noms = new java.util.ArrayList<>(pistes.keySet());
        java.util.List<String> libelles = new java.util.ArrayList<>();
        for (String nom : noms) {
            libelles.add(PlanView.libelle(nom, pistes.get(nom)));
        }
        return noms.get(view.choisirDansListe("Choisissez une piste", libelles));
    }

    // outil : choix d'une remontée dans la liste, renvoie son nom
    private String choisirRemontee() {
        java.util.TreeMap<String, java.util.List<SegmentRemontee>> remontees = plan.getRemontees();
        java.util.List<String> noms = new java.util.ArrayList<>(remontees.keySet());
        java.util.List<String> libelles = new java.util.ArrayList<>();
        for (String nom : noms) {
            libelles.add(PlanView.libelle(nom, remontees.get(nom)));
        }
        return noms.get(view.choisirDansListe("Choisissez une remontée", libelles));
    }

    // outil : choix d'un service dans la liste, renvoie son identifiant
    private String choisirInfrastructure() {
        java.util.List<Infrastructure> infras = plan.getInfrastructures();
        java.util.List<String> libelles = new java.util.ArrayList<>();
        for (Infrastructure i : infras) {
            libelles.add(i.getType() + " : " + i.getNom() + "  [" + (i.isEtat() ? "ouvert" : "FERMÉ") + "]");
        }
        return infras.get(view.choisirDansListe("Choisissez un service", libelles)).getId();
    }
}
