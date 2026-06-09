package edu.upc.prop.askora.enquesta;

import edu.upc.prop.askora.domini.enquesta.*;
import edu.upc.prop.askora.domini.respostes.CjtResposta;
import edu.upc.prop.askora.domini.respostes.CjtRespostaImpl;
import edu.upc.prop.askora.domini.respostes.RespostaTextValue;
import edu.upc.prop.askora.domini.usuari.Enquestador;

import org.junit.*;

import java.time.LocalDate;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EnquestaTest {
    private Enquesta e;
    private final Enquestador enq = new Enquestador("test", "test12");

    @Before
    public void iniEnquesta() {
        e = new EnquestaImpl("TestEnquesta", enq, "Aquesta enquesta és una prova.");
    }

    @Test
    public void gettersBasics() {
        String titol = e.getTitol();
        assertEquals("TestEnquesta", titol);

        String descripcio = e.getDescripcio();
        assertEquals("Aquesta enquesta és una prova.", descripcio);

        Enquestador enq2 = e.getCreador();
        assertEquals(enq, enq2);

        LocalDate data = e.getDataCreacio();
        assertFalse(LocalDate.now().isBefore(data));
    }

    @Test
    public void settersBasics() {
        e.setTitol("Aquest hauria de ser el titol");
        assertEquals("Aquest hauria de ser el titol", e.getTitol());

        e.setDescripcio("Aquesta hauria de ser la descripcio");
        assertEquals("Aquesta hauria de ser la descripcio", e.getDescripcio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void titolEnBlanc() {
        e.setTitol("");
    }

    @Test
    public void afegirResposta() {
        CjtResposta cjt = mock(CjtRespostaImpl.class);
        when(cjt.getRespostes())
                .thenReturn(new Object[]{1, "Blau", 32, new String[]{"1", "2"}})
                .thenReturn(new Object[]{3, "Groc", 4, new String[]{"2"}})
                .thenReturn(new Object[]{2, "Blau", 6, new String[]{}})
                .thenReturn(new Object[]{3, new RespostaTextValue("Verd"), 22, new String[]{"1", "2", "3"}});

        String[] tipus = new String[]{"Numerica", "Lliure", "Numerica", "Multiple"};
        String[][] opcions = new String[][]{
                new String[]{},
                new String[]{},
                new String[]{},
                new String[]{"1", "2", "3", "4", "5"}};

        for (int i=0; i<4; ++i) {
            e.afegirPregunta("test", "test", false, tipus[i], opcions[i]);
        }

        for (int i=0; i<4; ++i) {
            e.afegirResposta(cjt);
        }
        assertEquals(4, e.getMatriuRespostes().length);
    }

    @Test(expected = ExcEnquestaNoTeRespostes.class)
    public void getValoracioQuanNoHiHaRespostes() {
        e.getValoracio();
    }

    @Test
    public void getValoracioAmbRespostes() {
        CjtResposta cjt = mock(CjtRespostaImpl.class);
        when(cjt.getValoracio())
                .thenReturn(5)
                .thenReturn(5)
                .thenReturn(3)
                .thenReturn(1)
                .thenReturn(2)
                .thenReturn(3)
                .thenReturn(4)
                .thenReturn(3)
                .thenReturn(2)
                .thenReturn(4);

        when(cjt.getRespostes()).thenReturn(new Object[]{});

        for (int i=0; i<10; ++i) {
            e.afegirResposta(cjt);
        }

        double valoracio = e.getValoracio();
        assertEquals(3.2, valoracio, 0.1);
    }

    @Test
    public void getMatriuRespostesBuida() {
        Object[][] result = e.getMatriuRespostes();
        assertEquals(0, result.length);
    }

    @Test
    public void getMatriuRespostes() {
        CjtResposta cjt = mock(CjtRespostaImpl.class);
        when(cjt.getRespostes())
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{1, "Blau", 32, new String[]{"1", "2"}})
                .thenReturn(new Object[]{3, "Groc", 4, new String[]{"2"}})
                .thenReturn(new Object[]{2, "Blau", 6, new String[]{}})
                .thenReturn(new Object[]{3, new RespostaTextValue("Verd"), 22, new String[]{"1", "2", "3"}});
        // e.afegirResposta() crida a getRespostes(), per tant hi ha que posar returns inutils al principi

        String[] tipus = new String[]{"Numerica", "Lliure", "Numerica", "Multiple"};
        String[][] opcions = new String[][]{
                new String[]{},
                new String[]{},
                new String[]{},
                new String[]{"1", "2", "3", "4", "5"}};

        for (int i=0; i<4; ++i) {
            e.afegirPregunta("test", "test", false, tipus[i], opcions[i]);
        }

        for (int i=0; i<4; ++i) {
            e.afegirResposta(cjt);
        }

        Object[][] result = e.getMatriuRespostes();
        assertEquals(4, result.length);
        assertEquals(4, result[0].length);
        assertArrayEquals(new String[]{}, (String[]) result[2][3]);
        assertEquals(1, result[0][0]);
        assertEquals("Blau", result[2][1]);
        assertEquals(22, result[3][2]);
    }

    @Test
    public void getArrayTipusPreguntesBuida() {
        int[] result = e.getTipusPreguntes();
        assertArrayEquals(new int[]{}, result);
    }

    @Test
    public void getArrayTipusPreguntes() {
        e.afegirPregunta(
                "A quin partit vas votar en les anteriors eleccions generals?",
                "Deixa la pregunta en blanc si no vas votar o vas votar per un partit que no apareix aqui.",
                false,
                "UnicaNoOrdenada",
                new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"});
        e.afegirPregunta(
                "A quin partit consideraries votar en les pròximes eleccions genrals si es donessin avui?",
                "Deixa la pregunta en blanc si no votaries o votaries per un partit que no apareix aqui.",
                false,
                "Multiple",
                new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"});
        e.afegirPregunta(
                "Quina és la teva opinió sobre l'actual govern?",
                "",
                true,
                "UnicaOrdenada",
                new String[]{"Molt negativa", "Negativa", "Indiferent", "Positiva", "Molt positiva"});
        e.afegirPregunta(
                "Quin és el problema del nostre pais que més et preocupa?",
                "Respon breument sobre el problema que més impacta la teva forma de votar.",
                true,
                "Lliure",
                new String[]{});
        e.afegirPregunta(
                "Test?",
                "Respon breument sobre el problema que més impacta la teva forma de votar.",
                true,
                "Numerica",
                new String[]{});

        assertArrayEquals(new int[]{2, 3, 2, 4, 1}, e.getTipusPreguntes());
    }

    @Test
    public void getFuncionsDistLocalBuides() {
        Function<Object[], Double>[] result = e.getFuncionsDistLocal();
        assertArrayEquals(new Function[]{}, result);
    }

    @Test
    public void getFuncionsDistLocal() {
        e.afegirPregunta(
                "A quin partit vas votar en les anteriors eleccions generals?",
                "Deixa la pregunta en blanc si no vas votar o vas votar per un partit que no apareix aqui.",
                false,
                "UnicaNoOrdenada",
                new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"});
        e.afegirPregunta(
                "A quin partit consideraries votar en les pròximes eleccions genrals si es donessin avui?",
                "Deixa la pregunta en blanc si no votaries o votaries per un partit que no apareix aqui.",
                false,
                "Multiple",
                new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"});
        e.afegirPregunta(
                "Quina és la teva opinió sobre l'actual govern?",
                "",
                true,
                "UnicaOrdenada",
                new String[]{"Molt negativa", "Negativa", "Indiferent", "Positiva", "Molt positiva"});
        e.afegirPregunta(
                "Quin és el problema del nostre pais que més et preocupa?",
                "Respon breument sobre el problema que més impacta la teva forma de votar.",
                true,
                "Lliure",
                new String[]{});
        e.afegirPregunta(
                "Test?",
                "Respon breument sobre el problema que més impacta la teva forma de votar.",
                true,
                "Numerica",
                new String[]{});

        Function<Object[], Double>[] result = e.getFuncionsDistLocal();

        assertEquals(5, result.length);
    }

    @Test
    public void gettersBasicsPregunta() {
        Pregunta p = mock(Pregunta.class);
        when(p.getEnunciat()).thenReturn("test");
        when(p.getDescripcio()).thenReturn("testd");
        when(p.esObligatoria()).thenReturn(false);
        when(p.getOpcions()).thenReturn(new String[]{"opc1", "opc2"});

        e.afegirPregunta(p.getEnunciat(), p.getDescripcio(), p.esObligatoria(), "Multiple", p.getOpcions());

        String result = e.getEnunciatPregunta(0);
        assertEquals("test", result);
        String resultd = e.getDescripcioPregunta(0);
        assertEquals("testd", resultd);
        Boolean resulto = e.esPreguntaObligatoria(0);
        assertEquals(false, resulto);
        String[] resultopc = e.getOpcionsPregunta(0);
        assertArrayEquals(new String[]{"opc1", "opc2"}, resultopc);
    }

    @Test
    public void settersBasicsPregunta() {
        e.afegirPregunta("test", "testd", true, "Multiple", new String[]{"opc1", "opc2"});

        e.setEnunciatPregunta(0, "testnew");
        assertEquals("testnew", e.getEnunciatPregunta(0));
        e.setDescripcioPregunta(0, "testnewd");
        assertEquals("testnewd", e.getDescripcioPregunta(0));
        e.setPreguntaObligatoria(0, false);
        assertFalse(e.esPreguntaObligatoria(0));
        e.setOpcionsPregunta(0, new String[]{"opc1", "opc2", "opc3"});
        assertArrayEquals(new String[]{"opc1", "opc2", "opc3"}, e.getOpcionsPregunta(0));
    }

    @Test
    public void setTipusPregunta() {
        e.afegirPregunta("test", "test", false, "Numerica", new String[]{});
        e.setTipusPregunta(0, "Multiple", new String[]{"opc1", "opc2"});
        assertArrayEquals(new String[]{"opc1", "opc2"}, e.getOpcionsPregunta(0));
    }

    @Test
    public void eliminarPregunta() {
        e.afegirPregunta("test1", "test", false, "Numerica", new String[]{});
        e.afegirPregunta("test2", "test", false, "Numerica", new String[]{});
        e.afegirPregunta("test3", "test", false, "Numerica", new String[]{});

        e.eliminarPregunta(1);

        assertEquals("test3", e.getEnunciatPregunta(1));
    }

    @Test
    public void indexPreguntaInvalid() {
        assertThrows(ExcIndexNoValid.class, () -> e.getEnunciatPregunta(-1));
        assertThrows(ExcIndexNoValid.class, () -> e.getEnunciatPregunta(1));
        assertThrows(ExcIndexNoValid.class, () -> e.getDescripcioPregunta(1));
        assertThrows(ExcIndexNoValid.class, () -> e.esPreguntaObligatoria(1));
        assertThrows(ExcIndexNoValid.class, () -> e.getOpcionsPregunta(1));
        assertThrows(ExcIndexNoValid.class, () -> e.setEnunciatPregunta(1, "test"));
        assertThrows(ExcIndexNoValid.class, () -> e.setDescripcioPregunta(1, "test"));
        assertThrows(ExcIndexNoValid.class, () -> e.setPreguntaObligatoria(1, false));
        assertThrows(ExcIndexNoValid.class, () -> e.setOpcionsPregunta(1, new String[]{}));
        assertThrows(ExcIndexNoValid.class, () -> e.setTipusPregunta(1, "Test", new String[]{}));
        assertThrows(ExcIndexNoValid.class, () -> e.eliminarPregunta(1));
    }

    @Test
    public void helpers() {
        assertFalse(e.teRespostes());
        CjtResposta cjt = mock(CjtRespostaImpl.class);
        when(cjt.getRespostes())
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{0, 0, 0, 0})
                .thenReturn(new Object[]{1, "Blau", 32, new String[]{"1", "2"}})
                .thenReturn(new Object[]{3, "Groc", 4, new String[]{"2"}})
                .thenReturn(new Object[]{2, "Blau", 6, new String[]{}})
                .thenReturn(new Object[]{3, new RespostaTextValue("Verd"), 22, new String[]{"1", "2", "3"}});
        // e.afegirResposta() crida a getRespostes(), per tant hi ha que posar returns inutils al principi

        String[] tipus = new String[]{"Numerica", "Lliure", "Numerica", "Multiple"};
        String[][] opcions = new String[][]{
                new String[]{},
                new String[]{},
                new String[]{},
                new String[]{"1", "2", "3", "4", "5"}};

        for (int i=0; i<4; ++i) {
            e.afegirPregunta("test", "test", false, tipus[i], opcions[i]);
        }

        for (int i=0; i<4; ++i) {
            e.afegirResposta(cjt);
        }

        assertEquals(4, e.getNumPreguntes());
        assertEquals(4, e.getNumRespostes());
        assertTrue(e.teRespostes());
        assertFalse(e.preguntaTeOpcions(0));
        assertTrue(e.preguntaEsMultiple(3));
        assertTrue(e.preguntaEsNumerica(0));
        assertFalse(e.preguntaEsOberta(0));
        assertEquals("Lliure", e.preguntaTipusNom(1));
        assertEquals(cjt, e.getCjtRespostes().get(3));
    }
}
