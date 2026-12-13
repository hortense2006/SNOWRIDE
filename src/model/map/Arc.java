package model.map;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**Le fichier Arc représente les liaisons.
 *Une succession d'arcs peut représenter une piste, ou une remontée.
 *Il définit les caractéristiques communes aux segments de pistes
 * et de remontées mécaniques.
 * Cette classe contient des attributs, un constructeur, 5 getters, un setter, et une méthode
 * permettant de charger les arcs (A COMPLETER)*/
public abstract class Arc {

    //ATTRIBUTS
    private String idArc;
    private final Sommet depart;
    private final Sommet arrivee;
    private double distance;
    private boolean etat; //ouvert ou fermé
    private double duree;

    // CONSTRUCTEUR
    public Arc(String idArc, Sommet depart, Sommet arrivee, double distance,boolean etat, double duree) {
        this.idArc = idArc;
        this.depart = depart;
        this.arrivee = arrivee;
        this.distance = distance;
        this.etat = etat;
        this.duree = duree;
    }

    //GETTER n°1
    public String getIdArc() {
        return idArc;
    }
    //GETTER n°2
    public Sommet getDepart() {
        return depart;
    }
    // GETTER n°3
    public Sommet getArrivee() {
        return arrivee;
    }
    // GETTER n°4
    public double getDistance() {
        return distance;
    }
    // GETTER n°5
    public boolean isEtat() {
        return etat;
    }
    // GETTER n°6
    public void setEtat(boolean etat) {
        this.etat = etat;
    }
    // GETTER n°7
    public double getDuree() {
        return duree;
    }
    // setter n°2 : sert quand la durée est calculée après le chargement
    public void setDuree(double duree) {
        this.duree = duree;
    }

    // METHODE n°1 : Chargement des arcs
    public static HashMap<String, Arc> chargerArcs(String nomFichier, Map<String, Sommet> sommets) throws IOException
    {
        HashMap<String, Arc> arcs = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nomFichier)))
        {
            String ligne;
            while ((ligne = br.readLine()) != null)
            {
                // Ignorer les commentaires et les lignes vides
                if (ligne.isBlank() || ligne.startsWith("#")) {continue;}
                String[] elements = ligne.split(";", -1);
                String id = elements[0];
                String nom = elements[1];
                String type = elements[2];
                Sommet depart = sommets.get(elements[3]);
                Sommet arrivee = sommets.get(elements[4]);
                double distance = elements[5].isEmpty()
                        ? Double.NaN
                        : Double.parseDouble(elements[5]);

                boolean etat = Boolean.parseBoolean(elements[6]);
                String difficulte = elements[7];

                // Donnee non renseignee dans le fichier
                double duree = Double.NaN;

                // Verification de l'existence des sommets
                if (depart == null || arrivee == null)
                {
                    throw new IOException("Sommets introuvables pour " + id);
                }

                Arc arc;

                if (type.equals("PISTE"))
                {
                    arc = new SegmentPiste(id, depart, arrivee, distance, etat, duree, difficulte, nom, "INCONNU");
                }
                else if (type.equals("REMONTEE"))
                {
                    arc = new SegmentRemontee(id, depart, arrivee, distance, etat, duree, "INCONNU", nom, -1);
                }
                else
                {
                    throw new IOException("Type d'arc inconnu : " + type);
                }

                arcs.put(id, arc);

                // Ajout de l'arc aux arcs sortants du sommet
                depart.ajouterArcSortant(arc);
            }
        }

        return arcs;
    }
}
