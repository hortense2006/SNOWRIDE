package model.groupes;

import java.util.List;
import java.util.UUID;

/**
 * Cette classe représente un membre d'un groupe.
 * Contient ses caractéristiques individuelles, son niveau
 * de glisse et ses éventuelles restrictions.
 * Un membre n'a pas forcément de compte (ex : un enfant).
 */
public class Membre {

    // CONSTANTE : niveaux du plus facile au plus difficile (= couleurs des pistes)
    public static final List<String> NIVEAUX = List.of("VERTE", "BLEUE", "ROUGE", "NOIRE");

    // ATTRIBUTS
    private String idMembre;
    private String nom;
    private String niveau;
    private String typeGlisse;
    private double vitesse;       // 0 = non renseignée
    private boolean enfant;
    private int anneeNaissance;   // 0 = non renseignée (sert aux forfaits)

    // CONSTRUCTEUR n°1
    public Membre(String nom, String niveau, String typeGlisse, boolean enfant) {
        this.idMembre = UUID.randomUUID().toString();
        this.nom = nom;
        this.niveau = normaliserNiveau(niveau);
        this.typeGlisse = typeGlisse;
        this.enfant = enfant;
        this.vitesse = 0;
        this.anneeNaissance = 0;
    }

    // CONSTRUCTEUR n°2 : avec l'année de naissance
    public Membre(String nom, String niveau, String typeGlisse, boolean enfant, int anneeNaissance) {
        this(nom, niveau, typeGlisse, enfant);
        this.anneeNaissance = anneeNaissance;
    }

    // GETTER n°1
    public String getIdMembre() {
        return idMembre;
    }
    // GETTER n°2
    public String getNiveau() {
        return niveau;
    }
    // GETTER n°3
    public String getNom() {
        return nom;
    }
    // GETTER n°4
    public String getTypeGlisse() {
        return typeGlisse;
    }
    // GETTER n°5
    public double getVitesse() {
        return vitesse;
    }
    // GETTER n°6
    public boolean isEnfant() {
        return enfant;
    }
    // GETTER n°7
    public int getAnneeNaissance() {
        return anneeNaissance;
    }
    // SETTER n°1
    public void setVitesse(double vitesse) {
        this.vitesse = vitesse;
    }
    // SETTER n°2
    public void setAnneeNaissance(int anneeNaissance) {
        this.anneeNaissance = anneeNaissance;
    }

    // METHODE n°1 : vrai si le niveau fait partie de NIVEAUX (majuscules ou minuscules)
    public static boolean estNiveauValide(String niveau) {
        return NIVEAUX.contains(normaliserNiveau(niveau));
    }

    // METHODE n°2 : vrai si le membre peut descendre une piste de cette difficulté.
    // Une difficulté vide (remontée) ou un niveau non renseigné ne bloque rien.
    public boolean peutEmprunter(String difficulte) {
        int indexPiste = NIVEAUX.indexOf(normaliserNiveau(difficulte));
        int indexMembre = NIVEAUX.indexOf(niveau);
        if (indexPiste == -1 || indexMembre == -1) {
            return true;
        }
        return indexPiste <= indexMembre;
    }

    // METHODE n°3
    @Override
    public String toString() {
        String texte = nom + " (niveau " + niveau;
        if (enfant) {
            texte += ", enfant";
        }
        return texte + ")";
    }

    // Outil n°1 : met le niveau en majuscules et sans espaces autour (« bleue » -> « BLEUE »)
    private static String normaliserNiveau(String niveau) {
        if (niveau == null) {
            return "";
        }
        return niveau.trim().toUpperCase();
    }
}
