package edu.upc.prop.askora.respostes;

import edu.upc.prop.askora.domini.respostes.RespostaMultiple;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Classe de proves unitàries per a la classe {@link RespostaMultiple}.
 * <p>
 * Verifica el correcte funcionament de totes les constructores i la lògica
 * del mètode {@code setValor(Object)} amb els diferents formats d'entrada per
 * a una resposta d'opció múltiple.
 * </p>
 *
 * @see RespostaMultiple
 * @author Izan Guerrero Sevilla
 */
public class RespostaMultipleTest {

    /**
     * Prova la constructora per defecte (sense arguments).
     * Verifica que el valor inicial és un Vector buit.
     */
    @Test
    public void testConstructorBuit() {
        RespostaMultiple rm = new RespostaMultiple();
        assertNotNull(rm.getValor());
        assertTrue(((Vector<?>) rm.getValor()).isEmpty());
    }

    /**
     * Prova la constructora que accepta un {@link java.util.Vector} de String.
     * Verifica el contingut i que es fa una còpia defensiva.
     */
    @Test
    public void testConstructorAmbVector() {
        Vector<String> opcionsOriginals = new Vector<>(Arrays.asList("A", "B", "C"));
        RespostaMultiple rm = new RespostaMultiple(opcionsOriginals);

        assertEquals(opcionsOriginals, rm.getValor());

        opcionsOriginals.add("D");
        assertEquals(3, ((Vector<?>) rm.getValor()).size()); // La resposta no ha d'haver canviat
    }

    /**
     * Prova la constructora que accepta una {@link java.util.Collection} de String.
     */
    @Test
    public void testConstructorAmbCollection() {
        Collection<String> opcions = Arrays.asList("X", "Y");
        RespostaMultiple rm = new RespostaMultiple(opcions);
        assertEquals(new Vector<>(opcions), rm.getValor());
    }

    /**
     * Prova la constructora que accepta {@code varargs} (String...).
     */
    @Test
    public void testConstructorAmbVarargs() {
        RespostaMultiple rm = new RespostaMultiple("Op1", "Op2");
        Vector<String> expected = new Vector<>(Arrays.asList("Op1", "Op2"));
        assertEquals(expected, rm.getValor());
    }

    /**
     * Prova la constructora amb qualsevol de les signatures rebent {@code null}.
     * Ha de resultar en un Vector buit.
     */
    @Test
    public void testConstructorAmbNull() {
        RespostaMultiple rmVectorNull = new RespostaMultiple((Vector<String>) null);
        assertTrue(((Vector<?>) rmVectorNull.getValor()).isEmpty());

        RespostaMultiple rmCollectionNull = new RespostaMultiple((Collection<String>) null);
        assertTrue(((Vector<?>) rmCollectionNull.getValor()).isEmpty());

        RespostaMultiple rmVarargsNull = new RespostaMultiple((String[]) null);
        assertTrue(((Vector<?>) rmVarargsNull.getValor()).isEmpty());
    }

    /**
     * Prova el mètode {@code getValor()} i la seva consistència.
     */
    @Test
    public void testGetValor() {
        Vector<String> expected = new Vector<>(List.of("Valor Únic"));
        RespostaMultiple rm = new RespostaMultiple(expected);
        assertEquals(expected, rm.getValor());
        assertTrue(rm.getValor() instanceof Vector);
    }

    /**
     * Prova que {@code setValor(null)} buida la col·lecció interna.
     */
    @Test
    public void testSetValorAmbNull() {
        RespostaMultiple rm = new RespostaMultiple("Inicial");
        rm.setValor(null);
        assertTrue(((Vector<?>) rm.getValor()).isEmpty());
    }

    /**
     * Prova {@code setValor} amb un objecte de tipus {@code Vector<String>}.
     * Es verifica que es fa una còpia defensiva.
     */
    @Test
    public void testSetValorAmbVector() {
        RespostaMultiple rm = new RespostaMultiple();
        Vector<String> nouVector = new Vector<>(Arrays.asList("N1", "N2"));

        rm.setValor(nouVector);
        assertEquals(nouVector, rm.getValor());

        nouVector.add("N3");
        assertEquals(2, ((Vector<?>) rm.getValor()).size()); // Ha de mantenir 2 elements
    }

    /**
     * Prova {@code setValor} amb un objecte de tipus {@code Collection<String>} (e.g., List).
     */
    @Test
    public void testSetValorAmbCollection() {
        RespostaMultiple rm = new RespostaMultiple();
        Collection<String> novaCol = Arrays.asList("Col1", "Col2", "Col3");

        rm.setValor(novaCol);
        assertEquals(new Vector<>(novaCol), rm.getValor());
    }

    /**
     * Prova {@code setValor} amb un array d'Objectes ({@code Object[]}).
     * Verifica que tots els elements es converteixen a String.
     */
    @Test
    public void testSetValorAmbObjectArray() {
        RespostaMultiple rm = new RespostaMultiple();
        Object[] objectArray = new Object[]{"String", 123, null}; // El null es converteix a ""

        rm.setValor(objectArray);

        Vector<String> expected = new Vector<>(Arrays.asList("String", "123", ""));
        assertEquals(expected, rm.getValor());
    }

    /**
     * Prova {@code setValor} amb un objecte qualsevol que no sigui cap dels tipus
     * anteriors. Ha de resultar en un Vector amb l'única selecció de la seva
     * representació {@code toString()}.
     */
    @Test
    public void testSetValorAmbObjecteSimple() {
        RespostaMultiple rm = new RespostaMultiple();
        Integer valorSimple = 42; // Es tracta com una única selecció

        rm.setValor(valorSimple);

        Vector<String> expected = new Vector<>(List.of("42"));
        assertEquals(expected, rm.getValor());
    }

    /**
     * Prova un cas amb un {@code Object} amb una cadena de text, per assegurar
     * que es tracta com una única selecció.
     */
    @Test
    public void testSetValorAmbStringSimple() {
        RespostaMultiple rm = new RespostaMultiple();
        String valorSimple = "Seleccio Unica";

        rm.setValor(valorSimple);

        Vector<String> expected = new Vector<>(List.of("Seleccio Unica"));
        assertEquals(expected, rm.getValor());
    }
}