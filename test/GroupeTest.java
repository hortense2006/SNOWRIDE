import model.groupes.Groupe;
import model.groupes.Membre;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// tests des groupes 
public class GroupeTest {

    @Test
    void niveauDuGroupe() {
        Groupe g = new Groupe("g1", "Famille");
        g.ajouterMembre(new Membre("Léa", "ROUGE", "SKI", false));
        g.ajouterMembre(new Membre("Tom", "VERTE", "SKI", true));
        g.ajouterMembre(new Membre("Max", "NOIRE", "SKI", false));
        assertEquals("VERTE", g.getNiveauMinimal());
    }

    @Test
    void pasDeDoublon() {
        Groupe g = new Groupe("g1", "Famille");
        assertTrue(g.ajouterMembre(new Membre("Léa", "ROUGE", "SKI", false)));
        assertFalse(g.ajouterMembre(new Membre("Léa", "BLEUE", "SKI", false)));
        assertEquals(1, g.getNbMembres());
    }

    @Test
    void retraitMembre() {
        Groupe g = new Groupe("g1", "Famille");
        Membre lea = new Membre("Léa", "ROUGE", "SKI", false);
        g.ajouterMembre(lea);
        g.ajouterMembre(new Membre("Tom", "VERTE", "SKI", true));
        g.supprimerMembre(lea);
        assertEquals(1, g.getNbMembres());
    }
}
