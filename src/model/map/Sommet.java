package model.map;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/** cette classe représente un point du domaine skiable (intersection entre deux pistes,ou
 * point fictif créé pour le projet)
La classe contient ses caractéristiques et la liste de ses arcs sortants.
 Il y a des attributs,un constructeur, 4 getters, et 4 méthodes, dont 1 à compléter.*/
public class Sommet {
    private String nom;
    private String id;
    private ArrayList<Arc> arcsSortants;
    private double altitude;

    // CONSTRUCTEUR n°1
    public Sommet(String nom, String id,double altitude) {
        this.nom = nom;
        this.altitude = altitude;
        this.id = id;
        this.arcsSortants = new ArrayList<>();
    }

    // GETTER n°1
    public String getId() {
        return id;
    }

    // GETTER n°2
    public String getNom(){
        return nom;
    }

    // GETTER n°3
    public double getAltitude() {
        return altitude;
    }
    // GETTER n°4
    public List<Arc> getArcsSortants() {
        return this.arcsSortants;
    }

    // METHODE n°1
    public void ajouterArcSortant(Arc arc) {
        this.arcsSortants.add(arc);
    }
    // METHODE n°2
    public void retirerArcSortant(Arc arc) {
        this.arcsSortants.remove(arc);
    }
    // METHODE n°3
    public String toString() { //afficher détail
        return "Sommet: " + nom + "(altitude : " + altitude + ")";
    }
    // METHODE n°4 : Chargement des sommets
    public static Map<String, Sommet> chargerSommets(String nomFichier) throws IOException
    {
        Map<String, Sommet> sommets = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nomFichier)))
        {
            String ligne;

            while ((ligne = br.readLine()) != null)
            {
                // Ignorer les commentaires et les lignes vides
                if (ligne.isBlank() || ligne.startsWith("#"))
                {
                    continue;
                }

                String[] elements = ligne.split(";", -1);

                String id = elements[0];
                String nom = elements[1];
                double altitude = Double.parseDouble(elements[2]);
                String type = elements[3];

                Sommet sommet;

                if (type.equals("Piste"))
                {
                    sommet = new Sommet(nom, id, altitude);
                }
                else
                {
                    sommet = new Infrastructure(nom, id, altitude, type);
                }

                sommets.put(id, sommet);
            }
        }

        return sommets;
    }
}