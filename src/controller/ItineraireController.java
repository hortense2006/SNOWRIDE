package controller;

import model.itineraire.RechercheItineraire;
import model.itineraire.RechercheParcours;
import model.map.Plan;
import model.map.Sommet;
import model.map.Arc;
import model.groupes.Groupe;
import java.util.List;

public class ItineraireController {

    // ATTRIBUTS
    private Plan plan;
    private RechercheItineraire rechercheItineraire;
    private RechercheParcours rechercheParcours;

    // CONSTRUCTEUR
    public ItineraireController(Plan plan) {
        this.plan = plan;
    }
    // METHODE n°1
    public List<Arc> rechercherItineraire(
            Sommet depart, Sommet arrivee,
            String niveau, String typeGlisse, Groupe g) {

        this.rechercheItineraire = new RechercheItineraire(
                plan, depart, arrivee, niveau, typeGlisse);

        return rechercheItineraire.rechercherItineraire(g);
    }
}
