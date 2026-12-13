import exceptions.FichierInvalideException;
import model.map.ValidateurDomaine;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

// tests de validation des données (livrable 4, parties I.C et IV.B)
public class ValidateurTest {

    private static final String SOMMETS = "A;Haut;2000;Piste\nB;Milieu;1800;Piste\nC;Resto;1700;Restauration\nD;Bas;1500;Accueil\n";
    private static final String ARCS = "AB;P1;PISTE;A;B;5;true;VERTE;TEST\nBD;P2;PISTE;B;D;3;true;BLEUE;TEST\nDA;R1;REMONTEE;D;A;20;true;;TEST\n";

    private String fichier(String contenu) throws IOException {
        Path p = Files.createTempFile("snowride", ".txt");
        Files.writeString(p, contenu);
        p.toFile().deleteOnExit();
        return p.toString();
    }

    private void valider(String sommets, String arcs) throws IOException {
        ValidateurDomaine v = new ValidateurDomaine();
        v.validerSommets(fichier(sommets));
        v.validerArcs(fichier(arcs));
    }

    @Test
    void fichiersCorrects() throws IOException {
        assertDoesNotThrow(() -> valider(SOMMETS, ARCS));
    }

    @Test
    void identifiantEnDouble() {
        FichierInvalideException e = assertThrows(FichierInvalideException.class, () -> valider(SOMMETS + "B;Doublon;1700;Piste\n", ARCS));
        assertEquals(5, e.getLigne());
    }

    @Test
    void texteAuLieuDunNombre() {
        assertThrows(FichierInvalideException.class, () -> valider("A;Haut;mille;Piste\n", ARCS));
    }

    @Test
    void distanceNegative() {
        assertThrows(FichierInvalideException.class, () -> valider(SOMMETS, "BD;P2;PISTE;B;D;-3;true;BLEUE;TEST\n"));
    }

    @Test
    void ligneIncomplete() {
        assertThrows(FichierInvalideException.class, () -> valider(SOMMETS, "BD;P2;PISTE;B\n"));
    }

    @Test
    void niveauInconnu() {
        assertThrows(FichierInvalideException.class, () -> valider(SOMMETS, "BD;P2;PISTE;B;D;3;true;VIOLETTE;TEST\n"));
    }

    @Test
    void typeInconnu() {
        assertThrows(FichierInvalideException.class, () -> valider(SOMMETS, "DA;R1;FUNICULAIRE;D;A;20;true;;TEST\n"));
    }

    @Test
    void sommetInexistant() {
        assertThrows(FichierInvalideException.class, () -> valider(SOMMETS, "BZ;P2;PISTE;B;Z;3;true;BLEUE;TEST\n"));
    }

    @Test
    void pisteQuiMonteNonBloquante() throws IOException {
        ValidateurDomaine v = new ValidateurDomaine();
        v.validerSommets(fichier(SOMMETS));
        v.validerArcs(fichier("DA;P;PISTE;D;A;20;true;VERTE;TEST\n"));
        assertEquals(1, v.getAvertissements().size());
    }

    @Test
    void fichierVide() {
        assertThrows(FichierInvalideException.class, () -> valider("# rien\n", ARCS));
    }

    @Test
    void fichierInexistant() {
        ValidateurDomaine v = new ValidateurDomaine();
        assertThrows(FichierInvalideException.class, () -> v.validerSommets("fichier_qui_nexiste_pas.txt"));
    }

    @Test
    void secteurAvecSommetInexistant() throws IOException {
        ValidateurDomaine v = new ValidateurDomaine();
        v.validerSommets(fichier(SOMMETS));
        v.validerArcs(fichier(ARCS));
        String secteurs = fichier("Secteur 1;C1;A,Z;AB\n");
        assertThrows(FichierInvalideException.class, () -> v.validerSecteurs(secteurs));
    }
}
