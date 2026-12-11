package model.gestion;

import java.time.LocalDate;

/** Cette classe représente une modification de l'état du domaine skiable.
 * Elle enregistre sa date, son auteur, l'élément concerné
 * et la raison éventuelle de la modification.
 * On y conserve aussi l'historique des modifications.
 */
public class Modification {

    // ATTRIBUTS
    private LocalDate date;
    private String auteur;
    private String element;
    private String raison;

    // CONSTRUCTEUR
    public Modification(LocalDate date, String auteur, String element, String raison) {
        this.date = date;
        this.auteur = auteur;
        this.element = element;
        this.raison = raison;
    }
}
