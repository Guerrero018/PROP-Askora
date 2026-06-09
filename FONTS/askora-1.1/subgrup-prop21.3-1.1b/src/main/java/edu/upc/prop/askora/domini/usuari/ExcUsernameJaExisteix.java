package edu.upc.prop.askora.domini.usuari;

public class ExcUsernameJaExisteix extends RuntimeException {
    public ExcUsernameJaExisteix() {
        super("Aquest nom d'usuari ja està registrat.");
    }
}
