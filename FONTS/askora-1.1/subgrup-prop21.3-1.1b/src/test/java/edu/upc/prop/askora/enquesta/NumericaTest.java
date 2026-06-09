package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.Numerica;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import org.junit.*;

import static org.junit.Assert.assertEquals;

public class NumericaTest {
    private TipusPregunta tp;

    @Before
    public void iniTipus() {
        tp = new Numerica();
    }

    @Test
    public void distMateixNumero() {
        tp.actualitzaValors(12);
        tp.actualitzaValors(12);
        double result = tp.getFuncioDistLocal().apply(new Object[]{12, 12});

        assertEquals(0, result, 0);
    }

    @Test
    public void distNumerosSimilarsEnRangAmple() {
        tp.actualitzaValors(-500);
        tp.actualitzaValors(-1000);
        tp.actualitzaValors(1000);
        double result = tp.getFuncioDistLocal().apply(new Object[]{32, 33});

        assertEquals(0.0005, result, 0.0001);
    }

    @Test
    public void distNumerosSimilarsEnRangPetit() {
        tp.actualitzaValors(0);
        tp.actualitzaValors(10);
        double result = tp.getFuncioDistLocal().apply(new Object[]{6, 7});

        assertEquals(0.1, result, 0.0001);
    }

    @Test
    public void distNumerosDiferentsEnRangAmple() {
        tp.actualitzaValors(-1000);
        tp.actualitzaValors(1000);
        double result = tp.getFuncioDistLocal().apply(new Object[]{-700, 999});

        assertEquals(0.8495, result, 0.0001);
    }

    @Test
    public void distNumerosDiferentsEnRangPetit() {
        tp.actualitzaValors(1);
        tp.actualitzaValors(10);
        double result = tp.getFuncioDistLocal().apply(new Object[]{1, 10});

        assertEquals(1, result, 0.0001);
    }

    @Test
    public void PassaDoubleComAParametre() {
        tp.actualitzaValors(0);
        tp.actualitzaValors(10);
        double result = tp.getFuncioDistLocal().apply(new Object[]{6.2d, 7.3d});

        assertEquals(0.1, result, 0.0001);
    }
}
