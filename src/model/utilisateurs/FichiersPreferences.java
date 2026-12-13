package model.utilisateurs;

import exceptions.ExceptionPersonnalisable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;

/**
 * garde le niveau et le type de glisse des usagers d'une connexion à l'autre
 * format : idProfil;niveau;typeGlisse
 */
public class FichiersPreferences {

    public static final String NOM_FICHIER = "src/fichiers_textes/preferences.txt";

    // remet le niveau et le type de glisse dans chaque usager
    public static void charger(Map<String, Profil> profils) {
        if (!new File(NOM_FICHIER).exists()) {
            return; // aucune préférence enregistrée pour l'instant
        }
        try (BufferedReader br = new BufferedReader(new FileReader(NOM_FICHIER))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                if (ligne.isBlank() || ligne.startsWith("#")) {
                    continue;
                }
                String[] e = ligne.split(";", -1);
                if (e.length != 3) {
                    continue;
                }
                Profil p = profils.get(e[0].trim());
                if (p instanceof Usager) {
                    Usager u = (Usager) p;
                    if (!e[1].isBlank()) u.setNiveau(e[1].trim());
                    if (!e[2].isBlank()) u.setTypeGlisse(e[2].trim());
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de lire les préférences : " + e.getMessage());
        }
    }

    // écrit les préférences de tous les usagers
    public static void sauvegarder(Collection<Profil> profils) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(NOM_FICHIER, false))) {
            for (Profil p : profils) {
                if (p instanceof Usager) {
                    Usager u = (Usager) p;
                    bw.write(u.getIdProfil() + ";" + vide(u.getNiveau()) + ";" + vide(u.getTypeGlisse()));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible d'écrire les préférences : " + e.getMessage());
        }
    }

    // outil : évite d'écrire null dans le fichier
    private static String vide(String texte) {
        return texte == null ? "" : texte;
    }
}
