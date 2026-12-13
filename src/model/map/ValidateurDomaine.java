package model.map;

import exceptions.FichierInvalideException;
import model.groupes.Membre;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * vérifie les fichiers d'un domaine avant de le charger
 * une erreur bloquante lève une exception qui donne le fichier et la ligne
 * une erreur non bloquante (piste qui monte) est gardée dans les avertissements
 */
public class ValidateurDomaine {

    // types de sommets acceptés dans le fichier des sommets
    public static final List<String> TYPES_SOMMETS = List.of("PISTE", "SANITAIRE", "SALLE HORS-SAC", "RESTAURATION", "ACCUEIL");
    // types d'arcs acceptés dans le fichier des arcs
    public static final List<String> TYPES_ARCS = List.of("PISTE", "REMONTEE");

    private final List<String> avertissements;
    private final Map<String, Double> altitudes; // id du sommet et son altitude
    private final Set<String> idArcs;

    public ValidateurDomaine() {
        this.avertissements = new ArrayList<>();
        this.altitudes = new HashMap<>();
        this.idArcs = new HashSet<>();
    }

    public List<String> getAvertissements() {
        return avertissements;
    }

    // vérifie tout le domaine d'un coup, le fichier des secteurs peut être null
    public void validerDomaine(String fichierSommets, String fichierArcs, String fichierSecteurs) {
        validerSommets(fichierSommets);
        validerArcs(fichierArcs);
        if (fichierSecteurs != null) {
            validerSecteurs(fichierSecteurs);
        }
    }

    // format : id;nom;altitude_m;type
    public void validerSommets(String fichier) {
        altitudes.clear();
        List<String[]> lignes = lire(fichier);
        for (String[] l : lignes) {
            int num = Integer.parseInt(l[0]);
            String[] e = l[1].split(";", -1);
            if (e.length < 4) {
                throw new FichierInvalideException(fichier, num, "ligne incomplète, 4 colonnes attendues");
            }
            String id = e[0].trim();
            if (id.isEmpty()) {
                throw new FichierInvalideException(fichier, num, "identifiant vide");
            }
            if (altitudes.containsKey(id)) {
                throw new FichierInvalideException(fichier, num, "identifiant " + id + " en double");
            }
            double altitude = lireNombre(e[2], fichier, num, "altitude");
            if (altitude < 0) {
                throw new FichierInvalideException(fichier, num, "altitude négative");
            }
            if (!TYPES_SOMMETS.contains(e[3].trim().toUpperCase())) {
                throw new FichierInvalideException(fichier, num, "type de sommet inconnu : " + e[3].trim());
            }
            altitudes.put(id, altitude);
        }
    }

    // format : id;infrastructure;type;depart;arrivee;distance_m;etat;difficulte;statut
    // à appeler après validerSommets
    public void validerArcs(String fichier) {
        idArcs.clear();
        int sansDistance = 0;
        List<String[]> lignes = lire(fichier);
        for (String[] l : lignes) {
            int num = Integer.parseInt(l[0]);
            String[] e = l[1].split(";", -1);
            if (e.length < 8) {
                throw new FichierInvalideException(fichier, num, "ligne incomplète, au moins 8 colonnes attendues");
            }
            String id = e[0].trim();
            if (id.isEmpty()) {
                throw new FichierInvalideException(fichier, num, "identifiant vide");
            }
            if (!idArcs.add(id)) {
                throw new FichierInvalideException(fichier, num, "identifiant " + id + " en double");
            }
            String type = e[2].trim().toUpperCase();
            if (!TYPES_ARCS.contains(type)) {
                throw new FichierInvalideException(fichier, num, "type d'arc inconnu : " + e[2].trim());
            }
            String depart = e[3].trim();
            String arrivee = e[4].trim();
            if (!altitudes.containsKey(depart)) {
                throw new FichierInvalideException(fichier, num, "sommet de départ " + depart + " inexistant");
            }
            if (!altitudes.containsKey(arrivee)) {
                throw new FichierInvalideException(fichier, num, "sommet d'arrivée " + arrivee + " inexistant");
            }
            if (e[5].trim().isEmpty()) {
                sansDistance++; // sans longueur, l'arc ne peut pas servir aux calculs de distance et de durée
            } else {
                double distance = lireNombre(e[5], fichier, num, "distance");
                if (distance <= 0) {
                    throw new FichierInvalideException(fichier, num, "distance nulle ou négative");
                }
            }
            String etat = e[6].trim().toLowerCase();
            if (!etat.equals("true") && !etat.equals("false")) {
                throw new FichierInvalideException(fichier, num, "état invalide (true ou false attendu)");
            }
            if (type.equals("PISTE")) {
                String niveau = e[7].trim().toUpperCase();
                if (!Membre.NIVEAUX.contains(niveau)) {
                    throw new FichierInvalideException(fichier, num, "niveau de piste inconnu : " + e[7].trim());
                }
                // une piste qui monte n'est pas bloquante, on prévient seulement
                if (altitudes.get(arrivee) > altitudes.get(depart)) {
                    avertissements.add(fichier + ", ligne " + num + " : la piste " + id + " arrive plus haut qu'elle ne part");
                }
            }
        }
        if (sansDistance > 0) {
            avertissements.add(fichier + " : " + sansDistance + " arc(s) sans distance, les itinéraires qui les utilisent ne pourront pas être calculés");
        }
    }

    // format : nomSecteur;couleur;sommets;arcsAssocies
    // à appeler après validerSommets et validerArcs
    public void validerSecteurs(String fichier) {
        List<String[]> lignes = lire(fichier);
        for (String[] l : lignes) {
            int num = Integer.parseInt(l[0]);
            String[] e = l[1].split(";", -1);
            if (e.length != 4) {
                throw new FichierInvalideException(fichier, num, "ligne incomplète, 4 colonnes attendues");
            }
            for (String idSommet : e[2].split(",")) {
                if (!idSommet.isBlank() && !altitudes.containsKey(idSommet.trim())) {
                    throw new FichierInvalideException(fichier, num, "le secteur contient le sommet inexistant " + idSommet.trim());
                }
            }
            for (String idArc : e[3].split(",")) {
                if (!idArc.isBlank() && !idArcs.contains(idArc.trim())) {
                    throw new FichierInvalideException(fichier, num, "le secteur contient l'arc inexistant " + idArc.trim());
                }
            }
        }
    }

    // outil : lit les lignes utiles du fichier avec leur numéro, sans commentaires ni lignes vides
    private List<String[]> lire(String fichier) {
        if (fichier == null || !new File(fichier).exists()) {
            throw new FichierInvalideException(String.valueOf(fichier), 0, "fichier introuvable");
        }
        List<String[]> lignes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            int num = 0;
            while ((ligne = br.readLine()) != null) {
                num++;
                if (ligne.isBlank() || ligne.trim().startsWith("#")) {
                    continue;
                }
                lignes.add(new String[]{String.valueOf(num), ligne});
            }
        } catch (IOException e) {
            throw new FichierInvalideException(fichier, 0, "lecture impossible");
        }
        if (lignes.isEmpty()) {
            throw new FichierInvalideException(fichier, 0, "le fichier est vide");
        }
        return lignes;
    }

    // outil : lit un nombre ou lève une erreur claire
    private double lireNombre(String texte, String fichier, int num, String champ) {
        try {
            return Double.parseDouble(texte.trim());
        } catch (NumberFormatException ex) {
            throw new FichierInvalideException(fichier, num, champ + " invalide : " + texte.trim());
        }
    }
}
