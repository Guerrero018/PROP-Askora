package edu.upc.prop.askora.respostes;

import edu.upc.prop.askora.domini.enquesta.Enquesta;

import edu.upc.prop.askora.domini.respostes.CjtRespostaImpl;
import edu.upc.prop.askora.domini.respostes.ExcIndexIncorrecte;
import edu.upc.prop.askora.domini.respostes.ExcValoracioInvalida;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Classe de proves unitàries per a la implementació de {@code CjtResposta}
 * (la classe {@code CjtRespostaImpl}).
 * <p>
 * Es fa servir un mock per a la dependència {@code Enquesta}.
 * A diferència de versions anteriors, no es fan servir mocks per a {@code Resposta},
 * ja que la implementació s'encarrega d'instanciar els objectes {@code Resposta}
 * internament a partir de valors bàsics (Integer, String, etc.).
 * </p>
 *
 * @see CjtRespostaImpl
 * @author Izan Guerrero Sevilla
 */
public class CjtRespostaImplTest {
    private Enquesta mockEnquesta;
    private CjtRespostaImpl cjtResposta;

    // Dades de prova constants per reutilitzar en els tests
    private final Integer valResposta1 = 10;
    private final String valResposta2 = "Text de prova";

    /**
     * Mètode d'inicialització executat abans de cada prova.
     * <p>
     * S'encarrega de crear el mock de l'enquesta i d'inicialitzar
     * l'objecte {@code CjtRespostaImpl} sota prova amb un usuari i títol per defecte.
     * </p>
     */
    @Before
    public void setUp() {
        // Mocking de dependències (Només Enquesta)
        mockEnquesta = mock(Enquesta.class);

        // Inicialització de l'objecte sota prova
        cjtResposta = new CjtRespostaImpl(mockEnquesta, "test_user", "Test Enquesta Títol");
    }

    /**
     * Prova la constructora i els mètodes *getter* bàsics (usuari, títol, enquesta).
     * <p>
     * També verifica l'estat inicial del conjunt (buit, valoració 0, 0 respostes).
     * </p>
     */
    @Test
    public void testConstructorAndBasicGetters() {
        assertEquals("test_user", cjtResposta.getUsernameEnquestat());
        assertEquals("Test Enquesta Títol", cjtResposta.getTitolEnquesta());
        assertEquals(mockEnquesta, cjtResposta.getEnquesta());
        assertTrue(cjtResposta.esBuida());
        assertEquals(0, cjtResposta.getValoracio());
        assertEquals(0, cjtResposta.getRespostes().length);
    }

    /**
     * Prova el mètode {@code afegirResposta(Object)} afegint valors de diferents tipus
     * (Integer i String).
     * <p>
     * Verifica que el conjunt creix, que deixa de ser buit, i que els valors
     * recuperats internament coincideixen amb els originals.
     * </p>
     */
    @Test
    public void testAfegirResposta() {
        cjtResposta.afegirResposta(valResposta1);
        cjtResposta.afegirResposta(valResposta2);

        assertFalse(cjtResposta.esBuida());
        assertEquals(2, cjtResposta.getRespostes().length);

        // Verifiquem que el valor dins de la resposta creada sigui el correcte
        assertEquals(valResposta1, cjtResposta.getResposta(0).getValor());
        assertEquals(valResposta2, cjtResposta.getResposta(1).getValor());
    }

    /**
     * Prova que el mètode {@code afegirResposta(Object)} llança {@code NullPointerException}
     * quan s'intenta afegir un valor {@code null}.
     * <p>
     * Això succeeix perquè el {@code switch} intern sobre l'objecte null provoca aquesta excepció.
     * </p>
     */
    @Test(expected = NullPointerException.class)
    public void testAfegirRespostaNull() {
        cjtResposta.afegirResposta(null);
    }

    /**
     * Prova l'accés a una resposta concreta mitjançant {@code getResposta(int)}
     * amb un índex vàlid.
     */
    @Test
    public void testGetRespostaValidIndex() {
        cjtResposta.afegirResposta(valResposta1);
        // Verifiquem que l'objecte retornat conté el valor esperat
        assertEquals(valResposta1, cjtResposta.getResposta(0).getValor());
    }

    /**
     * Prova que {@code getResposta(int)} llança l'excepció {@code ExcIndexIncorrecte}
     * quan l'índex és negatiu.
     */
    @Test(expected = ExcIndexIncorrecte.class)
    public void testGetRespostaNegativeIndex() {
        cjtResposta.getResposta(-1);
    }

    /**
     * Prova que {@code getResposta(int)} llança l'excepció {@code ExcIndexIncorrecte}
     * quan l'índex és igual a la mida del conjunt (índex fora de límits).
     */
    @Test(expected = ExcIndexIncorrecte.class)
    public void testGetRespostaIndexEqualsSize() {
        cjtResposta.afegirResposta(valResposta1);
        cjtResposta.getResposta(1);
    }

    /**
     * Prova el mètode {@code setValoracioEnquesta(int)} amb els valors límit
     * vàlids (0 i 5).
     */
    @Test
    public void testSetValoracioValidRange() {
        cjtResposta.setValoracioEnquesta(0);
        assertEquals(0, cjtResposta.getValoracio());

        cjtResposta.setValoracioEnquesta(5);
        assertEquals(5, cjtResposta.getValoracio());
    }

    /**
     * Prova que {@code setValoracioEnquesta(int)} llança l'excepció
     * {@code ExcValoracioInvalida} quan la valoració és negativa.
     */
    @Test(expected = ExcValoracioInvalida.class)
    public void testSetValoracioNegative() {
        cjtResposta.setValoracioEnquesta(-1);
    }

    /**
     * Prova que {@code setValoracioEnquesta(int)} llança l'excepció
     * {@code ExcValoracioInvalida} quan la valoració és superior al màxim permès (5).
     */
    @Test(expected = ExcValoracioInvalida.class)
    public void testSetValoracioTooLarge() {
        cjtResposta.setValoracioEnquesta(6);
    }

    /**
     * Prova el mètode {@code getRespostes()}, que ha de retornar un array
     * amb els **valors** de les respostes (Object[]), no els objectes Resposta.
     * <p>
     * També es verifica que l'array retornat és una còpia defensiva i que
     * modificar-lo no afecta l'estat intern del conjunt.
     * </p>
     */
    @Test
    public void testGetRespostesAsArray() {
        cjtResposta.afegirResposta(valResposta1);
        cjtResposta.afegirResposta(valResposta2);

        Object[] responses = cjtResposta.getRespostes();
        assertEquals(2, responses.length);

        // La implementació de getRespostes() extreu els valors .getValor()
        assertEquals(valResposta1, responses[0]);
        assertEquals(valResposta2, responses[1]);

        // Verificació de que és una còpia (modificar l'array no afecta el vector intern)
        responses[0] = null;
        assertEquals(valResposta1, cjtResposta.getResposta(0).getValor());
    }
}