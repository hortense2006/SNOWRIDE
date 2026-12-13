import model.itineraire.RechercheParcours;
import model.map.Arc;
import model.map.Plan;
import model.map.SegmentPiste;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// tests du parcours de glisse (livrable 4, partie III.A)
public class ParcoursTest {

    // domaine de la figure III.A.1
    private Plan domaine() {
        Plan plan = new Plan();
        GrapheTest.sommet(plan, "A", 1500);
        GrapheTest.sommet(plan, "B", 1900);
        GrapheTest.sommet(plan, "C", 2200);
        GrapheTest.remontee(plan, "R_AB", "A", "B", 6);
        GrapheTest.remontee(plan, "R_AC", "A", "C", 10);
        GrapheTest.piste(plan, "P_BA_bleue", "B", "A", 4, "BLEUE");
        GrapheTest.piste(plan, "P_BA_rouge", "B", "A", 5, "ROUGE");
        GrapheTest.piste(plan, "P_CA_noire", "C", "A", 8, "NOIRE");
        GrapheTest.piste(plan, "P_CB_bleue", "C", "B", 3, "BLEUE");
        return plan;
    }

    private int descentes(List<Arc> p) {
        int n = 0;
        for (int i = 0; i < p.size(); i++) {
            if (!(p.get(i) instanceof SegmentPiste)) continue;
            boolean memePiste = i > 0 && p.get(i - 1) instanceof SegmentPiste
                    && ((SegmentPiste) p.get(i - 1)).getIdPiste().equals(((SegmentPiste) p.get(i)).getIdPiste());
            if (!memePiste) n++;
        }
        return n;
    }

    @Test
    void avecRetour30min() {
        Plan plan = domaine();
        RechercheParcours r = new RechercheParcours(plan, plan.getSommet("A"), 0, 30, 0, true, null, null);
        List<Arc> p = r.rechercherParcoursAvecRetour();
        assertEquals(3, descentes(p));
        assertEquals(28, r.calculerDuree(), 0.001);
        assertEquals("A", p.get(p.size() - 1).getArrivee().getId());
    }

    @Test
    void adapteAuNiveau() {
        Plan plan = domaine();
        RechercheParcours r = new RechercheParcours(plan, plan.getSommet("A"), 0, 30, 0, true, "BLEUE", null);
        List<Arc> p = r.rechercherParcoursAvecRetour();
        assertEquals(2, descentes(p));
        assertEquals(17, r.calculerDuree(), 0.001);
        for (Arc a : p) {
            if (a instanceof SegmentPiste) assertEquals("BLEUE", ((SegmentPiste) a).getDifficulte());
        }
    }

    @Test
    void chaquePisteUneSeuleFois() {
        Plan plan = domaine();
        RechercheParcours r = new RechercheParcours(plan, plan.getSommet("A"), 0, 50, 0, true, null, null);
        List<Arc> p = r.rechercherParcoursAvecRetour();
        assertEquals(4, descentes(p));
        assertEquals(46, r.calculerDuree(), 0.001);
    }

    @Test
    void sansRetour15min() {
        Plan plan = domaine();
        RechercheParcours r = new RechercheParcours(plan, plan.getSommet("A"), 0, 15, 0, false, null, null);
        List<Arc> p = r.rechercherParcoursSansRetour();
        assertEquals(1, descentes(p));
        assertEquals(10, r.calculerDuree(), 0.001);
    }
}
