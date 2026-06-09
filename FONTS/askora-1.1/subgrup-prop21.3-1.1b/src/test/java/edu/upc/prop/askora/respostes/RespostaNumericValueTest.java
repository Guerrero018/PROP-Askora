package edu.upc.prop.askora.respostes;

import edu.upc.prop.askora.domini.respostes.RespostaNumericValue;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Classe de proves unitàries per a la classe {@code RespostaNumericValue}.
 * <p>
 * Verifica el correcte emmagatzematge i recuperació de valors numèrics de tipus {@code int},
 * incloent-hi casos positius, zero, negatius i valors límit.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */
public class RespostaNumericValueTest {

    /**
     * Prova la constructora amb un valor sencer positiu.
     * <p>
     * S'utilitza {@code assertEquals(int, Object)} per aprofitar l'autoboxing de Java
     * en comparar el valor sencer esperat amb l'{@code Object} retornat per {@code getValor()}.
     * </p>
     */
    @Test
    public void testConstructorAndGetValorPositive() {
        int expected = 42;
        RespostaNumericValue rn = new RespostaNumericValue(expected);
        // getValor retorna Object (Integer autoboxed)
        assertEquals(expected, rn.getValor());
    }

    /**
     * Prova la constructora amb el valor sencer zero (0).
     */
    @Test
    public void testConstructorAndGetValorZero() {
        int expected = 0;
        RespostaNumericValue rn = new RespostaNumericValue(expected);
        assertEquals(expected, rn.getValor());
    }

    /**
     * Prova la constructora amb un valor sencer negatiu.
     */
    @Test
    public void testConstructorAndGetValorNegative() {
        int expected = -10;
        RespostaNumericValue rn = new RespostaNumericValue(expected);
        assertEquals(expected, rn.getValor());
    }

    /**
     * Prova la constructora amb el valor màxim representable per un {@code int}
     * ({@code Integer.MAX_VALUE}).
     */
    @Test
    public void testConstructorAndGetValorMax() {
        int expected = Integer.MAX_VALUE;
        RespostaNumericValue rn = new RespostaNumericValue(expected);
        assertEquals(expected, rn.getValor());
    }

    /**
     * Prova el mètode {@code setValor(int)} (el mètode sobrecarregat que accepta
     * el tipus primitiu) assignant un nou valor sencer i verifica el canvi.
     */
    @Test
    public void testSetValor() {
        RespostaNumericValue rn = new RespostaNumericValue(10);
        int newValue = 99;
        rn.setValor(newValue);
        assertEquals(newValue, rn.getValor());
    }
}