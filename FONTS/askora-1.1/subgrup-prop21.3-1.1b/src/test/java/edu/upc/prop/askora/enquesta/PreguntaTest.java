package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.ExcTipusPreguntaNoExisteix;
import edu.upc.prop.askora.domini.enquesta.Pregunta;
import org.junit.*;

import java.util.function.Function;

import static org.junit.Assert.*;


public class PreguntaTest {
    private Pregunta p;

    @Before
    public void iniPregunta() {
        p = new Pregunta("TestPregunta", "TestDescripcio", false, "UnicaNoOrdenada", new String[]{"opc1", "opc2"});
    }

    @Test(expected = IllegalArgumentException.class)
    public void enunciatBuitCrear() {
        new Pregunta("", "", false, "Numerica", new String[]{});
    }

    @Test(expected = IllegalArgumentException.class)
    public void enunciatBuitEditar() {
        p.setEnunciat("");
    }

    @Test
    public void gettersBasics() {
        String resulte = p.getEnunciat();
        assertEquals("TestPregunta", resulte);
        String resultd = p.getDescripcio();
        assertEquals("TestDescripcio", resultd);
        boolean oblig = p.esObligatoria();
        assertFalse(oblig);
        String[] resultopc = p.getOpcions();
        assertArrayEquals(new String[]{"opc1", "opc2"}, resultopc);
        int resulttip = p.getTipusPregunta();
        assertEquals(2, resulttip);
    }

    @Test
    public void settersBasics() {
        p.setEnunciat("test2");
        assertEquals("test2", p.getEnunciat());
        p.setDescripcio("test2d");
        assertEquals("test2d", p.getDescripcio());
        p.setObligatoria(true);
        assertTrue(p.esObligatoria());
        p.setOpcions(new String[]{"opc1", "opc2", "opc3"});
        assertArrayEquals(new String[]{"opc1", "opc2", "opc3"}, p.getOpcions());
    }

    @Test
    public void getFuncioDistLocal() {
        Function<Object[], Double> f = p.getFuncioDistLocal();
    }

    @Test (expected = ExcTipusPreguntaNoExisteix.class)
    public void setTipusIncorrecte() {
        p.setTipus("Tipus incorrecte", new String[]{});
    }

    @Test
    public void setTipus() {
        p.setTipus("Numerica", new String[]{});
        assertEquals(1, p.getTipusPregunta());
        p.setTipus("UnicaNoOrdenada", new String[]{"opc1", "opc2"});
        assertEquals(2, p.getTipusPregunta());
        p.setTipus("UnicaOrdenada", new String[]{"opc1", "opc2"});
        assertEquals(2, p.getTipusPregunta());
        p.setTipus("Multiple", new String[]{"opc1", "opc2"});
        assertEquals(3, p.getTipusPregunta());
        p.setTipus("Lliure", new String[]{});
        assertEquals(4, p.getTipusPregunta());
        p.setTipus("Numerica", new String[]{});
        assertEquals(1, p.getTipusPregunta());
        p.setTipus("UnicaNoOrdenada", new String[]{"opc1", "opc2"});
        assertEquals(2, p.getTipusPregunta());
        p.setTipus("UnicaOrdenada", new String[]{"opc1", "opc2"});
        assertEquals(2, p.getTipusPregunta());
        p.setTipus("Multiple", new String[]{"opc1", "opc2"});
        assertEquals(3, p.getTipusPregunta());
        p.setTipus("Lliure", new String[]{});
        assertEquals(4, p.getTipusPregunta());
    }

    @Test
    public void actualitzaVals() {
        p.setTipus("Numerica", new String[]{});
        p.actualitzaValors(2);
        double result = p.getFuncioDistLocal().apply(new Object[]{2, 2});
        assertEquals(0, result, 0);
    }
}
