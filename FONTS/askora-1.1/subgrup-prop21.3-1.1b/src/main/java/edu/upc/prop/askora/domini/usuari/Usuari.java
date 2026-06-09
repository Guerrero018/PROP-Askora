package edu.upc.prop.askora.domini.usuari;

import java.util.Optional;

/**
 * Classe base abstracta per a usuaris del sistema.
 *
 * <p>Conté el {@code username} (únic), la {@code contrasenya}
 * i el {@code correu} (opcional). Les subclasses especialitzen el comportament
 * (p. ex. {@link Enquestador}, {@link Enquestat}).</p>
 *
 * <p><b>Invariants:</b> {@code username} i {@code contrasenya} no són buits;
 * el correu pot ser {@code null} o buit (si s'usa validació, es fa als controladors).</p>
 *
 * @author Christofh Jian Dacuycuy Duquez
 */

public abstract class Usuari {

    private final String username;
    private String contrasenya;
    private String correu;


    //-------------------Constructoras--------------------

    /**
     * Crea un usuari amb correu opcional.
     * @param username identificador (no buit)
     * @param contrasenya contrasenya (no buida)
     * @param correu correu (pot ser {@code null} o buit)
     * @throws IllegalArgumentException si {@code username} o {@code contrasenya} són buits
     */
    protected Usuari(String username, String contrasenya, String correu) {
        if (!username.matches("^[A-Za-z0-9._-]{3,32}$")) { throw new ExcAtributInvalid("Usuari ha de tenir entre 3 i 32 caràcters i contenir lletres/números/._-"); }
        this.username = requireNonBlank(username, "username");
        setContrasenya(contrasenya);
        setCorreu(correu);
    }

    /**
     * Crea un usuari sense correu inicial.
     * @param username identificador (no buit)
     * @param contrasenya contrasenya (no buida)
     * @throws IllegalArgumentException si {@code username} o {@code contrasenya} són buits
     */
    protected Usuari(String username, String contrasenya) {
        this(username, contrasenya, null);
    }


    //-------------------Setters--------------------

    /**
     * Canvia la contrasenya (no buida).
     * @param contrasenya nova contrasenya
     * @throws IllegalArgumentException si és buida
     */
    public void setContrasenya(String contrasenya) {
        if (contrasenya.length() < 6) throw new ExcAtributInvalid("Contrasenya ha de tenir almenys 6 caràcters.");
        this.contrasenya = contrasenya.trim();
    }

    /**
     * Assigna o esborra el correu. Es permet {@code null} o buit per eliminar-lo.
     * @param correu nou correu o {@code null}
     */
    public void setCorreu(String correu) {
        if (correu != null) {
            String c = correu.trim();
            if (c.isEmpty()) {
                this.correu = null;
                return;
            }
            if (!c.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
                throw new ExcAtributInvalid("El format del correu és invàlid.");
            this.correu = c;
        }
        else this.correu = null;
    }

    //-------------------Getters--------------------

    /** @return el nom d'usuari*/
    public String getUsername() {
        return username;
    }

    /** @return la contrasenya actual */
    public String getContrasenya() {
        return contrasenya;
    }

    /**
     * Retorna el correu si existeix.
     * @return {@link java.util.Optional} amb el correu; buit si no n'hi ha
     */
    public Optional<String> getCorreu() {
        return Optional.ofNullable(correu);
    }


    //-----Excepció camp buit----

    /**
     * Mètode per si l'usuari introdueix una cadena buida o només amb espais,
     * es mostrarà un missatge d'error i es tornarà a demanar una resposta vàlida
     * a l'usuari
     *
     * @param s Text introduït
     * @param camp Camp demanat com a no buit
     * @return la cadena introduïda, amb trim() aplicat
     */
    private static String requireNonBlank(String s, String camp) {
        if (s == null || s.isBlank())
            throw new ExcAtributBuit(camp);
        return s.trim();
    }

}
