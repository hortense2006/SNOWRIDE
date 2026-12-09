package view;

import model.gestion.Modification;

import java.util.List;
import java.util.Scanner;

/**
 * Vue de l'historique des modifications faites par le gestionnaire.
 */
public class HistoriqueView extends ConsoleView {

    // CONSTRUCTEUR
    /**
     * @param sc scanner partagé
     */
    public HistoriqueView(Scanner sc) {
        super(sc);
    }

    // METHODE n°1
    /**
     * Affiche les modifications de la plus ancienne à la plus récente
     * (signature utilisée par le Main).
     * Chaque ligne s'appuie sur Modification.toString().
     * @param modifications historique du gestionnaire
     */
    public void afficherHistorique(List<Modification> modifications) {
        afficherMessage("\n===== Historique des modifications =====");
        if (modifications == null || modifications.isEmpty()) {
            afficherMessage("Aucune modification enregistrée.");
            return;
        }
        int numero = 1;
        for (Modification m : modifications) {
            afficherMessage(" " + numero + ". " + m);
            numero++;
        }
    }
}
