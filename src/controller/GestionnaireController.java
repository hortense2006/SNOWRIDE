package controller;

import exceptions.ExceptionPersonnalisable;
import model.gestion.AnalyseFermeture;
import model.map.Arc;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;
import model.secteurs.SecteursModel;
import model.utilisateurs.Authentification;
import model.utilisateurs.Gestionnaire;
import model.utilisateurs.Profil;
import view.GestionnaireView;
import view.HistoriqueView;

import java.io.IOException;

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
    public GestionnaireController(Plan plan, AnalyseFermeture analyse, SecteursModel secteursModel,
                                  Authentification auth, GestionnaireView view, HistoriqueView historiqueView) {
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
        String id = view.saisirIdElement("piste");
        if (!pisteExiste(id)) {
            view.afficherErreur("Aucune piste « " + id + " » dans le domaine.");
            return;
        }
        modifierEtat("la piste", id);
    }

    // METHODE n°2
    /** Cas d'utilisation « Modifier l'état d'une remontée ». */
    public void modifierEtatRemontee() {
        String id = view.saisirIdElement("remontée");
        if (!remonteeExiste(id)) {
            view.afficherErreur("Aucune remontée « " + id + " » dans le domaine.");
            return;
        }
        modifierEtat("la remontée", id);
    }

    // METHODE n°3
    /** Cas d'utilisation « Modifier l'état d'une infrastructure ». */
    public void modifierEtatInfrastructure() {
        String id = view.saisirIdElement("infrastructure");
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
        String id = view.saisirIdElement("piste ou remontée");
        afficherAnalyse(id);
    }

    // METHODE n°5
    /** Cas d'utilisation « Consulter les secteurs ». */
    public void consulterSecteurs() {
        try {
            if (secteursModel.getSecteurs().isEmpty()) {
                secteursModel.chargerSecteurs();
            }
            secteursModel.construireAdjacence();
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
            // TODO : créer une Modification (date, auteur, élément, raison) et l'ajouter
            // au gestionnaire connecté quand la classe Modification aura son constructeur
            view.afficherMessage("Modification enregistrée : " + action + " (" + raison + ").");
        } catch (ExceptionPersonnalisable e) {
            view.afficherErreur(e.getMessage());
        }
    }

    // Outil n°2 : lance l'analyse d'impact et l'affiche
    private void afficherAnalyse(String id) {
        try {
            analyse.analyserFermeture(id);
            view.afficherAnalyse(analyse.getSommetInaccessibles(), analyse.getImpasse(),
                    analyse.getSecteursInaccessibles());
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
}
