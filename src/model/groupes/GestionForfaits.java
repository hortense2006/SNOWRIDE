package model.groupes;

import exceptions.ExceptionPersonnalisable;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Cette classe indique, pour chaque membre d'un groupe, quel forfait il lui faut
 * selon son année de naissance (extension EF-F5 du livrable 1).
 * Elle ne fait qu'informer : l'application ne vend pas de forfaits.
 *
 * Les règles changent chaque saison : elles sont lues dans un fichier texte
 * (méthode chargerRegles). Par défaut, on utilise les règles d'Aussois 2026-2027.
 * Il y a des constantes, un attribut, un constructeur, un getter, 5 méthodes et un outil privé.
 */
public class GestionForfaits {

    // CONSTANTES : Pass Famille+ = au moins 2 adultes et 2 enfants ou adolescents
    public static final int ANNEE_SAISON = 2026;
    public static final int AGE_ADULTE = 18;
    public static final int NB_ADULTES_FAMILLE = 2;
    public static final int NB_JEUNES_FAMILLE = 2;

    // ATTRIBUT
    private ArrayList<RegleForfait> regles;

    // CONSTRUCTEUR : règles par défaut (Aussois, saison 2026-2027)
    public GestionForfaits() {
        this.regles = new ArrayList<RegleForfait>();
        regles.add(new RegleForfait("Gratuit (né en 2022 ou après)", 2022, 9999, true));
        regles.add(new RegleForfait("Enfant", 2015, 2021, false));
        regles.add(new RegleForfait("Adulte", 1963, 2014, false));
        regles.add(new RegleForfait("Senior", 1952, 1962, false));
        regles.add(new RegleForfait("Gratuit (né en 1951 ou avant)", 0, 1951, true));
    }

    // GETTER n°1 : nombre de règles chargées
    public int getNbRegles() {
        return regles.size();
    }

    // METHODE n°1 : LECTURE du fichier texte, on découpe chaque ligne avec split(";")
    // Format : categorie;anneeNaissanceMin;anneeNaissanceMax;gratuit
    public void chargerRegles(String nomFichier) throws IOException {
        ArrayList<RegleForfait> nouvelles = new ArrayList<RegleForfait>();
        int numeroLigne = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(nomFichier))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                ligne = ligne.trim();
                // Ignorer les commentaires et les lignes vides
                if (ligne.isEmpty() || ligne.startsWith("#")) {
                    continue;
                }
                String[] elements = ligne.split(";", -1);
                if (elements.length != 4) {
                    throw new ExceptionPersonnalisable(nomFichier + ", ligne " + numeroLigne + " : 4 colonnes attendues.");
                }
                try {
                    String categorie = elements[0].trim();
                    int anneeMin = Integer.parseInt(elements[1].trim());
                    int anneeMax = Integer.parseInt(elements[2].trim());
                    boolean gratuit = Boolean.parseBoolean(elements[3].trim());
                    nouvelles.add(new RegleForfait(categorie, anneeMin, anneeMax, gratuit));
                } catch (NumberFormatException e) {
                    throw new ExceptionPersonnalisable(nomFichier + ", ligne " + numeroLigne + " : année invalide.");
                }
            }
        }
        if (nouvelles.isEmpty()) {
            throw new ExceptionPersonnalisable("Le fichier " + nomFichier + " ne contient aucune règle.");
        }
        this.regles = nouvelles;
    }

    // METHODE n°2 : catégorie de forfait du membre
    public String categorieForfait(Membre m) {
        RegleForfait r = trouverRegle(m);
        if (r == null) {
            return "Inconnue (année de naissance non renseignée)";
        }
        return r.getCategorie();
    }

    // METHODE n°3 : vrai si le membre doit payer un forfait (par prudence, vrai si on ne sait pas)
    public boolean besoinForfait(Membre m) {
        RegleForfait r = trouverRegle(m);
        if (r == null) {
            return true;
        }
        return !r.isGratuit();
    }

    // METHODE n°4 : catégorie de forfait de chaque membre du groupe
    // LinkedHashMap : garde l'ordre des membres du groupe pour l'affichage
    public LinkedHashMap<Membre, String> forfaitsDuGroupe(Groupe g) {
        LinkedHashMap<Membre, String> resultat = new LinkedHashMap<Membre, String>();
        if (g == null) {
            return resultat;
        }
        for (Membre m : g.getMembres()) {
            resultat.put(m, categorieForfait(m));
        }
        return resultat;
    }

    // METHODE n°5 : vrai si le groupe peut bénéficier du Pass Famille+
    // Un membre compte comme « jeune » s'il est marqué enfant ou s'il a moins de 18 ans cette saison.
    public boolean eligiblePassFamille(Groupe g) {
        if (g == null) {
            return false;
        }
        int adultes = 0;
        int jeunes = 0;
        for (Membre m : g.getMembres()) {
            boolean jeune = m.isEnfant();
            if (m.getAnneeNaissance() > 0 && ANNEE_SAISON - m.getAnneeNaissance() < AGE_ADULTE) {
                jeune = true;
            }
            if (jeune) {
                jeunes++;
            }
            else {
                adultes++;
            }
        }
        return adultes >= NB_ADULTES_FAMILLE && jeunes >= NB_JEUNES_FAMILLE;
    }

    // Outil n°1 : règle qui correspond à l'année de naissance du membre (null si inconnue)
    private RegleForfait trouverRegle(Membre m) {
        if (m == null || m.getAnneeNaissance() <= 0) {
            return null;
        }
        for (RegleForfait r : regles) {
            if (r.concerne(m.getAnneeNaissance())) {
                return r;
            }
        }
        return null;
    }
}
