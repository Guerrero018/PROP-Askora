package edu.upc.prop.askora.respostes;

import edu.upc.prop.askora.domini.respostes.RespostaTextValue;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Classe de proves unitàries per a la classe {@code RespostaTextValue}.
 * <p>
 * Verifica el correcte emmagatzematge i recuperació de valors de text,
 * incloent-hi cadenes buides i {@code null}.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */
public class RespostaTextValueTest {

    /**
     * Prova la constructora amb una cadena de text vàlida i verifica
     * que {@code getValor()} retorna el mateix valor.
     */
    @Test
    public void testConstructorAndGetValor() {
        String expected = "Una respuesta de texto";
        RespostaTextValue rt = new RespostaTextValue(expected);
        assertEquals(expected, rt.getValor());
    }

    /**
     * Prova la constructora amb un valor {@code null} i verifica que el valor
     * intern es manté com a {@code null}.
     */
    @Test
    public void testConstructorWithNull() {
        RespostaTextValue rt = new RespostaTextValue(null);
        assertNull(rt.getValor());
    }

    /**
     * Prova la constructora amb una cadena de text buida ("") i verifica
     * que {@code getValor()} retorna la cadena buida.
     */
    @Test
    public void testConstructorWithEmptyString() {
        String expected = "";
        RespostaTextValue rt = new RespostaTextValue(expected);
        assertEquals(expected, rt.getValor());
    }

    /**
     * Prova el mètode {@code setValor(Object)} assignant una nova cadena
     * de text i verifica el canvi.
     */
    @Test
    public void testSetValor() {
        RespostaTextValue rt = new RespostaTextValue("Inicial");
        String newValue = "Nuevo valor textual";
        rt.setValor(newValue);
        assertEquals(newValue, rt.getValor());
    }
}