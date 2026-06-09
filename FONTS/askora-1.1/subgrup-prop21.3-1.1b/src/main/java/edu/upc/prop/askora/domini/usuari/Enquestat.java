package edu.upc.prop.askora.domini.usuari;

import java.time.LocalDate;

/**
 * Usuari de tipus «Enquestat».
 *
 * <p>Representa un participant que respon enquestes. Conté el gènere (normalitzat a
 * {@code "H"} o {@code "D"}), la data de naixement i la ciutat.</p>
 *
 * <p><b>Invariants:</b> gènere H/D, data no futura, ciutat no buida.</p>
 *
 * @author Christofh Jian Dacuycuy Duquez
 */
public class Enquestat extends Usuari {

    private String genere;
    private LocalDate dataNaixement;
    private String ciutat;


    //-------------------Constructoras--------------------

    /**
     * Crea un enquestat.
     *
     * @param username nom d’usuari
     * @param contrasenya contrasenya
     * @param genere gènere (H/h o D/d; es normalitza internament a {@code "H"} o {@code "D"})
     * @param dataNaixement data de naixement (no futura)
     * @param ciutat ciutat de residència
     * @throws IllegalArgumentException si algun camp és invàlid (p. ex. gènere diferent d’H/D)
     */
    public Enquestat(String username, String contrasenya,
                     String genere, LocalDate dataNaixement, String ciutat) {
        super(username, contrasenya);
        setGenere(genere);
        setDataNaixement(dataNaixement);
        setCiutat(ciutat);
    }

    /**
     * Igual que l’anterior però amb correu opcional.
     * @param correu correu (pot ser {@code null} o buit)
     */
    public Enquestat(String username, String contrasenya, String correu,
                     String genere, LocalDate dataNaixement, String ciutat) {
        super(username, contrasenya, correu);
        setGenere(genere);
        setDataNaixement(dataNaixement);
        setCiutat(ciutat);
    }

    //-------------------Setters--------------------

    /**
     * Assigna el gènere normalitzant-lo a {@code "H"} o {@code "D"}.
     * @param genere valor introduït per l’usuari
     * @throws IllegalArgumentException si no és H/D (admet minúscules)
     */
    public void setGenere(String genere) { this.genere = normalizeGenere(genere); }

    /**
     * Canvia la data de naixement (no pot ser futura).
     * @param dataNaixement data
     * @throws IllegalArgumentException si és {@code null} o futura
     */
    public void setDataNaixement(LocalDate dataNaixement) {
        this.dataNaixement = requireValidDate(dataNaixement);
    }

    /**
     * Canvia la ciutat (no buida).
     * @param ciutat ciutat
     * @throws IllegalArgumentException si és buida
     */
    public void setCiutat(String ciutat) {
        this.ciutat = requireNonBlank(ciutat, "Ciutat");
    }


    //-------------------Getters--------------------

    /** @return gènere normalitzat ({@code "H"} o {@code "D"}) */
    public String getGenere() {
        return genere;
    }

    /** @return data de naixement */
    public LocalDate getDataNaixement() {
        return dataNaixement;
    }

    /** @return ciutat actual */
    public String getCiutat() {
        return ciutat;
    }

    /**
     * Normalitza/valida el gènere.
     * <ul>
     *   <li>{@code "h"/"H" -> "H"}</li>
     *   <li>{@code "d"/"D" -> "D"}</li>
     * </ul>
     * @param g entrada de gènere
     * @return {@code "H"} o {@code "D"}
     * @throws IllegalArgumentException si {@code g} és nul, buit o no és H/D
     */
    public static String normalizeGenere(String g) {
        if (g == null || g.isEmpty()) throw new ExcAtributBuit("Gènere");
        String s = g.trim();
        if (s.equalsIgnoreCase("H")) return "H";
        if (s.equalsIgnoreCase("D")) return "D";
        throw new ExcAtributInvalid("El gènere ha de ser Home o Dona");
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

    //-----Excepció Date vàlida----
    /**
     * Mètode per si l'usuari introdueix una data no vàlida.
     * Es mostrarà un missatge d'error i es tornarà a demanar una resposta vàlida
     * a l'usuari
     *
     * @param d Data introduïda
     * @return la Data introduïda
     */
    private static LocalDate requireValidDate(LocalDate d) {
        if (d == null)
            throw new ExcAtributBuit("dataNaixement");
        if (d.isAfter(LocalDate.now()))
            throw new ExcAtributInvalid("dataNaixement no pot ser una data futura.");
        return d;
    }

}
