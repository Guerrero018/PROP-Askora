package edu.upc.prop.askora.domini.enquesta;

/**
 * Excepció que es llença quan s'intenta crear una enquesta i l'usuari ja en té una amb el mateix títol
 */
public class ExcEnquestaJaExisteix extends RuntimeException {
    public ExcEnquestaJaExisteix() {
        super("Ja has creat una enquesta amb aquest títol");
    }
}
