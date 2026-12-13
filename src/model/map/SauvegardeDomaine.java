package model.map;

import exceptions.ExceptionPersonnalisable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.TreeMap;

/**
 * sauvegarde l'état ouvert ou fermé du domaine pour le retrouver au prochain lancement
 * le fichier d'état est rangé à côté du fichier des arcs (ex : arcs.txt donne arcs_etat.txt)
 * une ligne par arc ou infrastructure avec son identifiant et son état
 */
public class SauvegardeDomaine {

    // nom du fichier d'état associé à un fichier d'arcs
    public static String fichierEtat(String fichierArcs) {
        if (fichierArcs.endsWith(".txt")) {
            return fichierArcs.substring(0, fichierArcs.length() - 4) + "_etat.txt";
        }
        return fichierArcs + "_etat";
    }

    // écrit l'état de tous les arcs et de toutes les infrastructures
    public static void sauvegarder(Plan plan) {
        String fichier = fichierEtat(plan.getFichierArcsCourant());
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier, false))) {
            bw.write("# type;id;etat");
            bw.newLine();
            // treemap pour garder un fichier trié et lisible
            for (Arc a : new TreeMap<>(plan.getArcs()).values()) {
                bw.write("ARC;" + a.getIdArc() + ";" + a.isEtat());
                bw.newLine();
            }
            for (Sommet s : new TreeMap<>(plan.getPlanAussois()).values()) {
                if (s instanceof Infrastructure) {
                    bw.write("INFRA;" + s.getId() + ";" + ((Infrastructure) s).isEtat());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de sauvegarder l'état du domaine : " + e.getMessage());
        }
    }

    // relit l'état sauvegardé s'il existe, renvoie false s'il n'y a rien à charger
    public static boolean charger(Plan plan) {
        String fichier = fichierEtat(plan.getFichierArcsCourant());
        if (!new File(fichier).exists()) {
            return false;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                if (ligne.isBlank() || ligne.startsWith("#")) {
                    continue;
                }
                String[] e = ligne.split(";", -1);
                if (e.length != 3) {
                    continue; // ligne abîmée, on l'ignore
                }
                boolean etat = Boolean.parseBoolean(e[2].trim());
                if (e[0].equals("ARC")) {
                    Arc a = plan.getArc(e[1].trim());
                    if (a != null) {
                        a.setEtat(etat);
                    }
                } else if (e[0].equals("INFRA")) {
                    Sommet s = plan.getSommet(e[1].trim());
                    if (s instanceof Infrastructure) {
                        ((Infrastructure) s).setEtat(etat);
                    }
                }
            }
        } catch (IOException e) {
            throw new ExceptionPersonnalisable("impossible de lire l'état du domaine : " + e.getMessage());
        }
        return true;
    }
}
