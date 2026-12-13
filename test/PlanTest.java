import exceptions.ExceptionPersonnalisable;
import model.map.Infrastructure;
import model.map.Plan;
import model.map.Sommet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// tests des principales classes du modèle (livrable 4, partie I.B)
public class PlanTest {

    @Test
    void creationSommet() {
        Sommet s = new Sommet("Bas de station", "A", 1500);
        assertEquals("A", s.getId());
        assertEquals("Bas de station", s.getNom());
        assertEquals(1500, s.getAltitude());
        assertTrue(s.getArcsSortants().isEmpty());
    }

    @Test
    void accesAuxElementsDuPlan() {
        Plan plan = GrapheTest.figureII_A_1();
        assertNotNull(plan.getSommet("B"));
        assertNotNull(plan.getArc("BD"));
        assertNull(plan.getSommet("Z"));
    }

    @Test
    void fermetureParLePlan() {
        Plan plan = GrapheTest.figureII_A_1();
        plan.modifierEtatInfrastructure("BD", false);
        assertFalse(plan.getArc("BD").isEtat());
        assertTrue(plan.getArc("AB").isEtat());
        assertTrue(plan.getArc("AC").isEtat());
        plan.modifierEtatInfrastructure("BD", true);
        assertTrue(plan.getArc("BD").isEtat());
    }

    @Test
    void fermetureDejaFaite() {
        Plan plan = GrapheTest.figureII_A_1();
        plan.modifierEtatInfrastructure("BD", false);
        assertThrows(ExceptionPersonnalisable.class, () -> plan.modifierEtatInfrastructure("BD", false));
    }

    @Test
    void elementInexistant() {
        Plan plan = GrapheTest.figureII_A_1();
        assertThrows(ExceptionPersonnalisable.class, () -> plan.modifierEtatInfrastructure("ZZ", false));
    }

    @Test
    void fermetureInfrastructure() {
        Plan plan = new Plan();
        Infrastructure resto = new Infrastructure("Restaurant", "R", 1800, "Restauration");
        plan.getPlanAussois().put("R", resto);
        plan.modifierEtatInfrastructure("R", false);
        assertFalse(resto.isEtat());
    }

    @Test
    void calculDesDurees() {
        Plan plan = new Plan();
        GrapheTest.sommet(plan, "A", 2000);
        GrapheTest.sommet(plan, "B", 1800);
        model.map.Arc a = new model.map.SegmentPiste("P", plan.getSommet("A"), plan.getSommet("B"), 1000, true, Double.NaN, "VERTE", "P", "INCONNU");
        plan.getArcs().put("P", a);
        plan.calculerDurees();
        assertEquals(5.0, a.getDuree(), 0.001); // 1000 m à 200 m par minute
    }
}
