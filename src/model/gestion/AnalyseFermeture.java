package model.gestion;

import exceptions.ExceptionPersonnalisable;
import model.map.Arc;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;
import model.secteurs.Secteurs;
import model.secteurs.SecteursModel;

import java.io.IOException;
import java.util.*;

/**
 * Cette classe analyse les conséquences d'une fermeture sur le domaine, SANS rien modifier :
 * c'est une simulation que le gestionnaire consulte avant de confirmer la fermeture.
 * On identifie les sommets et secteurs devenus inaccessibles à cause de
 * la fermeture d'une piste/remontée ou d'un segment de piste/remontée,
 * ainsi que les impasses (points d'où l'on ne peut plus redescendre au bas de la station).
 *
 * Méthode (cf. livrables 2 et 3) : deux BFS depuis le bas de la station, avant et après la fermeture.
 *  - BFS sur le graphe : sommets atteignables depuis le bas.
 *  - BFS sur le graphe inverse : sommets d'où l'on peut redescendre au bas.
 * Les arcs déjà fermés et les arcs que l'on veut fermer sont ignorés.
 * Complexité : O(S + A) par BFS avec les listes d'adjacence.
 * Il y a des attributs, 3 constructeurs, 3 getters, 3 méthodes et 4 outils privés.
 */
public class AnalyseFermeture {
    // CONSTANTE : identifiant du bas de la station d'Aussois (accueil du front de neige)
    public static final String ID_BAS_STATION = "S01";

    // ATTRIBUTS
    private Plan plan;
    private SecteursModel sm;
    private String idBasStation;
    private List<Sommet> sommetInaccessibles;
    private List<Sommet> impasse;
    private List<Secteurs> secteursInaccessibles;
    private HashMap<String, Boolean> accessiblesAvant; // marquage du BFS avant la fermeture
    private HashMap<String, Boolean> accessiblesApres; // marquage du BFS après la fermeture

    // CONSTRUCTEUR n°1 : sans plan (celui utilisé actuellement dans le Main).
    // Tant que le plan n'est pas donné, l'analyse affiche « Aucun domaine chargé ».
    // Pour que l'analyse fonctionne, il faut écrire dans le Main : new AnalyseFermeture(plan, secteursM)
    public AnalyseFermeture() {
        this(null, null, ID_BAS_STATION);
    }

    // CONSTRUCTEUR n°2 : bas de la station par défaut (S01)
    public AnalyseFermeture(Plan plan, SecteursModel sm) {
        this(plan, sm, ID_BAS_STATION);
    }

    // CONSTRUCTEUR n°3 : pour un domaine dont le bas de la station a un autre identifiant
    public AnalyseFermeture(Plan plan, SecteursModel sm, String idBasStation) {
        this.plan = plan;
        this.sm = sm;
        this.idBasStation = idBasStation;
        this.sommetInaccessibles = new ArrayList<Sommet>();
        this.impasse = new ArrayList<Sommet>();
        this.secteursInaccessibles = new ArrayList<Secteurs>();
        this.accessiblesAvant = null;
        this.accessiblesApres = null;
    }

    // GETTER n°1
    public List<Secteurs> getSecteursInaccessibles() {
        return secteursInaccessibles;
    }
    // GETTER n°2
    public List<Sommet> getImpasse() {
        return impasse;
    }
    // GETTER n°3
    public List<Sommet> getSommetInaccessibles() {
        return sommetInaccessibles;
    }

    // METHODE n°1 : On cherche les sommets inaccessibles et les impasses si on ferme l'élément id.
    // id peut être un segment (ex : A008a), une piste (ex : Cotes) ou une remontée (ex : Grand Jeu).
    // Renvoie les sommets inaccessibles (les impasses sont dans getImpasse()).
    public List<Sommet> rechercherSommets(String id) {
        sommetInaccessibles = new ArrayList<Sommet>();
        impasse = new ArrayList<Sommet>();
        accessiblesAvant = null;
        accessiblesApres = null;

        // Vérifications avant de lancer l'analyse
        if (plan == null || plan.getArcs() == null) {
            throw new ExceptionPersonnalisable("Aucun domaine chargé : analyse impossible.");
        }
        if (id == null || id.isBlank()) {
            throw new ExceptionPersonnalisable("Aucun élément indiqué pour l'analyse.");
        }
        id = id.trim();
        Sommet bas = plan.getSommet(idBasStation);
        if (bas == null) {
            throw new ExceptionPersonnalisable("Le bas de la station (" + idBasStation + ") n'existe pas dans le domaine.");
        }

        ArrayList<Arc> arcsAFermer = trouverArcs(id);
        if (arcsAFermer.isEmpty()) {
            // Fermer une infrastructure (restaurant, sanitaires...) ne coupe aucun chemin du graphe
            if (plan.getSommet(id) instanceof Infrastructure) {
                return sommetInaccessibles;
            }
            throw new ExceptionPersonnalisable("Aucune piste, remontée ou segment « " + id + " » dans le domaine.");
        }

        HashMap<String, ArrayList<Arc>> arcsEntrants = construireArcsEntrants();
        ArrayList<Arc> aucunArc = new ArrayList<Arc>();

        // AVANT la fermeture (état actuel du domaine)
        accessiblesAvant = BFS(bas, aucunArc, null);
        HashMap<String, Boolean> descenteAvant = BFS(bas, aucunArc, arcsEntrants);
        // APRES la fermeture (simulation : on ignore les arcs à fermer)
        accessiblesApres = BFS(bas, arcsAFermer, null);
        HashMap<String, Boolean> descenteApres = BFS(bas, arcsAFermer, arcsEntrants);

        // TreeMap : on parcourt les sommets dans l'ordre de leur identifiant (listes déjà triées)
        TreeMap<String, Sommet> sommetsTries = new TreeMap<String, Sommet>(plan.getPlanAussois());
        for (Sommet s : sommetsTries.values()) {
            String idS = s.getId();
            // Atteignable avant, plus atteignable après
            if (accessiblesAvant.get(idS) && !accessiblesApres.get(idS)) {
                sommetInaccessibles.add(s);
            }
            // Toujours atteignable, mais on ne peut plus en redescendre au bas de la station
            else if (accessiblesApres.get(idS) && descenteAvant.get(idS) && !descenteApres.get(idS)) {
                impasse.add(s);
            }
        }
        return sommetInaccessibles;
    }

    // METHODE n°2 : On cherche à savoir toutes les conséquences de cette fermeture
    // (sommets inaccessibles, impasses, secteurs inaccessibles). Le plan n'est pas modifié.
    public void analyserFermeture(String id) {
        rechercherSommets(id);
        rechercherSecteursInaccessibles();
    }

    // METHODE n°3 : On cherche les secteurs inaccessibles, d'après le dernier appel à rechercherSommets.
    // Un secteur est devenu inaccessible si au moins un de ses sommets était atteignable avant
    // la fermeture, et qu'aucun ne l'est plus après.
    public List<Secteurs> rechercherSecteursInaccessibles() {
        secteursInaccessibles = new ArrayList<Secteurs>();
        if (sm == null || accessiblesAvant == null) {
            return secteursInaccessibles;
        }
        // Chargement des secteurs s'ils ne l'ont pas encore été
        if (sm.getSecteurs().isEmpty()) {
            try {
                sm.chargerSecteurs();
            } catch (IOException e) {
                return secteursInaccessibles;
            } catch (ExceptionPersonnalisable e) {
                return secteursInaccessibles;
            }
        }
        TreeMap<String, Secteurs> secteursTries = new TreeMap<String, Secteurs>(sm.getSecteurs());
        for (Secteurs secteur : secteursTries.values()) {
            boolean atteignableAvant = false;
            boolean atteignableApres = false;
            String[] idSommets = secteur.getSommets().split(",");
            for (String idSommet : idSommets) {
                idSommet = idSommet.trim();
                if (!accessiblesAvant.containsKey(idSommet)) {
                    continue; // sommet absent du plan
                }
                if (accessiblesAvant.get(idSommet)) {
                    atteignableAvant = true;
                }
                if (accessiblesApres.get(idSommet)) {
                    atteignableApres = true;
                }
            }
            if (atteignableAvant && !atteignableApres) {
                secteursInaccessibles.add(secteur);
            }
        }
        return secteursInaccessibles;
    }

    // Outil n°1 : tous les segments qui correspondent à l'identifiant donné
    // (un segment précis, ou tous les segments d'une piste / d'une remontée)
    private ArrayList<Arc> trouverArcs(String id) {
        ArrayList<Arc> resultat = new ArrayList<Arc>();
        for (Arc a : plan.getArcs().values()) {
            if (id.equalsIgnoreCase(a.getIdArc())) {
                resultat.add(a);
            }
            else if (a instanceof SegmentPiste && id.equalsIgnoreCase(((SegmentPiste) a).getIdPiste())) {
                resultat.add(a);
            }
            else if (a instanceof SegmentRemontee && id.equalsIgnoreCase(((SegmentRemontee) a).getIdRemontee())) {
                resultat.add(a);
            }
        }
        return resultat;
    }

    // Outil n°2 : listes d'adjacence du graphe inverse
    // arcsEntrants.get(idSommet) = liste des arcs qui arrivent sur ce sommet
    private HashMap<String, ArrayList<Arc>> construireArcsEntrants() {
        HashMap<String, ArrayList<Arc>> arcsEntrants = new HashMap<String, ArrayList<Arc>>();
        for (Sommet s : plan.getPlanAussois().values()) {
            arcsEntrants.put(s.getId(), new ArrayList<Arc>());   // au départ, aucun arc entrant
        }
        for (Arc a : plan.getArcs().values()) {
            arcsEntrants.get(a.getArrivee().getId()).add(a);
        }
        return arcsEntrants;
    }

    // Outil n°3 : initialisation du marquage : aucun sommet n'est encore découvert
    private HashMap<String, Boolean> initialiserMarquage() {
        HashMap<String, Boolean> marque = new HashMap<String, Boolean>();
        for (Sommet s : plan.getPlanAussois().values()) {
            marque.put(s.getId(), false);
        }
        return marque;
    }

    // Outil n°4 : exploration en largeur (BFS) à partir du sommet s
    // Si arcsEntrants vaut null, on suit les arcs dans leur sens : sommets atteignables depuis s.
    // Sinon on les remonte à contresens (graphe inverse) : sommets depuis lesquels on peut atteindre s.
    // Un arc fermé, ou présent dans arcsIgnores, n'est pas emprunté.
    // retour : marque.get(id) == true <=> sommet id découvert
    private HashMap<String, Boolean> BFS(Sommet s, ArrayList<Arc> arcsIgnores, HashMap<String, ArrayList<Arc>> arcsEntrants) {
        Queue<Sommet> file = new ArrayDeque<Sommet>();          // file FIFO des sommets en attente d'exploration
        HashMap<String, Boolean> marque = initialiserMarquage();

        // Le sommet initial est découvert : on le marque et on le met en file
        marque.put(s.getId(), true);
        file.add(s);

        while (!file.isEmpty()) {                 // tant qu'il reste des sommets en attente
            Sommet x = file.poll();               // on retire le PLUS ANCIEN sommet de la file (FIFO)

            // Arcs à explorer : sortants (graphe) ou entrants (graphe inverse)
            List<Arc> arcs;
            if (arcsEntrants == null) {
                arcs = x.getArcsSortants();
            }
            else {
                arcs = arcsEntrants.get(x.getId());
            }

            for (Arc a : arcs) {
                if (!a.isEtat() || arcsIgnores.contains(a)) {
                    continue;                     // arc fermé, ou que l'on simule fermé
                }
                Sommet succ;
                if (arcsEntrants == null) {
                    succ = a.getArrivee();
                }
                else {
                    succ = a.getDepart();         // graphe inverse : on remonte l'arc
                }
                if (!marque.get(succ.getId())) {  // s'il n'a jamais été découvert...
                    marque.put(succ.getId(), true);   // ...on le marque dès sa découverte
                    file.add(succ);                   // ...on le met en fin de file
                }
            }
        }
        return marque;
    }
}
