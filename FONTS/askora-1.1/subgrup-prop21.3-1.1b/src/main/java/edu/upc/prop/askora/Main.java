package edu.upc.prop.askora;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

/**
 * Punt d'entrada de l'aplicació Askora.
 *
 * <p>Inicia el controlador de presentació {@link ControladorPresentacio}, el qual s'encarrega d'executar el programa.
 *
 * @see ControladorPresentacio
 * @version 1.1
 * @author Subgrup PROP 21.3
 */
public class Main {

    /**
     * Mètode principal.
     *
     * @param args Arguments de línia de comandes
     * @see ControladorPresentacio
     */
    public static void main(String[] args) {
        new ControladorPresentacio();
    }
}