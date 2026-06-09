package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença si s'intenta modificar les opcions d'una pregunta i posar-li menys de dues opcions.
 */
public class ExcPoquesOpcions extends RuntimeException {
    public ExcPoquesOpcions() {
        super("No es pot crear una pregunta d'aquest tipus amb menys de dues opcions.");
    }
}
