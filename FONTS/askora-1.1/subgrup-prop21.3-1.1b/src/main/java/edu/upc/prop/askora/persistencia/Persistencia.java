package edu.upc.prop.askora.persistencia;

import edu.upc.prop.askora.domini.enquesta.Enquesta;
import edu.upc.prop.askora.domini.enquesta.EnquestaImpl;
import edu.upc.prop.askora.domini.respostes.*;
import edu.upc.prop.askora.domini.usuari.Enquestador;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Persistència del sistema, s'encarrega de gestionar les dades dels usuaris.
 * - Enquestes: survey.json + responses.json/csv
 * - Carrega respostes a memòria a l'iniciar menú del propietari
 *
 * @author Christofh Jian Dacuycuy Duquez
 */
public class Persistencia {
    private Persistencia(){}

    private static final Path ROOT = Path.of("data");
    private static final Path ENQUESTES = ROOT.resolve("enquestes");
    private static final DateTimeFormatter DF = DateTimeFormatter.ISO_LOCAL_DATE;



    // ===================== ENQUESTES =====================

    /**
     * Desa un borrador de l’enquesta en format JSON mínim a {@code <owner>/<slug>/state.json}.
     *
     * <p>Comportament:
     * <ul>
     *   <li>Crea el directori de la enquesta si no existeix.</li>
     *   <li>Serialitza l’objecte a JSON amb {@code jsonEnquesta(e)}.</li>
     *   <li>Sobreescriu el fitxer si ja existeix (UTF-8).</li>
     * </ul>
     *
     * @param e instància de l’enquesta a serialitzar com a borrador.
     * @throws IOException si es produeix un error d’E/S en crear carpetes o escriure el fitxer.
     * @see #exportarEnquestaJSON(Enquesta)
     */
    public static void guardarBorradorEnquesta(Enquesta e) throws IOException {
        Path d = ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
        Files.createDirectories(d);
        Path f = d.resolve("state.json");
        Files.writeString(f, jsonEnquesta(e), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * Exporta l’enquesta en format JSON canònic a {@code survey.json} i retorna la ruta del fitxer.
     *
     * <p>Comportament:
     * <ul>
     *   <li>El directori és {@code <owner>/<slug>} a sota de {@code ENQUESTES}.</li>
     *   <li>El contingut és el JSON complet produït per {@code jsonEnquesta(e)}.</li>
     *   <li>El fitxer es crea o es trunca si ja existia (UTF-8).</li>
     * </ul>
     *
     * @param e enquesta a exportar.
     * @return {@link Path} absolut del fitxer {@code survey.json}.
     * @throws IOException si hi ha errors d’E/S en crear carpetes o escriure el fitxer.
     */
    public static Path exportarEnquestaJSON(Enquesta e) throws IOException {
        Path d = ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
        Files.createDirectories(d);
        Path f = d.resolve("survey.json");
        Files.writeString(f, jsonEnquesta(e), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return f;
    }

    /**
     * Exporta totes les respostes de l’enquesta a CSV (matriu P1..Pn per fila) i retorna la ruta.
     *
     * <p>Format:
     * <ul>
     *   <li>Primera línia: capçalera {@code P1,P2,...,Pn}, on {@code n = numPreguntes(e)}.</li>
     *   <li>Una línia per conjunt de respostes ({@code CjtResposta}).</li>
     *   <li>Les cel·les es transformen amb {@code valueOfResposta(...)} i s’escapen amb {@code csvCell(...)}.</li>
     *   <li>Les respostes inexistents es deixen buides.</li>
     * </ul>
     *
     * @param e enquesta d’origen.
     * @return {@link Path} al fitxer {@code responses.csv}.
     * @throws IOException si falla l’escriptura del fitxer.
     */
    public static Path exportarRespostesCSV(Enquesta e) throws IOException {
        // Totes les respostes de l’enquesta (una CjtResposta per enquestat).
        List<CjtResposta> cjts = e.getCjtRespostes();

        // Directori de la enquesta: data/enquestes/<owner>/<slug>/
        Path d = ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
        Files.createDirectories(d);
        Path f = d.resolve("responses.csv");

        // Nombre total de columnes = nombre de preguntes de l’enquesta.
        int cols = numPreguntes(e);
        try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            // Capçalera: P1,P2,...,Pn (identificadors de cada pregunta).
            for (int j=0;j<cols;j++){
                if (j>0) w.write(",");
                w.write("P"+(j+1));
            }
            w.write("\n");

            // Una fila per cada conjunt de respostes (cada enquestat).
            for (var c : cjts){
                Object[] rr = c.getRespostes(); // ja aplanades per CjtRespostaImpl
                for (int j = 0; j < cols; j++){
                    if (j > 0) w.write(",");
                    // Si falta alguna resposta (vector més curt que numPreguntes),
                    // omplim amb null per mantenir la matriu rectangular.
                    Object cell = (j < rr.length) ? rr[j] : null;
                    // Les cel·les ja són valors plans; csvCell només s'encarrega d'escapar.
                    w.write(csvCell(cell));
                }
                w.write("\n");
            }
        }
        return f;
    }

    /**
     * Exporta les respostes amb metadades a JSON i retorna la ruta del fitxer.
     *
     * <p>Es genera un array d’objectes amb l’esquema:
     * <pre>
     * [
     *   {
     *     "user": "&lt;username enquestat&gt;",
     *     "valoracio": &lt;enter o null&gt;,
     *     "answers": [ &lt;valor o array segons tipus&gt;, ... ] // longitud = numPreguntes(e)
     *   },
     *   ...
     * ]
     * </pre>
     * Les respostes múltiples es serialitzen com a arrays de cadenes; els valors nuls es conserven com {@code null}.
     *
     * @param e enquesta d’origen.
     * @return {@link Path} al fitxer {@code responses.json}.
     * @throws IOException si falla l’escriptura del fitxer.
     */
    public static Path exportarRespostesJSON(Enquesta e) throws IOException {
        // Directori on es guardarà el JSON de respostes.
        Path d = ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
        Files.createDirectories(d);
        Path f = d.resolve("responses.json");

        List<CjtResposta> cjts = e.getCjtRespostes();
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i=0;i<cjts.size();i++){
            CjtResposta c = cjts.get(i);
            sb.append("  {");

            // Camp user: identificador de l’enquestat.
            sb.append("\"user\":").append(quote(c.getUsernameEnquestat())).append(",");

            // Camp valoracio: pot ser enter o null si l’usuari no ha valorat l’enquesta.
            int v = c.getValoracio();
            sb.append("\"valoracio\":").append(v).append(",");

            // Camp answers: array amb una posició per cada pregunta.
            sb.append("\"answers\":");
            int p = numPreguntes(e);
            Object[] rr = c.getRespostes(); // ja aplanades per CjtRespostaImpl
            Object[] arr = new Object[p];
            for (int j = 0; j < p; j++){
                // Mateixa lògica que al CSV: si falta alguna resposta, usem null.
                Object cell = (j < rr.length) ? rr[j] : null;
                // El valor ja està aplanat; arrayJson(value(...)) s'encarrega del JSON.
                arr[j] = cell;
            }
            // arrayJson genera el JSON de l’array amb value() intern.
            sb.append(arrayJson(arr));


            sb.append("}");
            if (i<cjts.size()-1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        Files.writeString(f, sb.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return f;
    }

    /**
     * Carrega totes les enquestes d’un enquestador (owner) explorant el seu directori.
     *
     * <p>Estratègia:
     * <ol>
     *   <li>Prioritza {@code survey.json} com a font canònica.</li>
     *   <li>Importa borradors {@code state.json}/{@code state.ser} només si el codi (owner + "_" + slug) no s’ha carregat.</li>
     *   <li>Ignora errors puntuals en un borrador per no bloquejar la resta.</li>
     * </ol>
     * Retorna una llista possiblement buida si l’owner no té cap carpeta.
     *
     * @param owner username de l’enquestador.
     * @return llista d’{@code Enquesta} carregades.
     * @throws RuntimeException si hi ha un error d’E/S inesperat en el recorregut.
     * @see #importarEnquestaCompleta(Path)
     */
    public static List<Enquesta> carregarEnquestesOwner(String owner){
        Path d = ownerDir(owner);
        if (!Files.isDirectory(d)) return new ArrayList<>();

        try {
            List<Enquesta> out = new ArrayList<>();
            Set<String> loaded = new HashSet<>();

            // 1) survey.json
            var surveys = Files.walk(d, 2)
                    .filter(p -> p.getFileName().toString().equals("survey.json"))
                    .sorted()
                    .toList();
            for (Path s : surveys){
                Enquesta e = importarEnquestaCompleta(s);
                String code = codiDe(e); // owner + "_" + slug(titol)
                if (loaded.add(code)) out.add(e);
            }

            // 2) Esborranys state.json
            var drafts = Files.walk(d, 2)
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.equals("state.json");
                    })
                    .sorted()
                    .toList();

            for (Path p : drafts){
                try {
                    Enquesta e = importarEnquestaCompleta(p);
                    String code = codiDe(e);
                    if (loaded.add(code)) out.add(e);
                } catch (Exception ignore){}
            }
            return out;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Importa una enquesta des d’un fitxer JSON generat pel nostre exportador.
     *
     * <p>Espera un esquema amb les claus principals {@code titol}, {@code owner}, {@code descripcio}
     * i un array {@code preguntes} on cada item conté {@code enunciat}, {@code descripcio},
     * {@code obligatoria}, {@code tipus} i (opcionalment) {@code opcions}.
     * Els tipus es normalitzen per a l’API de construcció interna.
     *
     * @param file ruta del fitxer JSON d’entrada.
     * @return instància d’{@code Enquesta} reconstruïda.
     * @throws IOException si falla la lectura del fitxer.
     */
    public static Enquesta importarEnquestaJSON(Path file) throws IOException {
        String json = Files.readString(file, StandardCharsets.UTF_8);
        Map<String,Object> m = parseSimpleJson(json);

        String titol = (String) m.get("titol");
        String owner = (String) m.get("owner");
        String descripcio = (String) m.get("descripcio");

        String dataStr = (String) m.get("data");

        Enquesta e = new EnquestaImpl(
                titol,
                new Enquestador(owner, "__owner__"),
                descripcio
        );

        if (dataStr != null && !dataStr.isBlank()) {
            try {
                LocalDate fechaReal = LocalDate.parse(dataStr, DF);
                e.setDataCreacio(fechaReal);
            } catch (Exception ex) {
                System.err.println("Warning: No se pudo parsear la fecha del JSON: " + dataStr);
            }
        }

        @SuppressWarnings("unchecked")
        List<Map<String,Object>> preguntes = (List<Map<String,Object>>) m.get("preguntes");
        for (Map<String,Object> p : preguntes){
            String enunc = (String) p.get("enunciat");
            String desc = (String) p.get("descripcio");
            boolean oblig = Boolean.TRUE.equals(p.get("obligatoria"));
            String tipus = (String) p.get("tipus");
            String tipusCtor = tipus;

            @SuppressWarnings("unchecked")
            List<String> ops = (List<String>) p.getOrDefault("opcions", List.of());
            e.afegirPregunta(enunc, desc, oblig, tipusCtor, ops.toArray(String[]::new));
        }
        return e;
    }

    /**
     * Llegeix {@code responses.json} dins la carpeta d’una enquesta i
     * reconstrueix els {@code CjtResposta} afegint-los a {@code e}.
     *
     * <p>Comportament:
     * <ul>
     *   <li>Si el fitxer no existeix o està buit, no fa res.</li>
     *   <li>Per a cada item: crea un {@code CjtRespostaImpl}, mapeja cada resposta segons el tipus
     *   (numèrica, múltiple, text) i aplica la valoració si n’hi ha.</li>
     * </ul>
     *
     * @param e enquesta de destí (on s’afegiran les respostes).
     * @param surveyDir directori de la enquesta que conté {@code responses.json}.
     * @throws IOException si falla la lectura del fitxer.
     */
    private static void importarRespostesJSON(Enquesta e, Path surveyDir) throws IOException {
        Path f = surveyDir.resolve("responses.json");
        if (!Files.exists(f)) return;
        String json = Files.readString(f, StandardCharsets.UTF_8).trim();
        if (json.isEmpty() || json.equals("[]")) return;

        // Split per objectes { ... } al nivell 1 de l'array
        List<String> items = splitennivellsObjects(json);
        for (String item : items){
            // Recuperem metadades de la resposta.
            String user = extractString(item, "\"user\"\\s*:\\s*\"([^\"]*)\"");
            String vStr = extractNullable(item, "\"valoracio\"\\s*:\\s*(null|\\d+)");
            Integer valoracio = (vStr==null || vStr.equals("null")) ? null : Integer.parseInt(vStr);
            String answersRaw = extractArrayRaw(item, "\"answers\"\\s*:\\s*\\[(.*)\\]");

            // Parse answers (array on pot haver strings, enters o arrays de strings)
            List<Object> answers = parseRespostesArray(answersRaw);

            // Reconstruïm el CjtResposta amb la mateixa enquesta i el username trobat.
            CjtResposta c = new CjtRespostaImpl(e, user, e.getTitol());

            for (int j=0;j<answers.size();j++){
                Object val = answers.get(j);
                if (e.preguntaEsNumerica(j)){
                    // Pregunta numèrica: convertim a enter (null és 0).
                    int num = (val==null) ? -1 : ((Number) val).intValue();
                    c.afegirResposta(new RespostaNumericValue(num));
                } else if (e.preguntaTeOpcions(j) && e.preguntaEsMultiple(j)){
                    // Pregunta múltiple: la resposta és una llista de cadenes.
                    @SuppressWarnings("unchecked")
                    List<String> lst = (List<String>) val;
                    c.afegirResposta(new RespostaMultiple(new java.util.Vector<>(lst)));
                } else {
                    // Cas general: text lliure o opció única com a cadena.
                    String s = (val==null)? "" : String.valueOf(val);
                    c.afegirResposta(new RespostaTextValue(s));
                }
            }

            // Si hi havia valoració global, la restablim.
            if (valoracio != null) c.setValoracioEnquesta(valoracio);
            e.afegirResposta(c);
        }
    }







    // ========= Helpers de ruta =========
    /**
     * Retorna el directori base d’un propietari dins l’arbre {@code ENQUESTES}.
     * No crea cap carpeta; només construeix la ruta.
     *
     * @param owner identificador de l’enquestador (username).
     * @return ruta a {@code ENQUESTES/<owner>}.
     */
    private static Path ownerDir(String owner){ return ENQUESTES.resolve(owner); }

    /**
     * Calcula el directori de la enquesta {@code <owner>/<slug>} sota {@code ENQUESTES}.
     * No crea carpetes.
     *
     * @param owner username del creador.
     * @param titol títol de l’enquesta (per fer-ne el {@code slug}).
     * @return ruta del directori de la enquesta.
     */
    private static Path surveyDir(String owner, String titol){
        return ownerDir(owner).resolve(slug(titol));
    }

    /**
     * Sobrecàrrega que calcula el directori de la enquesta a partir de l’objecte.
     * No crea carpetes.
     *
     * @param e enquesta.
     * @return ruta del directori de la enquesta.
     */
    private static Path surveyDir(Enquesta e){
        return surveyDir(e.getCreador().getUsername(), e.getTitol());
    }







    // ========= Esborrats =========
    /**
     * Esborra completament una enquesta eliminant tota la carpeta {@code <owner>/<slug>}.
     * Idempotent si la carpeta no existeix.
     *
     * @param e enquesta a eliminar del sistema de fitxers.
     * @throws IOException si falla el recorregut del directori.
     * @throws RuntimeException si algun fitxer concret no es pot eliminar.
     */
    public static void esborrarEnquesta(Enquesta e) throws IOException {
        Path dir = surveyDir(e);
        if (!Files.exists(dir)) return;

        try (var walk = Files.walk(dir)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ex) {
                    throw new RuntimeException("No s'ha pogut esborrar: " + p + " · " + ex.getMessage(), ex);
                }
            });
        }
    }

    /**
     * Esborra totes les enquestes d’un enquestador eliminant la carpeta {@code <owner>/}.
     * Idempotent si no existeix.
     *
     * @param owner username del propietari de les enquestes.
     * @throws IOException si falla el recorregut del directori.
     * @throws RuntimeException si algun fitxer concret no es pot eliminar.
     */
    public static void esborrarTotesEnquestesOwner(String owner) throws IOException {
        Path dir = ownerDir(owner);
        if (!Files.exists(dir)) return;
        try (var walk = Files.walk(dir)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ex) {
                    throw new RuntimeException("No s'ha pogut esborrar: " + p + " · " + ex.getMessage(), ex);
                }
            });
        }
    }

    // ===================== ÍNDEX GLOBAL =====================

    /**
     * Construeix un petit índex global de totes les enquestes existents sota {@code ENQUESTES}.
     *
     * <p>Escaneja cada {@code <owner>/} i indexa:
     * <ul>
     *   <li>{@code survey.json} (font preferent)</li>
     *   <li>{@code state.json}/{@code state.ser} (només si no hi ha {@code survey.json} per a aquell codi)</li>
     * </ul>
     * L’índex permet cerques per codi i per títol.
     *
     * @return un {@code Index} amb els mapes per codi i per títol.
     * @throws IOException si es produeixen errors d’E/S en l’escaneig.
     */
    public static Index indexGlobal() throws IOException {
        Map<String, Path> byCode = new HashMap<>();
        Map<String, Path> byTitle = new HashMap<>();
        if (!Files.isDirectory(ENQUESTES)) Files.createDirectories(ENQUESTES);

        try (var owners = Files.list(ENQUESTES)) {
            for (Path od : owners.toList()) {
                if (!Files.isDirectory(od)) continue;

                // 1) survey.json en subcarpetas
                var surveys = Files.walk(od, 2)
                        .filter(p -> p.getFileName().toString().equals("survey.json"))
                        .toList();
                for (Path s : surveys) {
                    String json = Files.readString(s, StandardCharsets.UTF_8);
                    Map<String,Object> m = parseSimpleJson(json);
                    String owner = (String) m.get("owner");
                    String titol = (String) m.get("titol");
                    if (owner == null || titol == null) continue;
                    String code  = owner + "_" + slug(titol);
                    byCode.put(code, s);
                    byTitle.put(titol, s);
                }

                // 2) Esborranys state.json / state.ser
                var drafts = Files.walk(od, 2)
                        .filter(Files::isRegularFile)
                        .filter(p -> {
                            String name = p.getFileName().toString();
                            return name.equals("state.json") || name.equals("state.ser");
                        })
                        .toList();

                for (Path draf : drafts) {
                    String json = Files.readString(draf, StandardCharsets.UTF_8);
                    Map<String,Object> m = parseSimpleJson(json);
                    String owner = (String) m.get("owner");
                    String titol = (String) m.get("titol");
                    if (owner == null || titol == null) continue;
                    String code  = owner + "_" + slug(titol);
                    byCode.putIfAbsent(code, draf);
                    byTitle.putIfAbsent(titol, draf);
                }
            }
        }
        return new Index(byCode, byTitle);
    }

    /**
     * Índex en memòria per fer cerques per codi o per títol d’enquesta.
     *
     * <p>Els mapes apunten al fitxer canònic disponible ({@code survey.json} o, en el seu defecte,
     * al borrador compatible).</p>
     *
     * @param byCode   mapa de {@code codi -> path}
     * @param byTitle  mapa de {@code titol -> path}
     */

    public record Index(Map<String, java.nio.file.Path> byCode, Map<String, java.nio.file.Path> byTitle) {

        public java.util.Optional<Enquesta> buscarPerCodiOTitol(String key)
                throws java.io.IOException {
            if (key == null) return java.util.Optional.empty();
            String k = key.trim();

            // 1) match exacte per codi
            java.nio.file.Path p = byCode.get(k);
            if (p != null) return java.util.Optional.of(Persistencia.importarEnquestaCompleta(p));

            // 2) match per codi case-insensitive
            String klc = k.toLowerCase(java.util.Locale.ROOT);
            for (var e : byCode.entrySet()) {
                if (e.getKey().toLowerCase(java.util.Locale.ROOT).equals(klc)) {
                    return java.util.Optional.of(Persistencia.importarEnquestaCompleta(e.getValue()));
                }
            }

            // 3) match exacte por títul
            p = byTitle.get(k);
            if (p != null) return java.util.Optional.of(Persistencia.importarEnquestaCompleta(p));

            // 4) match por título case-insensitive
            for (var e : byTitle.entrySet()) {
                if (e.getKey().toLowerCase(java.util.Locale.ROOT).equals(klc)) {
                    return java.util.Optional.of(Persistencia.importarEnquestaCompleta(e.getValue()));
                }
            }

            return java.util.Optional.empty();
        }
    }










    // ========= CODI D'ENQUESTA =========

    /**
     * Construeix el codi públic d’una enquesta amb el format {@code owner + "_" + slug(títol)}.
     *
     * @param e enquesta.
     * @return codi públic de l’enquesta.
     */
    public static String codiDe(Enquesta e){
        return e.getCreador().getUsername() + "_" + slug(e.getTitol());
    }

    /**
     * Calcula el codi públic d’enquesta a partir de propietari i títol.
     * @param owner propietari.
     * @param titol títol de l’enquesta.
     * @return codi {@code owner_slug}.
     */
    public static String codiFrom(String owner, String titol){
        return owner + "_" + slug(titol);
    }

    // ===================== JSON/CSV helpers =====================

    private static String jsonEnquesta(Enquesta e){
        // Construïm a mà l'objecte JSON amb camp de metadades i preguntes.
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        // Camps bàsics: títol, descripció, propietari i data de creació.
        kv(sb, "titol", e.getTitol(), true);
        kv(sb, "descripcio", e.getDescripcio(), true);
        kv(sb, "owner", e.getCreador().getUsername(), true);
        kv(sb, "data", DF.format(e.getDataCreacio()), true);

        // Llista de preguntes
        sb.append("  \"preguntes\": [\n");
        int n = numPreguntes(e);
        for (int i=0;i<n;i++){
            sb.append("    {");
            // Camps comuns de cada pregunta.
            kvInline(sb, "enunciat", e.getEnunciatPregunta(i), true);
            kvInline(sb, "descripcio", e.getDescripcioPregunta(i), true);
            kvInline(sb, "obligatoria", e.esPreguntaObligatoria(i), true);
            String tipus = e.preguntaTipusNom(i);
            // "tipus" identifica el tipus lògic
            kvInline(sb, "tipus", tipus, e.preguntaTeOpcions(i));
            if (e.preguntaTeOpcions(i)){
                // Per preguntes tancades afegim l'array d'opcions.
                String[] ops = e.getOpcionsPregunta(i);
                sb.append("\"opcions\": [");
                for (int k=0;k<ops.length;k++){
                    if (k>0) sb.append(", ");
                    sb.append(quote(ops[k]));
                }
                sb.append("]");
            }
            sb.append("}");
            if (i<n-1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    /**
     *
     * Afegeix una parella clau-valor (amb salt de línia) al {@link StringBuilder} en format JSON.
     *
     * @param sb acumulador.
     * @param k clau.
     * @param v valor (es passa per {@link #value(Object)}).
     * @param comma si s’ha d’afegir coma al final.
     */
    private static void kv(StringBuilder sb, String k, Object v, boolean comma){
        sb.append("  ").append(quote(k)).append(": ").append(value(v));
        if (comma) sb.append(",");
        sb.append("\n");
    }

    /**
     * Variant inline de {@link #kv(StringBuilder, String, Object, boolean)} per a objectes embeguts.
     */
    private static void kvInline(StringBuilder sb, String k, Object v, boolean comma){
        sb.append(quote(k)).append(": ").append(value(v));
        if (comma) sb.append(", ");
    }

    /**
     * Converteix un valor a la seva representació JSON: cita cadenes, serialitza arrays/llistes i
     * tracta {@code null} adequadament.
     * @param v valor d’entrada.
     * @return representació JSON sense clau.
     */
    private static String value(Object v){
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
        if (v instanceof java.util.Collection<?> col) {
            return "[" + col.stream()
                    .map(Persistencia::value)
                    .collect(java.util.stream.Collectors.joining(",")) + "]";
        }
        return quote(String.valueOf(v));
    }

    /**
     * Escapa i envolta una cadena entre cometes dobles per JSON.
     * @param s text d’entrada (pot ser {@code null}).
     * @return cadena citada o {@code "null"} si l’entrada és {@code null}.
     */
    private static String quote(String s){
        return "\"" + s.replace("\\","\\\\").replace("\"","\\\"") + "\"";
    }

    /**
     * Serialitza una matriu d’objectes a un array JSON.
     *
     * @param row valors a serialitzar.
     * @return cadena JSON amb el literal d’array.
     */
    private static String arrayJson(Object[] row){
        return "[" + Arrays.stream(row).map(Persistencia::value).collect(Collectors.joining(",")) + "]";
    }

    /**
     * Converteix un valor a una cel·la CSV, aplicant cometes i escapant quan cal.
     * @param v valor (pot ser llista per a múltiples respostes).
     * @return text preparat per escriure en CSV.
     */
    private static String csvCell(Object v){
        if (v == null) return "";
        String s = String.valueOf(v);
        // Si la cel·la conté caràcters problemàtics per CSV, l’encerquem amb cometes
        // i escapem cometes internes duplicant-les (" -> "").
        if (s.contains(",") || s.contains("\"") || s.contains("\n")){
            s = s.replace("\"","\"\"");
            return "\"" + s + "\"";
        }
        // Cas simple: es pot escriure sense cometes.
        return s;
    }

    /**
     * Genera un <em>slug</em> segur a partir d’un títol: minúscules i substitució de patrons no alfanumèrics per {@code -}.
     * @param s títol original.
     * @return slug normalitzat sense guions inicials/finals.
     */
    private static String slug(String s){
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","");
    }

    /**
     * Retorna el nombre de preguntes de l’enquesta. Ús intern.
     */
    private static int numPreguntes(Enquesta e){
        return e.getNumPreguntes();
    }


    /**
     * Importa una enquesta a partir d’un fitxer i, si existeixen, carrega també les respostes
     * del directori de l’enquesta ({@code responses.json}).
     * @param file ruta a {@code survey.json} o a un esborrany compatible.
     * @return instància d’enquesta amb respostes (si n’hi ha).
     * @throws IOException si falla la lectura.
     */
    public static Enquesta importarEnquestaCompleta(Path file) throws IOException {
        Enquesta e = importarEnquestaJSON(file);
        Path dir = file.getFileName().toString().equals("survey.json")
                ? file.getParent()
                : ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
        try { importarRespostesJSON(e, dir); } catch (Exception ignore) {}
        return e;
    }

    /**
     * Retorna el directori on s’emmagatzema l’enquesta en disc.
     * @param e enquesta.
     * @return camí {@code data/enquestes/&lt;owner&gt;/&lt;slug&gt;}.
     */
    public static java.nio.file.Path dirEnquesta(Enquesta e) {
        return ownerDir(e.getCreador().getUsername()).resolve(slug(e.getTitol()));
    }

    /**
     * Ruta del fitxer {@code responses.csv} d’una enquesta.
     * @param e enquesta.
     * @return camí al CSV.
     */
    public static java.nio.file.Path fitxerRespostesCSV(Enquesta e) {
        return dirEnquesta(e).resolve("responses.csv");
    }

    /**
     * Ruta del fitxer {@code responses.json} d’una enquesta.
     * @param e enquesta.
     * @return camí al JSON.
     */
    public static java.nio.file.Path fitxerRespostesJSON(Enquesta e) {
        return dirEnquesta(e).resolve("responses.json");
    }

    // ============== JSON parser molt simple (survey.json) ==============

    /**
     * Parser lleuger per al format JSON generat per aquesta classe (no és un parser general).
     * <p>Extreu camps bàsics i la col·lecció de preguntes amb els seus atributs.</p>
     * @param json text JSON d’entrada.
     * @return mapa amb claus esperades ({@code titol}, {@code descripcio}, {@code owner}, {@code data}, {@code preguntes}).
     */
    private static Map<String,Object> parseSimpleJson(String json){
        Map<String,Object> out = new LinkedHashMap<>();
        // Camps de nivell superior de l’enquesta.
        out.put("titol", extractString(json, "\"titol\"\\s*:\\s*\"([^\"]*)\""));
        out.put("descripcio", extractString(json, "\"descripcio\"\\s*:\\s*\"([^\"]*)\""));
        out.put("owner", extractString(json, "\"owner\"\\s*:\\s*\"([^\"]*)\""));
        out.put("data", extractString(json, "\"data\"\\s*:\\s*\"([^\"]*)\""));

        List<Map<String,Object>> ps = new ArrayList<>();

        // Patró gros que captura cada objecte de pregunta dins de "preguntes".
        // S’aprofita que el nostre JSON és força controlat (no és un parser general).
        Pattern qp = Pattern.compile("\\{\\s*\"enunciat\"\\s*:\\s*\"([^\"]*)\".*?\"descripcio\"\\s*:\\s*\"([^\"]*)\".*?\"obligatoria\"\\s*:\\s*(true|false)(.*?)\\}", Pattern.DOTALL);
        Matcher m = qp.matcher(json);
        while(m.find()){
            Map<String,Object> q = new LinkedHashMap<>();
            // Els grups del regex corresponen a enunciat, descripció, obligatorietat i "resta".
            q.put("enunciat", unescape(m.group(1)));
            q.put("descripcio", unescape(m.group(2)));
            q.put("obligatoria", Boolean.parseBoolean(m.group(3)));
            String tail = m.group(4);

            // Dins de "tail" busquem el tipus i, si cal, l’array d’opcions.
            String tipus = extractString(tail, "\"tipus\"\\s*:\\s*\"([^\"]*)\"");
            q.put("tipus", tipus==null? "Lliure" : tipus);

            List<String> ops = new ArrayList<>();
            // Regex separat per a "opcions": extraiem totes les cadenes entre cometes.
            Pattern op = Pattern.compile("\"opcions\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
            Matcher mo = op.matcher(tail);
            if (mo.find()){
                String inner = mo.group(1);
                Matcher item = Pattern.compile("\"([^\"]*)\"").matcher(inner);
                while(item.find()) ops.add(unescape(item.group(1)));
            }
            q.put("opcions", ops);
            ps.add(q);
        }
        out.put("preguntes", ps);
        return out;
    }

    /**
     * Extreu una cadena (grupo 1) aplicant una expressió regular sobre el text.
     * @param text entrada.
     * @param regex patró amb un únic grup capturador.
     * @return valor desescapat o {@code null} si no hi ha coincidència.
     */
    private static String extractString(String text, String regex){
        Matcher m = Pattern.compile(regex).matcher(text);
        if (m.find()) return unescape(m.group(1));
        return null;
    }

    /**
     * Igual que {@link #extractString(String, String)}, però retorna literal {@code null} si s’indica al JSON.
     * @param text entrada.
     * @param regex patró.
     * @return cadena o {@code null}.
     */
    private static String extractNullable(String text, String regex){
        Matcher m = Pattern.compile(regex).matcher(text);
        if (m.find()) return m.group(1);
        return null;
    }

    /**
     * Extreu el contingut cru d’un array JSON (sense els claudàtors) aplicant una expressió regular.
     * @param text entrada.
     * @param regex patró amb un grup per al cos de l’array.
     * @return subcadena amb el cos de l’array, o {@code ""} si no es troba.
     */
    private static String extractArrayRaw(String text, String regex){
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(text);
        if (m.find()) return m.group(1);
        return "";
    }

    /**
     * "Desescapa" seqüències JSON bàsiques dins d’una cadena (p. ex. {@code \n}, {@code \"}).
     * @param s text escapat.
     * @return cadena desescapada.
     */
    private static String unescape(String s){
        return s.replace("\\\"", "\"").replace("\\\\","\\");
    }









    // ============== Parser minimal de responses.json ==============
    /**
     * Divideix una llista d’objectes JSON de nivell superior (separats per comes) respectant claus i cometes.
     * @param json seqüència d’objectes sense claudàtors de l’array.
     * @return llista de literals d’objecte.
     */
    private static List<String> splitennivellsObjects(String json){
        // Esperem un array JSON del tipus [ { ... }, { ... }, ... ].
        int a = json.indexOf('[');
        int b = json.lastIndexOf(']');
        if (a<0 || b<0 || b<=a) return List.of();
        String arr = json.substring(a+1, b).trim();
        List<String> out = new ArrayList<>();
        int depth=0, start=-1;
        for (int i=0;i<arr.length();i++){
            char c = arr.charAt(i);
            if (c=='{'){
                // Quan depth passa de 0 a 1 comença un nou objecte de primer nivell.
                if (depth==0) start=i;
                depth++;
            } else if (c=='}'){
                depth--;
                // Quan tornem a depth 0, hem tancat un objecte complet.
                if (depth==0 && start!=-1){
                    out.add(arr.substring(start, i+1));
                    start=-1;
                }
            }
        }
        return out;
    }

    /**
     * Converteix el literal d’array d’answers en una llista de valors Java (enter, cadena, llista o {@code null}).
     * @param raw cos de l’array d’answers sense claudàtors.
     * @return llista de valors en l’ordre de les preguntes.
     */
    private static List<Object> parseRespostesArray(String raw){
        List<Object> out = new ArrayList<>();
        if (raw == null) return out;
        // Parseem simple: elements separats per coma que poden ser:
        // - "text amb cometes"
        // - nombre
        // - [ "a", "b" ]
        int i=0; int n=raw.length();
        while(i<n){
            // Saltem espais en blanc.
            while(i<n && Character.isWhitespace(raw.charAt(i))) i++;
            if (i>=n) break;
            char c = raw.charAt(i);
            if (c=='"'){
                // string
                int j = i+1;
                StringBuilder sb = new StringBuilder();
                while(j<n){
                    char ch = raw.charAt(j);
                    if (ch=='\\'){
                        if (j+1<n){ sb.append(raw.charAt(j+1)); j+=2; continue; }
                    }
                    if (ch=='"'){ break; }
                    sb.append(ch); j++;
                }
                out.add(sb.toString());
                i = raw.indexOf(',', j);
                if (i==-1) break;
                i++;
            } else if (c=='['){
                // array de strings
                int depth=1; int j=i+1;
                while(j<n && depth>0){
                    char ch = raw.charAt(j);
                    if (ch=='[') depth++;
                    else if (ch==']') depth--;
                    j++;
                }
                String inner = raw.substring(i+1, j-1);
                // split de strings "..." dins
                List<String> lst = new ArrayList<>();
                Matcher m = Pattern.compile("\"([^\"]*)\"").matcher(inner);
                while(m.find()) lst.add(m.group(1));
                out.add(lst);
                i = raw.indexOf(',', j-1);
                if (i==-1) break;
                i++;
            } else {
                // nombre o null
                int j = i;
                while(j<n && raw.charAt(j)!=',') j++;
                String tok = raw.substring(i, j).trim();
                if (tok.equals("null")) out.add(null);
                else {
                    try { out.add(Integer.parseInt(tok)); }
                    catch (Exception ex) { out.add(tok); } // fallback a text si no és enter.
                }
                i = (j<n)? j+1 : j;
            }
        }
        return out;
    }

    /**
     * Cuenta el número de respuestas directamente desde el fichero JSON sin cargar
     * todos los objetos en memoria. Útil para listados rápidos.
     *
     * @param e Enquesta de la que queremos saber el número de respuestas.
     * @return int Número de respuestas en el JSON (0 si no existe o error).
     */
    public static int getNumRespostesDesDeFitxer(Enquesta e) {
        try {
            Path p = fitxerRespostesJSON(e); // Usa tu helper existente para obtener la ruta
            if (!Files.exists(p)) return 0;

            String json = Files.readString(p, StandardCharsets.UTF_8).trim();
            if (json.isEmpty() || json.equals("[]")) return 0;

            List<String> items = splitennivellsObjects(json);
            return items.size();

        } catch (IOException ex) {
            System.err.println("Error contando respuestas: " + ex.getMessage());
            return 0;
        }
    }

    public static List<Integer> getValoracionsDesDeFitxer(Enquesta e) {
        List<Integer> valoracions = new ArrayList<>();
        try {
            Path p = fitxerRespostesJSON(e);
            if (!Files.exists(p)) return valoracions;

            String json = Files.readString(p, StandardCharsets.UTF_8).trim();
            if (json.isEmpty() || json.equals("[]")) return valoracions;

            // 1. Separamos por objetos {}
            List<String> items = splitennivellsObjects(json);

            // 2. Buscamos el patrón "valoracio": <numero>
            Pattern pattern = Pattern.compile("\"valoracio\"\\s*:\\s*(\\d+)");

            for (String item : items) {
                Matcher m = pattern.matcher(item);
                if (m.find()) {
                    try {
                        int v = Integer.parseInt(m.group(1));
                        valoracions.add(v);
                    } catch (NumberFormatException ex) {
                        // Si no es un número válido, lo ignoramos
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Error llegint valoracions: " + ex.getMessage());
        }
        return valoracions;
    }
}
