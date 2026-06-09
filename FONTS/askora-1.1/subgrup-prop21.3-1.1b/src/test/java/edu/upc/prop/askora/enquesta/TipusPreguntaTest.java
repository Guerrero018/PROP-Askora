package edu.upc.prop.askora.enquesta;


import edu.upc.prop.askora.domini.enquesta.ExcPreguntaNoTeOpcions;
import edu.upc.prop.askora.domini.enquesta.Lliure;
import edu.upc.prop.askora.domini.enquesta.TipusPregunta;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;


public class TipusPreguntaTest {
    private TipusPregunta tp;

    @Before
    public void iniPregunta() {
        tp = new Lliure();
    }

    @Test
    public void getopcionsPreguntaSenseOpcions() {
        assertArrayEquals(new String[]{}, tp.getOpcions());
    }

    @Test (expected = ExcPreguntaNoTeOpcions.class)
    public void setopcionsPreguntaSenseOpcions() {
        tp.setOpcions(new String[]{"opc1", "opc2"});
    }

    @Test
    public void actualitzaValorsNoFaRes() {
        tp.actualitzaValors(5);
    }

}
