package model.gestion;

import java.time.LocalDate;

/** Cette classe représente une modification de l'état du domaine skiable.
 * Elle enregistre sa date, son auteur, l'élément concerné
 * et la raison éventuelle de la modification.
 * L'historique est la liste des Modification gardée par le Gestionnaire.
 * Il y a des attributs, un constructeur, 4 getters et un toString (utilisé par HistoriqueView).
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

    // GETTER n°1
    public LocalDate getDate() {
        return date;
    }
    // GETTER n°2
    public String getAuteur() {
        return auteur;
    }
    // GETTER n°3
    public String getElement() {
        return element;
    }
    // GETTER n°4
    public String getRaison() {
        return raison;
    }

    // METHODE n°1 : une ligne de l'historique
    @Override
    public String toString() {
        String texte = date + " - " + element + " (par " + auteur + ")";
        if (raison != null && !raison.isBlank()) {
            texte += " : " + raison;
        }
        return texte;
    }
}
