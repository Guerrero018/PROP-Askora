package edu.upc.prop.askora.domini.respostes;

public class ExcRespostaNull extends RuntimeException {
    public ExcRespostaNull() {
        super("La resposta no pot ser null.");
    }
}
