package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.ExcPoquesOpcions;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import edu.upc.prop.askora.domini.enquesta.UnicaNoOrdenada;
import org.junit.*;

import static org.junit.Assert.assertEquals;

public class UnicaNoOrdenadaTest {
    private static TipusPregunta tp;

    @BeforeClass
    public static void iniTipus() {
        tp = new UnicaNoOrdenada(new String[]{"1", "2", "3", "4", "5"});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void CreaTipusPreguntaSenseOpcions() {
        new UnicaNoOrdenada(new String[]{});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void getOpcionsEnTipusPreguntaAmb1Opcio() {
        new UnicaNoOrdenada(new String[]{"Opcio 1"});
    }

    @Test
    public void distOpcionsIdentiques() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"2", "2"});

        assertEquals(0, result, 0);
    }

    @Test
    public void distOpcionsDisjuntes() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"1", "2"});

        assertEquals(1, result, 0);
    }

    @Test
    public void distUnaRespostaBuida1() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"3", ""});

        assertEquals(1, result, 0);
    }

    @Test
    public void distUnaRespostaBuida2() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", "4"});

        assertEquals(1, result, 0);
    }

    @Test
    public void distDuesRespostesBuides() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", ""});

        assertEquals(0, result, 0);
    }
}


