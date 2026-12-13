package model.gestion;

import exceptions.ExceptionPersonnalisable;
import model.utilisateurs.Gestionnaire;
import model.utilisateurs.Profil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * garde l'historique des modifications dans un fichier
 * format : date;auteur;element;raison
 */
public class FichiersHistorique {

    public static final String NOM_FICHIER = "src/fichiers_textes/historique.txt";

    // ajoute une modification à la fin du fichier
    public static void ajouter(Modification m) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(NOM_FICHIER, true))) {
            bw.write(m.getDate() + ";" + propre(m.getAuteur()) + ";" + propre(m.getElement()) + ";" + propre(m.getRaison()));
            bw.newLine();
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible d'écrire l'historique : " + e.getMessage());
        }
    }

    // redonne à chaque gestionnaire ses anciennes modifications
    public static void charger(Map<String, Profil> profils) {
        if (!new File(NOM_FICHIER).exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(NOM_FICHIER))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                if (ligne.isBlank() || ligne.startsWith("#")) {
                    continue;
                }
                String[] e = ligne.split(";", -1);
                if (e.length != 4) {
                    continue;
                }
                Profil p = profils.get(e[1].trim());
                if (!(p instanceof Gestionnaire)) {
                    continue;
                }
                try {
                    LocalDate date = LocalDate.parse(e[0].trim());
                    ((Gestionnaire) p).ajouterModification(new Modification(date, e[1].trim(), e[2].trim(), e[3].trim()));
                } catch (DateTimeParseException ex) {
                    // date illisible, on ignore la ligne
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de lire l'historique : " + e.getMessage());
        }
    }

    // outil : un point virgule dans la raison casserait le fichier
    private static String propre(String texte) {
        return texte == null ? "" : texte.replace(";", ",");
    }
}
