package edu.upc.prop.askora.domini.respostes;

public class ExcIndexIncorrecte extends RuntimeException {
    public ExcIndexIncorrecte() {
        super("Index fora de rang");
    }
}
