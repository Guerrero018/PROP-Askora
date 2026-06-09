package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.ExcPoquesOpcions;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import edu.upc.prop.askora.domini.enquesta.UnicaOrdenada;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UnicaOrdenadaTest {
    private static TipusPregunta tp;

    @BeforeClass
    public static void iniTipus() {
        tp = new UnicaOrdenada(new String[]{"1", "2", "3", "4", "5"});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void CreaTipusPreguntaSenseOpcions() {
        new UnicaOrdenada(new String[]{});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void getOpcionsEnTipusPreguntaAmb1Opcio() {
        new UnicaOrdenada(new String[]{"Opcio 1"});
    }

    @Test
    public void distOpcionsIdentiques() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"2", "2"});

        assertEquals(0, result, 0);
    }

    @Test
    public void distOpcionsSimilars() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"3", "2"});

        assertEquals(0.25, result, 0);
    }

    @Test
    public void distOpcionsCasiExtremes() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"1", "4"});

        assertEquals(0.75, result, 0);
    }

    @Test
    public void distOpcionsExtremes() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"1", "5"});

        assertEquals(1, result, 0);
    }

    @Test
    public void distUnaRespostaBuida1() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"1", ""});

        assertEquals(0.5, result, 0);
    }

    @Test
    public void distUnaRespostaBuida2() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", "4"});

        assertEquals(0.25, result, 0);
    }

    @Test
    public void distDuesRespostesBuides() {
        double result = tp.getFuncioDistLocal().apply(new Object[]{"", ""});

        assertEquals(0, result, 0);
    }
}


