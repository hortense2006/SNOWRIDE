package view;

import model.map.Sommet;
import model.secteurs.Secteurs;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Vue du gestionnaire : saisie de l'élément à ouvrir ou fermer,
 * confirmation, résultat de l'analyse d'impact et consultation des secteurs.
 */
public class GestionnaireView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public GestionnaireView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Demande l'identifiant de l'élément à modifier.
     * @param typeElement "piste", "remontée" ou "infrastructure" (pour le message)
     * @return identifiant saisi
     */
    public String saisirIdElement(String typeElement) {
        return lireTexte("Identifiant ou nom de la " + typeElement + " :");
    }

    // METHODE n°2
    /**
     * Demande le nouvel état de l'élément.
     * @return true pour ouvrir, false pour fermer
     */
    public boolean saisirNouvelEtat() {
        return afficherMenu("Nouvel état", new String[]{"Ouvrir", "Fermer"}) == 1;
    }

    // METHODE n°3
    /**
     * Demande la raison de la modification (enregistrée dans l'historique).
     * @return raison saisie
     */
    public String saisirRaison() {
        return lireTexte("Raison de la modification (ex : avalanche, entretien) :");
    }

    // METHODE n°4
    /**
     * Demande une confirmation avant d'appliquer la modification.
     * @param description résumé de l'action à confirmer
     * @return true si le gestionnaire confirme
     */
    public boolean confirmer(String description) {
        return lireOuiNon("Confirmer : " + description + " ?");
    }

    // METHODE n°5
    /**
     * Affiche le résultat de l'analyse d'impact d'une fermeture.
     * @param sommetsInaccessibles points qu'on ne peut plus atteindre
     * @param impasses points d'où l'on ne peut plus repartir
     * @param secteursInaccessibles secteurs devenus inaccessibles
     */
    public void afficherAnalyse(List<Sommet> sommetsInaccessibles, List<Sommet> impasses,
                                List<Secteurs> secteursInaccessibles) {
        afficherMessage("\n===== Analyse d'impact =====");
        afficherListeSommets("Points devenus inaccessibles", sommetsInaccessibles);
        afficherListeSommets("Impasses créées", impasses);
        afficherMessage("Secteurs devenus inaccessibles :");
        if (secteursInaccessibles == null || secteursInaccessibles.isEmpty()) {
            afficherMessage("  aucun");
        } else {
            for (Secteurs s : secteursInaccessibles) {
                afficherMessage("  - " + s.getNom());
            }
        }
    }

    // METHODE n°6
    /**
     * Affiche les secteurs, leur couleur (Welsh-Powell) et leurs voisins.
     * @param secteurs secteurs indexés par nom
     * @param adjacence secteurs voisins de chaque secteur
     */
    public void afficherSecteurs(Map<String, Secteurs> secteurs, Map<String, Set<String>> adjacence) {
        if (secteurs == null || secteurs.isEmpty()) {
            afficherMessage("Aucun secteur chargé.");
            return;
        }
        afficherMessage("\n===== Secteurs du domaine =====");
        for (Secteurs s : secteurs.values()) {
            String couleur = s.getCouleur();
            if (couleur == null || couleur.isEmpty()) {
                couleur = "non colorié";
            }
            afficherMessage("- " + s.getNom() + " [" + couleur + "]");
            afficherMessage("    Points : " + s.getSommets());
            if (adjacence != null && adjacence.containsKey(s.getNom())) {
                String voisins = "";
                for (String nomVoisin : adjacence.get(s.getNom())) {
                    voisins = voisins + nomVoisin + " ";
                }
                afficherMessage("    Voisins : " + voisins);
            }
        }
    }

    // Outil d'affichage
    private void afficherListeSommets(String titre, List<Sommet> sommets) {
        afficherMessage(titre + " :");
        if (sommets == null || sommets.isEmpty()) {
            afficherMessage("  aucun");
            return;
        }
        int caches = 0;
        for (Sommet s : sommets) {
            if (model.map.Plan.estPointFictif(s)) {
                caches++; // points de découpage des pistes, sans intérêt pour le gestionnaire
                continue;
            }
            afficherMessage("  - " + s.getNom() + " (" + (int) s.getAltitude() + " m)");
        }
        if (caches == sommets.size()) {
            afficherMessage("  seulement des portions de piste, aucun point important");
        }
    }

    // chemin d'un fichier de domaine à charger
    public String saisirFichier(String contenu) {
        return lireTexte("Chemin du fichier des " + contenu + " (ex : src/fichiers_textes/domaine_test_" + contenu + ".txt) :");
    }
}
