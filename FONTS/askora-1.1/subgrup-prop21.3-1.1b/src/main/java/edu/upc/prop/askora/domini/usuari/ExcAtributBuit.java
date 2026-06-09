package edu.upc.prop.askora.domini.usuari;

public class ExcAtributBuit extends RuntimeException {
    public ExcAtributBuit(String atribut) {
        super(atribut + " no pot ser buit.");
    }
}
