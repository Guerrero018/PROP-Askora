package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença si s'intenta fer alguna operació que requereixi que la {@link Enquesta} tengui alguna resposta associada
 * però no en té cap.
 */
public class ExcEnquestaNoTeRespostes extends RuntimeException {
    public ExcEnquestaNoTeRespostes(String nomEnquesta) {
        super("L'enquesta " + nomEnquesta + " no té cap resposta.");
    }
}
