package edu.upc.prop.askora.domini.usuari;

/**
 * Usuari de tipus «Enquestador».
 *
 * <p>Subclasse d’{@link Usuari} per a qui crea/gestiona enquestes.
 * No afegeix camps addicionals; existeix per tipar i estendre funcionalitats futures.</p>
 *
 * @author Christofh Jian Dacuycuy Duquez
 */

public class Enquestador extends Usuari {

    //-------------------Constructoras--------------------
    /**
     * Crea un enquestador.
     * @param username nom d'usuari
     * @param contrasenya contrasenya
     * @throws IllegalArgumentException si algun camp obligatori és buit
     */
    public Enquestador(String username, String contrasenya) {
        super(username, contrasenya);
    }

    /**
     * Crea un enquestador amb correu opcional.
     * @param username nom d'usuari
     * @param contrasenya contrasenya
     * @param correu correu (pot ser {@code null} o buit)
     */
    public Enquestador(String username, String contrasenya, String correu) {
        super(username, contrasenya, correu);
    }

}
