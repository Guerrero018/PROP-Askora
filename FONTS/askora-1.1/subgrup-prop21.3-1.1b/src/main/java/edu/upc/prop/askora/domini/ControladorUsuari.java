package edu.upc.prop.askora.domini;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

import edu.upc.prop.askora.domini.usuari.*;
import edu.upc.prop.askora.persistencia.PersistenciaUsuaris;

/**
 * Controlador d'operacions d'usuari: registre, autenticació i consulta bàsica.
 *
 * <p>Emmagatzema parelles clau-valor {@code Map<String, Usuari>} i delega la
 * persistència real a {@link PersistenciaUsuaris}. En arrencar, carrega tots els usuaris
 * del fitxer {@code data/users.properties}.
 *
 * @author Christofh Jian Dacuycuy Duquez
 */
public class ControladorUsuari {

    /**
     * Memòria caché d'usuaris en forma de mapa username-Usuari.
     * El username es guarda ja normalitzat (sense espais al voltant).
     */
    private final Map<String, Usuari> usuaris = new HashMap<>();

    // ============================
    //         CONSTRUCTORA
    // ============================

    /**
     * Inicialitza el controlador d'usuaris. Carrega els usuaris del disc cap a la memòria principal.
     */
    public ControladorUsuari() {
        try {
            for (Usuari u : PersistenciaUsuaris.carregar()) {
                // getCurrentUsername() ja ve normalitzat dels constructors d'Usuari
                usuaris.put(u.getUsername(), u);
            }
        } catch (java.io.IOException e) {
            System.err.println("No s'ha pogut carregar usuaris: " + e.getMessage());
        }
    }

    // ==========================
    //         GETTERS
    // ==========================
    /**
     * Inici de sessió: busca per {@code username} i compara la contrasenya.
     * @param username usuari
     * @param contrasenya contrasenya
     * @return l’usuari autenticat o {@code null} si les credencials no són vàlides
     */
    public Usuari login(String username, String contrasenya){
        String key = normalizeKey(username);
        Usuari u = usuaris.get(key);
        if (u == null) throw new ExcLoginIncorrecte();
        if (!u.getContrasenya().equals(contrasenya)) throw new ExcLoginIncorrecte();
        return u;
    }

    // ==========================
    //         CRUD USUARI
    // ==========================
    /**
     * Registra un {@link Enquestador}.
     *
     * @param username nom d’usuari (únic)
     * @param contrasenya contrasenya no buida
     * @param correu correu opcional (pot ser {@code null} o buit)
     * @throws IllegalArgumentException si ja existeix el {@code username}
     *                                  o si les dades són invàlides
     */
    public Usuari registrarEnquestador(String username, String contrasenya, String correu)
            throws java.io.IOException {
        if (existeix(username))
            throw new IllegalArgumentException("El username ja existeix");

        Enquestador e = new Enquestador(username, contrasenya, correu);

        // Guardem a la memòria caché
        usuaris.put(e.getUsername(), e);

        // Persistim un snapshot de tots els usuaris
        PersistenciaUsuaris.guardar(new ArrayList<>(usuaris.values()));

        return e;
    }

    /**
     * Registra un {@link Enquestat}.
     *
     * @param username nom d’usuari (únic)
     * @param contrasenya contrasenya no buida
     * @param correu correu opcional (pot ser {@code null} o buit)
     * @param genere gènere (admet H/h o D/d; es normalitza a {@code "H"} o {@code "D"})
     * @param dataNaixement data de naixement (no futura)
     * @param ciutat ciutat de residència
     * @return l’enquestat creat
     * @throws IllegalArgumentException si ja existeix el {@code username}
     *                                  o si alguna dada és invàlida
     */
    public Usuari registraEnquestat(String username, String contrasenya, String correu,
                                    String genere, String dataNaixement, String ciutat)
            throws java.io.IOException {
        if (existeix(username))
            throw new ExcUsernameJaExisteix();

        LocalDate dataNaix;

        try {
            dataNaix = LocalDate.parse(dataNaixement.trim());
        } catch (DateTimeParseException e) {
            throw new ExcAtributInvalid("El format de la data de naixement és invàlid.");
        }

        Enquestat e = new Enquestat(username, contrasenya, correu, genere, dataNaix, ciutat);

        // Guardem a la memòria cau
        usuaris.put(e.getUsername(), e);

        // Persistim un snapshot de tots els usuaris
        PersistenciaUsuaris.guardar(new ArrayList<>(usuaris.values()));

        return e;
    }

    /**
     * Elimina l’usuari tant de la memòria com del fitxer de persistència {@code users.properties}.
     *
     * <p>El mètode:
     * <ul>
     *   <li>Esborra de la col·lecció en memòria qualsevol usuari amb el nom indicat.</li>
     *   <li>Delegua a {@link PersistenciaUsuaris#eliminar(String)} la supressió del registre al fitxer.</li>
     *   <li>És idempotent: si l’usuari no existeix, no es produeix cap error i no hi ha efecte en memòria.</li>
     * </ul>
     * <strong>Nota:</strong> l’eliminació en memòria es fa abans de persistir; si la persistència falla,
     * l’usuari ja no serà present a la col·lecció en memòria.
     *
     * @param username nom d’usuari a eliminar (no nul ni buit).
     * @throws java.io.IOException si es produeix un error d’E/S en actualitzar {@code users.properties}.
     * @see PersistenciaUsuaris#eliminar(String)
     */
    public void eliminarUsuari(String username) throws java.io.IOException {
        String key = normalizeKey(username);
        if (key == null || key.isEmpty()) return; // idempotent, com abans

        // Esborrem de la memòria cau
        usuaris.remove(key);

        // Esborrem del fitxer de persistència
        PersistenciaUsuaris.eliminar(key);
    }

    // =======================
    //         HELPERS
    // =======================
    /** Comprova si existeix un usuari amb aquest username al mapa en memòria. */
    public boolean existeix(String username){
        String key = normalizeKey(username);
        return key != null && usuaris.containsKey(key);
    }

    /** Normalitza la clau d'usuari per a ús intern al mapa (trim). */
    private static String normalizeKey(String username) {
        if (username == null) return null;
        return username.trim();
    }

}

