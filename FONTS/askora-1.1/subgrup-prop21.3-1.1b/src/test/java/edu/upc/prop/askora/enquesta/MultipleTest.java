package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.ExcPoquesOpcions;
import edu.upc.prop.askora.domini.enquesta.Multiple;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import org.junit.*;

import java.util.Arrays;
import java.util.Vector;

import static org.junit.Assert.assertEquals;

public class MultipleTest {
    private static TipusPregunta tp;

    @BeforeClass
    public static void iniTipus() {
        tp = new Multiple(new String[]{"1", "2", "3", "4", "5"});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void CreaTipusPreguntaSenseOpcions() {
        new Multiple(new String[]{});
    }

    @Test(expected = ExcPoquesOpcions.class)
    public void getOpcionsEnTipusPreguntaAmb1Opcio() {
        new Multiple(new String[]{"Opcio 1"});
    }

    @Test
    public void distOpcionsIdentiques() {
        Vector<String> param1 = new Vector<>(Arrays.asList("1", "2", "4"));
        Vector<String> param2 = new Vector<>(Arrays.asList("4", "1", "2"));

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(0, result, 0);
    }

    @Test
    public void distOpcionsSimilars() {
        Vector<String> param1 = new Vector<>(Arrays.asList("1", "2", "3"));
        Vector<String> param2 = new Vector<>(Arrays.asList("4", "1", "2"));

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(0.5, result, 0);
    }

    @Test
    public void distOpcionsCasiDisjuntes() {
        Vector<String> param1 = new Vector<>(Arrays.asList("5", "2", "3"));
        Vector<String> param2 = new Vector<>(Arrays.asList("1", "2", "4"));

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(0.8, result, 0);
    }

    @Test
    public void distOpcionsDisjuntes() {
        Vector<String> param1 = new Vector<>(Arrays.asList("5", "2", "3"));
        Vector<String> param2 = new Vector<>(Arrays.asList("1", "4"));

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(1, result, 0);
    }

    @Test
    public void distUnaRespostaBuida1() {
        Vector<String> param1 = new Vector<>();
        Vector<String> param2 = new Vector<>(Arrays.asList("1", "4"));

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(1, result, 0);
    }

    @Test
    public void distUnaRespostaBuida2() {
        Vector<String> param1 = new Vector<>(Arrays.asList("1", "4"));
        Vector<String> param2 = new Vector<>();

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(1, result, 0);
    }

    @Test
    public void distDuesRespostesBuides() {
        Vector<String> param1 = new Vector<>();
        Vector<String> param2 = new Vector<>();

        double result = tp.getFuncioDistLocal().apply(new Object[]{param1, param2});

        assertEquals(0, result, 0);
    }
}


