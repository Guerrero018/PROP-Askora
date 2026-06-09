package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença si s'intenta accedir a una pregunta o una plantilla d'enquesta utilitzant un índex invalid.
 */
public class ExcIndexNoValid extends RuntimeException {
    public ExcIndexNoValid(int index) {
        super("L'índex " + index + " no és vàlid.");
    }
}
