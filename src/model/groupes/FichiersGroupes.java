package model.groupes;

import exceptions.ExceptionPersonnalisable;
import model.utilisateurs.Profil;
import model.utilisateurs.Usager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * lit et écrit les groupes des usagers et leurs membres
 * groupes.txt : idGroupe;idProfil;nomGroupe
 * membres.txt : idGroupe;nom;niveau;typeGlisse;enfant;anneeNaissance
 */
public class FichiersGroupes {

    // fichiers utilisés par le programme
    public static final String FICHIER_GROUPES = "src/fichiers_textes/groupes.txt";
    public static final String FICHIER_MEMBRES = "src/fichiers_textes/membres.txt";

    private final String fichierGroupes;
    private final String fichierMembres;

    public FichiersGroupes(String fichierGroupes, String fichierMembres) {
        this.fichierGroupes = fichierGroupes;
        this.fichierMembres = fichierMembres;
    }

    // rattache chaque groupe enregistré à son usager
    public void charger(Map<String, Profil> profils) {
        Map<String, Groupe> groupes = new HashMap<>();
        if (new File(fichierGroupes).exists()) {
            for (String[] e : lire(fichierGroupes, 3)) {
                Profil p = profils.get(e[1].trim());
                if (!(p instanceof Usager)) {
                    continue; // groupe d'un compte qui n'existe plus
                }
                Groupe g = new Groupe(e[0].trim(), e[2].trim());
                ((Usager) p).ajouterGroupe(g);
                groupes.put(g.getIdGroupe(), g);
            }
        }
        if (new File(fichierMembres).exists()) {
            for (String[] e : lire(fichierMembres, 6)) {
                Groupe g = groupes.get(e[0].trim());
                if (g == null) {
                    continue;
                }
                int annee = 0;
                try {
                    annee = Integer.parseInt(e[5].trim());
                } catch (NumberFormatException ex) {
                    // année absente, on garde 0
                }
                g.ajouterMembre(new Membre(e[1].trim(), e[2].trim(), e[3].trim(), Boolean.parseBoolean(e[4].trim()), annee));
            }
        }
    }

    // écrit tous les groupes de tous les usagers
    public void sauvegarder(Collection<Profil> profils) {
        try (BufferedWriter bwG = new BufferedWriter(new FileWriter(fichierGroupes, false));
             BufferedWriter bwM = new BufferedWriter(new FileWriter(fichierMembres, false))) {
            for (Profil p : profils) {
                if (!(p instanceof Usager)) {
                    continue;
                }
                for (Groupe g : ((Usager) p).getGroupe()) {
                    bwG.write(g.getIdGroupe() + ";" + p.getIdProfil() + ";" + propre(g.getNomGroupe()));
                    bwG.newLine();
                    for (Membre m : g.getMembres()) {
                        bwM.write(g.getIdGroupe() + ";" + propre(m.getNom()) + ";" + propre(m.getNiveau()) + ";"
                                + propre(m.getTypeGlisse()) + ";" + m.isEnfant() + ";" + m.getAnneeNaissance());
                        bwM.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible d'enregistrer les groupes : " + e.getMessage());
        }
    }

    // outil : lit les lignes qui ont le bon nombre de colonnes
    private java.util.List<String[]> lire(String fichier, int colonnes) {
        java.util.List<String[]> lignes = new java.util.ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                if (ligne.isBlank() || ligne.startsWith("#")) {
                    continue;
                }
                String[] e = ligne.split(";", -1);
                if (e.length == colonnes) {
                    lignes.add(e);
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de lire " + fichier + " : " + e.getMessage());
        }
        return lignes;
    }

    // outil : un point virgule dans un nom casserait le fichier
    private String propre(String texte) {
        return texte == null ? "" : texte.replace(";", ",");
    }
}
