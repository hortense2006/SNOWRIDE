import model.map.Arc;
import model.map.Plan;
import model.map.SegmentPiste;
import model.map.SegmentRemontee;
import model.map.Sommet;

// outils communs pour construire de petits graphes de test
public class GrapheTest {

    // ajoute un sommet au plan
    public static Sommet sommet(Plan plan, String id, double altitude) {
        Sommet s = new Sommet("Sommet " + id, id, altitude);
        plan.getPlanAussois().put(id, s);
        return s;
    }

    // ajoute une piste, la longueur sert aussi de durée
    public static Arc piste(Plan plan, String id, String depart, String arrivee, double poids, String niveau) {
        Arc a = new SegmentPiste(id, plan.getSommet(depart), plan.getSommet(arrivee), poids, true, poids, niveau, id, "INCONNU");
        ajouter(plan, a);
        return a;
    }

    // ajoute une remontée, la longueur sert aussi de durée
    public static Arc remontee(Plan plan, String id, String depart, String arrivee, double poids) {
        Arc a = new SegmentRemontee(id, plan.getSommet(depart), plan.getSommet(arrivee), poids, true, poids, "TELESIEGE", id, 1800);
        ajouter(plan, a);
        return a;
    }

    // graphe de la figure II.A.1 du livrable 4
    public static Plan figureII_A_1() {
        Plan plan = new Plan();
        sommet(plan, "A", 2000);
        sommet(plan, "B", 1800);
        sommet(plan, "C", 1700);
        sommet(plan, "D", 1500);
        piste(plan, "AB", "A", "B", 5, "VERTE");
        piste(plan, "BD", "B", "D", 3, "BLEUE");
        piste(plan, "AC", "A", "C", 4, "ROUGE");
        piste(plan, "CD", "C", "D", 7, "BLEUE");
        piste(plan, "AD", "A", "D", 12, "NOIRE");
        return plan;
    }

    private static void ajouter(Plan plan, Arc a) {
        plan.getArcs().put(a.getIdArc(), a);
        a.getDepart().ajouterArcSortant(a);
    }
}
