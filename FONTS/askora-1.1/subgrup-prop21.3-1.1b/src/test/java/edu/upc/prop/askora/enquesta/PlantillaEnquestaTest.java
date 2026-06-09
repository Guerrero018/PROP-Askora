package edu.upc.prop.askora.enquesta;


import edu.upc.prop.askora.domini.enquesta.ExcIndexNoValid;
import edu.upc.prop.askora.domini.enquesta.PlantillaEnquesta;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;


public class PlantillaEnquestaTest {
    private PlantillaEnquesta pe;

    @Test
    public void getopcionsPreguntaSenseOpcions() {
        assertThrows(ExcIndexNoValid.class, () -> new PlantillaEnquesta(-1));
        assertThrows(ExcIndexNoValid.class, () -> new PlantillaEnquesta(50));
    }

    @Test
    public void creaPlantilles() {
        String[] titols = new String[]{"Enquesta politica", "Enquesta de satisfaccio de producte", "Enquesta d'habits esportius", "Enquesta de videojocs"};

        for (int i=0; i<titols.length; ++i) {
            pe = new PlantillaEnquesta(i);
            assertEquals(titols[i], pe.getTitol());
        }
    }

    @Test
    public void gettersBasics() {
        pe = new PlantillaEnquesta(0);
        assertEquals("Enquesta politica", pe.getTitol());
        assertEquals(4, pe.getPreguntes().size());
    }

    @Test
    public void getSize() {
        assertEquals(4, PlantillaEnquesta.size());
    }
}
