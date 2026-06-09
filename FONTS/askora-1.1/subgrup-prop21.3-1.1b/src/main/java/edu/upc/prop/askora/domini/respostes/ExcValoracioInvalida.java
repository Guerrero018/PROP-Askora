package edu.upc.prop.askora.domini.respostes;

public class ExcValoracioInvalida extends RuntimeException {
    public ExcValoracioInvalida() {
        super("La valoració ha d'estar entre 0 i 5");
    }
}
