package model.groupes;

/**
 * Une règle de forfait : une catégorie (Enfant, Adulte...) et les années de naissance concernées.
 * Correspond à une ligne du fichier forfaits.txt : categorie;anneeNaissanceMin;anneeNaissanceMax;gratuit
 * Il y a des attributs, un constructeur, 2 getters et une méthode.
 */
public class RegleForfait {

    // ATTRIBUTS
    private String categorie;
    private int anneeMin;
    private int anneeMax;
    private boolean gratuit;

    // CONSTRUCTEUR
    public RegleForfait(String categorie, int anneeMin, int anneeMax, boolean gratuit) {
        this.categorie = categorie;
        this.anneeMin = anneeMin;
        this.anneeMax = anneeMax;
        this.gratuit = gratuit;
    }

    // GETTER n°1
    public String getCategorie() {
        return categorie;
    }
    // GETTER n°2
    public boolean isGratuit() {
        return gratuit;
    }

    // METHODE n°1 : vrai si cette règle s'applique à cette année de naissance
    public boolean concerne(int anneeNaissance) {
        return anneeNaissance >= anneeMin && anneeNaissance <= anneeMax;
    }
}
