package edu.upc.prop.askora.domini.respostes;

public class ExcValorBuit extends RuntimeException {
    public ExcValorBuit() {
        super("Valor no pot ser buit");
    }
}
