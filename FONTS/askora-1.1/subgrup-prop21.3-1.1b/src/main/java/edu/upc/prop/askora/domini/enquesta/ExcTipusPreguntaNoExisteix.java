package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença si s'intenta crear un tipus de pregunta que no existeix.
 */
public class ExcTipusPreguntaNoExisteix extends RuntimeException {
    public ExcTipusPreguntaNoExisteix(String message) {
        super("El tipus de pregunta " + message + " no és un tipus vàlid.");
    }
}
