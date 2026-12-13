package model.groupes;

import exceptions.ExceptionPersonnalisable;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * description des forfaits de la station : pour qui, ce qu'ils donnent et leur prix
 * les infos sont dans un fichier texte pour être changées chaque saison sans toucher au code
 * format : section;nom;pour qui;ce que donne le forfait;prix
 */
public class InfosForfaits {

    public static final String NOM_FICHIER = "src/fichiers_textes/infos_forfaits.txt";

    // une ligne du fichier
    public static class Info {
        private final String section;
        private final String nom;
        private final String pourQui;
        private final String acces;
        private final String prix;

        public Info(String section, String nom, String pourQui, String acces, String prix) {
            this.section = section;
            this.nom = nom;
            this.pourQui = pourQui;
            this.acces = acces;
            this.prix = prix;
        }
        public String getSection() { return section; }
        public String getNom() { return nom; }
        public String getPourQui() { return pourQui; }
        public String getAcces() { return acces; }
        public String getPrix() { return prix; }
    }

    private final List<Info> infos;

    public InfosForfaits() {
        this.infos = new ArrayList<>();
    }

    public List<Info> getInfos() {
        return infos;
    }

    // lecture du fichier en utf 8 pour garder les accents et le caractères spéciaux
    public void charger(String nomFichier) {
        infos.clear();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(nomFichier), StandardCharsets.UTF_8))) {
            String ligne;
            int num = 0;
            while ((ligne = br.readLine()) != null) {
                num++;
                if (ligne.isBlank() || ligne.trim().startsWith("#")) {
                    continue;
                }
                String[] e = ligne.split(";", -1);
                if (e.length != 5) {
                    throw new ExceptionPersonnalisable(nomFichier + ", ligne " + num + " : 5 colonnes attendues.");
                }
                infos.add(new Info(e[0].trim(), e[1].trim(), e[2].trim(), e[3].trim(), e[4].trim()));
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de lire " + nomFichier);
        }
    }

    // prix d'une catégorie (Enfant, Adulte, Senior), null si on ne la connaît pas
    public String prixPour(String categorie) {
        for (Info i : infos) {
            if (i.getNom().equalsIgnoreCase(categorie)) {
                return i.getPrix();
            }
        }
        return null;
    }

    // version courte du prix : la journée et les 6 jours
    public String prixCourt(String categorie) {
        String prix = prixPour(categorie);
        if (prix == null) {
            return null;
        }
        StringBuilder court = new StringBuilder();
        for (String morceau : prix.split("\\|")) {
            String m = morceau.trim();
            if (m.startsWith("1 jour ") || m.startsWith("6 jours ")) {
                court.append(court.length() == 0 ? "" : ", ").append(m);
            }
        }
        return court.length() == 0 ? prix : court.toString();
    }
}
