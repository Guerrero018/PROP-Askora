package edu.upc.prop.askora.domini.usuari;

public class ExcLoginIncorrecte extends RuntimeException {
    public ExcLoginIncorrecte() {
        super("Credencials incorrectes o usuari inexistent.");
    }
}
