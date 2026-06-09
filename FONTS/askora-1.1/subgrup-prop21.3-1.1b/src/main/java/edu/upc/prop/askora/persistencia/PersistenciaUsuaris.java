package edu.upc.prop.askora.persistencia;

import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.domini.usuari.Enquestat;
import edu.upc.prop.askora.domini.usuari.Usuari;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Gestió de persistència d'usuaris en un fitxer {@code users.properties}.
 *
 * <p>Aquesta classe utilitària encapsula la lectura i l'escriptura d'usuaris
 * del sistema (tipus {@code ENQUESTADOR}, {@code ENQUESTAT} i base {@code USUARI})
 * en un arxiu de propietats sota el directori {@code data/}. No manté estat intern
 * i tots els mètodes són estàtics.</p>
 *
 * <h2>Esquema del fitxer {@code users.properties}</h2>
 * Per a cada usuari es creen claus prefixades amb {@code user.&lt;username&gt;.}:
 * <pre>{@code
 * user.<username>.type=ENQUESTADOR|ENQUESTAT|USUARI
 * user.<username>.password=********
 * user.<username>.email=correu@exemple.com       # opcional
 * # Camps addicionals per a ENQUESTAT
 * user.<username>.genere=H|D
 * user.<username>.naix=YYYY-MM-DD
 * user.<username>.ciutat=NomCiutat
 * }</pre>
 *
 * <h2>Codificació i compatibilitat</h2>
 * Les propietats es llegeixen/escriuen amb {@link java.util.Properties}, que utilitza
 * codificació ISOi escapes Unicode per defecte. Es crea el directori {@code data/}
 * si no existeix. Els mètodes són "idempotents" quan és possible (per exemple, eliminar un
 * usuari inexistent no produeix error).
 *
 * <p><strong>Nota:</strong> Aquesta classe no és thread-safe; si s'utilitza des de diversos
 * fils, coordina l'accés extern al fitxer.</p>
 *
 * @author Christofh Jian Dacuycuy Duquez
 */
public class PersistenciaUsuaris {
    private PersistenciaUsuaris(){}

    private static final Path ROOT = Path.of("data");
    private static final Path FILE = ROOT.resolve("users.properties");

    /**
     * Llegeix tots els usuaris des de {@code users.properties}.
     *
     * <p>Si el fitxer no existeix, retorna una llista buida. Per a cada entrada,
     * es reconstrueix el tipus concret d'usuari a partir de la clau
     * {@code user.&lt;u&gt;.type}. En el cas d'{@code ENQUESTAT} s'afegeixen els camps
     * de gènere, data de naixement i ciutat si hi són presents.</p>
     *
     * @return llista d'usuaris carregats; possiblement buida però mai {@code null}.
     * @throws IOException si es produeix un error d'E/S en llegir el fitxer.
     */
    public static List<Usuari> carregar() throws IOException {
        List<Usuari> out = new ArrayList<>();
        if (!Files.exists(FILE)) {
            Files.createDirectories(ROOT);
            return out;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
        }

        // trobar tots els users per prefix "user."
        p.stringPropertyNames().stream()
                .filter(k -> k.startsWith("user.") && k.endsWith(".type"))
                .map(k -> k.substring("user.".length(), k.length()-".type".length()))
                .distinct()
                .sorted()
                .forEach(u -> {
                    String type = p.getProperty("user."+u+".type", "");
                    String pass = p.getProperty("user."+u+".password", "");
                    String mail = p.getProperty("user."+u+".email", null);

                    if ("ENQUESTADOR".equals(type)){
                        if (mail == null || mail.isBlank()){
                            out.add(new Enquestador(u, pass));
                        } else {
                            out.add(new Enquestador(u, pass, mail));
                        }
                    } else if ("ENQUESTAT".equals(type)){
                        String gen = p.getProperty("user."+u+".genere","H");
                        String naix = p.getProperty("user."+u+".naix","2000-01-01");
                        String ciutat = p.getProperty("user."+u+".ciutat","");

                        java.time.LocalDate dn;
                        try { dn = java.time.LocalDate.parse(naix); }
                        catch (Exception ex) { dn = java.time.LocalDate.of(2000,1,1); }

                        if (mail == null || mail.isBlank()){
                            out.add(new Enquestat(u, pass, gen, dn, ciutat));
                        } else {
                            out.add(new Enquestat(u, pass, mail, gen, dn, ciutat));
                        }
                    } else {
                        System.err.println("Usuari '" + u + "' amb tipus desconegut: " + type + " (s'ignora)");
                    }
                });
        return out;
    }

    /**
     * Escriu tots els usuaris al fitxer {@code users.properties}, sobreescrivint el contingut anterior.
     *
     * <p>Els usuaris es serialitzen amb l'esquema documentat a la classe.
     * Es crea el directori arrel si no existeix i es persisteixen totes les claus
     * necessàries en funció del tipus.</p>
     *
     * @param usuaris llista d'usuaris a persistir. Si està buida, es generarà un fitxer sense entrades.
     * @throws IOException si es produeix un error d'E/S en escriure el fitxer.
     */
    public static void guardar(List<Usuari> usuaris) throws IOException {
        Files.createDirectories(ROOT);
        Properties p = new Properties();

        for (Usuari u : usuaris){
            String base = "user." + u.getUsername();
            if (u instanceof Enquestador){
                p.setProperty(base+".type", "ENQUESTADOR");
            } else if (u instanceof Enquestat enq){
                p.setProperty(base+".type", "ENQUESTAT");
                p.setProperty(base+".genere", enq.getGenere());
                p.setProperty(base+".naix", enq.getDataNaixement().toString());
                p.setProperty(base+".ciutat", enq.getCiutat());
            } else {
                p.setProperty(base+".type", "USUARI");
            }
            p.setProperty(base+".password", u.getContrasenya());
            u.getCorreu().ifPresent(mail -> p.setProperty(base+".email", mail));
        }

        try (OutputStream out = Files.newOutputStream(FILE)){
            p.store(out, "Askora users");
        }
    }


    /**
     * Elimina totes les claus {@code user.&lt;username&gt;.*} de {@code users.properties} i desa els canvis.
     *
     * <p>Si el fitxer no existeix no es fa res. L'operació és idempotent: eliminar
     * un nom d'usuari inexistent no modifica res ni provoca error.</p>
     *
     * @param username nom d'usuari a eliminar (no nul ni buit).
     * @throws IOException si es produeix un error d'E/S en actualitzar el fitxer.
     */
    public static void eliminar(String username) throws IOException {
        if (!Files.exists(FILE)) return;
        var p = new java.util.Properties();
        try (var in = Files.newInputStream(FILE)) { p.load(in); }
        // recopilar claus a eliminar
        var toErase = new java.util.ArrayList<String>();
        for (String k : p.stringPropertyNames()){
            if (k.startsWith("user."+username+".")) toErase.add(k);
        }
        toErase.forEach(p::remove);
        try (var out = Files.newOutputStream(FILE)) { p.store(out, "Askora users"); }
    }

}
