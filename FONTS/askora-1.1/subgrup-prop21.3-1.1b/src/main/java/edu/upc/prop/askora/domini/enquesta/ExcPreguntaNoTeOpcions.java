package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença si s'intenta afegir o modificar les opcions d'una pregunta que no en té.
 */
public class ExcPreguntaNoTeOpcions extends RuntimeException {
    public ExcPreguntaNoTeOpcions() {
        super("Aquest tipus de pregunta no guarda opcions.");
    }
}
