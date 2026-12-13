import model.itineraire.Itineraire;
import model.itineraire.RechercheItineraire;
import model.map.Arc;
import model.map.Plan;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// tests de dijkstra et du bfs (livrable 4, parties II.A, II.B et IV)
public class RechercheTest {

    private List<Arc> chemin(Plan plan, String depart, String arrivee, String niveau) {
        return new RechercheItineraire(plan, plan.getSommet(depart), plan.getSommet(arrivee), niveau, null).rechercherItineraire(null);
    }

    private String ids(List<Arc> chemin) {
        StringBuilder sb = new StringBuilder();
        for (Arc a : chemin) sb.append(a.getIdArc()).append(" ");
        return sb.toString().trim();
    }

    @Test
    void plusCourtChemin() {
        Plan plan = GrapheTest.figureII_A_1();
        RechercheItineraire r = new RechercheItineraire(plan, plan.getSommet("A"), plan.getSommet("D"), null, null);
        assertEquals("AB BD", ids(r.rechercherItineraire(null)));
        assertEquals(8, r.calculerDistance(), 0.001);
    }

    @Test
    void respectOrientation() {
        Plan plan = new Plan();
        GrapheTest.sommet(plan, "A", 2000);
        GrapheTest.sommet(plan, "B", 1800);
        GrapheTest.sommet(plan, "C", 1600);
        GrapheTest.piste(plan, "AB", "A", "B", 2, "VERTE");
        GrapheTest.piste(plan, "BC", "B", "C", 3, "VERTE");
        GrapheTest.remontee(plan, "CA", "C", "A", 1);
        assertEquals("AB BC", ids(chemin(plan, "A", "C", null)));
    }

    @Test
    void niveauDuSkieur() {
        Plan plan = new Plan();
        GrapheTest.sommet(plan, "A", 2000);
        GrapheTest.sommet(plan, "B", 1800);
        GrapheTest.sommet(plan, "C", 1800);
        GrapheTest.sommet(plan, "D", 1500);
        GrapheTest.piste(plan, "AC", "A", "C", 2, "ROUGE");
        GrapheTest.piste(plan, "AB", "A", "B", 4, "VERTE");
        GrapheTest.piste(plan, "BD", "B", "D", 5, "BLEUE");
        GrapheTest.piste(plan, "CD", "C", "D", 3, "BLEUE");
        assertEquals("AB BD", ids(chemin(plan, "A", "D", "BLEUE")));
        assertEquals("AC CD", ids(chemin(plan, "A", "D", "ROUGE")));
    }

    @Test
    void recalculApresFermeture() {
        Plan plan = GrapheTest.figureII_A_1();
        plan.modifierEtatInfrastructure("BD", false);
        RechercheItineraire r = new RechercheItineraire(plan, plan.getSommet("A"), plan.getSommet("D"), null, null);
        assertEquals("AC CD", ids(r.rechercherItineraire(null)));
        assertEquals(11, r.calculerDistance(), 0.001);
    }

    @Test
    void aucunChemin() {
        Plan plan = GrapheTest.figureII_A_1();
        assertTrue(chemin(plan, "D", "A", null).isEmpty());
    }

    @Test
    void bfsRespecteOrientationEtFermetures() {
        Plan plan = GrapheTest.figureII_A_1();
        Itineraire it = new Itineraire(plan, plan.getSommet("B"), null, null);
        assertEquals("BD", ids(it.bfs(plan.getSommet("B"), plan.getSommet("D")).getChemin()));
        assertTrue(it.bfs(plan.getSommet("B"), plan.getSommet("C")).getChemin().isEmpty());
        plan.modifierEtatInfrastructure("AB", false);
        plan.modifierEtatInfrastructure("AD", false);
        Itineraire depuisA = new Itineraire(plan, plan.getSommet("A"), null, null);
        assertEquals("AC CD", ids(depuisA.bfs(plan.getSommet("A"), plan.getSommet("D")).getChemin()));
    }
}
