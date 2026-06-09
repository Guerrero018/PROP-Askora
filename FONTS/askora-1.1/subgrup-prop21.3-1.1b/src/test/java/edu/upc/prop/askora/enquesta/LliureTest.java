package edu.upc.prop.askora.enquesta;

import static org.junit.Assert.assertEquals;

import edu.upc.prop.askora.domini.enquesta.Lliure;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import org.junit.*;

public class LliureTest {
    private static TipusPregunta tp;

    @BeforeClass
    public static void iniTipus() {
        tp = new Lliure();
    }

    @Test
    public void distStringsIdentics() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"Alemany", "Alemany"});

        assertEquals(0, result, 0);
    }

    @Test
    public void distStringsMoltLlargs() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"Supercalifragilisiticoespialidoso", "Electroencefalografista"});

        assertEquals(0.739, result, 0.001);
    }

    @Test
    public void distStringsMoltDiferentsEnTamany() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"Aquest és un string molt llarg, amb molts d'espais, caràcters especials, i molt més llarg que el segon string.", "curt"});

        assertEquals(0.25, result, 0.0001);
    }

    @Test
    public void distStringsCompletamentDiferents() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"Taula", "Gos"});

        assertEquals(1, result, 0.0001);
    }

    @Test
    public void distUnStringBuit() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", "Exemple amb un string buit."});

        assertEquals(1, result, 0.0001);
    }

    @Test
    public void distDosStringsBuits() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", ""});

        assertEquals(0, result, 0.0001);
    }
}
