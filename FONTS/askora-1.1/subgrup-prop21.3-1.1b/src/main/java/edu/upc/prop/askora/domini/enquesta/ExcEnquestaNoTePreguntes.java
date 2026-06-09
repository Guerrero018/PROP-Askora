package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença quan s'intenta guardar una {@link Enquesta} sense haver afegit cap {@link Pregunta}.
 */
public class ExcEnquestaNoTePreguntes extends RuntimeException {
    public ExcEnquestaNoTePreguntes() {
        super("L'enquesta ha de tenir almenys una pregunta");
    }
}
