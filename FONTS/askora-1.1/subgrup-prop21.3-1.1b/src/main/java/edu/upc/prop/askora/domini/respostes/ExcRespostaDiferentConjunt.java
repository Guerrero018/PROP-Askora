package edu.upc.prop.askora.domini.respostes;

public class ExcRespostaDiferentConjunt extends RuntimeException {
    public ExcRespostaDiferentConjunt() {
        super("La resposta no pertany al mateix conjunt de respostes");
    }
}
