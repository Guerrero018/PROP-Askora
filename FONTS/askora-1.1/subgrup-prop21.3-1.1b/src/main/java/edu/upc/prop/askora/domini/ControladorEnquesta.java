package edu.upc.prop.askora.domini;

import edu.upc.prop.askora.domini.enquesta.*;
import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.domini.respostes.CjtResposta;
import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.persistencia.Persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Controlador de lògica d'enquestes (creació, consulta, edició, resposta i exportació)
 * integrat amb la capa de persistència.
 *
 * <p>Funcionalitats principals:
 * <ul>
 *   <li>Creació i edició d'enquestes amb detecció del tipus de pregunta
 *       (única/múltiple, numèrica/oberta) i opcions quan pertoqui.</li>
 *   <li>Consulta d'enquestes i exportació d'enquestes/respostes a JSON/CSV.</li>
 *   <li>Operacions d'esborrat d'enquestes i, opcionalment, del perfil d'usuari.</li>
 * </ul>
 *
 * <p><strong>Nota d'ús:</strong> la classe manté una memòria cau per propietari (mapa {@code repo})
 * amb les enquestes carregades des del disc; cada operació invoca {@code refrescarRepo(...)} per
 * assegurar que l'estat reflecteix el contingut persistent actual.
 *
 * @author Martí Piris Grau
 * @author Izan Guerrero Sevilla
 */
public class ControladorEnquesta {
    private Enquesta current;
    private final Map<String, List<Enquesta>> repo = new HashMap<>();
    private final ControladorClustering CC;
    private final PlantillaEnquesta[] plantilles;

    // ============================
    //         CONSTRUCTORA
    // ============================
    /**
     * Crea un controlador d'enquestes amb les seves dependències.
     * <p>Inicialitza el controlador de clustering i carrega les plantilles
     * predefinides disponibles al sistema.</p>
     */
    public ControladorEnquesta(){
        this.CC = new ControladorClustering();

        PlantillaEnquesta[] tmp = new PlantillaEnquesta[PlantillaEnquesta.size()];

        for (int i=0; i<tmp.length; ++i) {
            tmp[i] = new PlantillaEnquesta(i);
        }

        plantilles = tmp;
    }

    // =======================
    //         GETTERS
    // =======================
    /**
     * Retorna l'enquesta actualment seleccionada o en curs d'edició.
     * @return Instància de {@link Enquesta} o {@code null} si no n'hi ha cap.
     */
    public Enquesta getCurrentEnquesta() {
        return current;
    }

    /**
     * Obté la llista de plantilles predefinides disponibles per a la creació ràpida.
     * @return Llista immutable de plantilles.
     */
    public List<PlantillaEnquesta> getPlantilles() {
        return List.of(plantilles);
    }

    /**
     * Cerca una enquesta al sistema utilitzant l'índex global de persistència.
     * <p>La cerca es realitza tant per Codi únic com per Títol exacte.</p>
     *
     * @param query Cadena de text amb el codi o el títol a cercar.
     * @return L'enquesta trobada o {@code null} si no existeix.
     * @throws IOException Si hi ha un error d'accés a l'índex de disc.
     */
    public Enquesta getEnquestaPerCodiOTitol(String query) throws IOException {
        Persistencia.Index index = Persistencia.indexGlobal();
        java.util.Optional<Enquesta> opt = index.buscarPerCodiOTitol(query);
        return opt.orElse(null);
    }

    /**
     * Recupera totes les enquestes creades per un usuari específic.
     * <p>Aquest mètode força una actualització des del disc ({@code refrescarRepo})
     * per garantir que es mostren les dades més recents.</p>
     *
     * @param username Nom d'usuari de l'enquestador.
     * @return Llista d'enquestes de l'usuari (buida si no en té).
     */
    public List<Enquesta> getEnquestesDe(String username) {
        refrescarRepo(username);
        return repo.getOrDefault(username, new ArrayList<>());
    }

    /**
     * Executa l'algorisme de clustering sobre les respostes de l'enquesta indicada.
     *
     * @param e Enquesta objectiu.
     * @param k Nombre de clústers desitjats (pot ser null si és automàtic).
     * @param a Algorisme a utilitzar (K-Means / K-Medoids).
     * @param d Mètrica de distància (Euclidiana / Manhattan).
     * @param i Mètode d'inicialització.
     * @param t Estratègia de tractament de valors nuls.
     * @return Objecte {@link ResultatFinal} amb l'assignació de clústers i mètriques de qualitat.
     */
    public ResultatFinal executarClustering(Enquesta e, Integer k, EnumAlgorisme a, EnumDistancia d, EnumInicialitzacio i, EnumTractNulls t) {
        return CC.executarClusteringEnquesta(e, k, a, d, i, t);
    }


    // =======================
    //         SETTERS
    // =======================
    /**
     * Estableix l'enquesta actual de treball (context).
     * @param e Enquesta a seleccionar.
     */
    public void seleccionarEnquesta(Enquesta e) {
        current = e;
    }

    /**
     * Força la càrrega de les enquestes d'un usuari des del disc a la memòria cau.
     * @param owner Nom de l'usuari.
     */
    public void carregarEnquestes(String owner) { refrescarRepo(owner); }

    // ===============================
    //          CRUD ENQUESTA
    // ===============================
    /**
     * Crea una nova enquesta buida i l'afegeix al repositori en memòria.
     *
     * @param titol Títol de l'enquesta (ha de ser únic per a l'usuari).
     * @param creador Usuari enquestador que la crea.
     * @param descripcio Descripció breu de l'objectiu de l'enquesta.
     * @throws ExcEnquestaJaExisteix Si l'usuari ja té una enquesta amb aquest títol.
     */
    public void crearEnquesta(String titol, Enquestador creador, String descripcio) {
        if (repo.containsKey(creador.getUsername())) {
            List<Enquesta> enquestes = repo.get(creador.getUsername());
            for (Enquesta e : enquestes) {
                if (e.getTitol().equals(titol)) throw new ExcEnquestaJaExisteix();
            }
        }

        Enquesta e = new EnquestaImpl(titol, creador, descripcio);
        current = e;
        repo.computeIfAbsent(creador.getUsername(), k->new ArrayList<>()).add(e);
    }

    /**
     * Crea una nova enquesta basada en una plantilla predefinida.
     * <p>Copia totes les preguntes de la plantilla a la nova instància.</p>
     *
     * @param creador Usuari enquestador.
     * @param seleccionada Plantilla base.
     * @param titol Títol de la nova enquesta.
     * @param descripcio Descripció de la nova enquesta.
     * @throws ExcEnquestaJaExisteix Si el títol ja està en ús.
     */
    public void crearEnquesta(Enquestador creador, PlantillaEnquesta seleccionada, String titol, String descripcio) {
        if (repo.containsKey(creador.getUsername())) {
            List<Enquesta> enquestes = repo.get(creador.getUsername());
            for (Enquesta e : enquestes) {
                if (e.getTitol().equals(titol)) throw new ExcEnquestaJaExisteix();
            }
        }

        Enquesta e = new EnquestaImpl(titol, creador, descripcio);
        for (Pregunta p : seleccionada.getPreguntes()) {
            e.afegirPregunta(p.getEnunciat(), p.getDescripcio(), p.esObligatoria(), p.getTipusNom(), p.getOpcions());
        }
        current = e;
        repo.computeIfAbsent(creador.getUsername(), k->new ArrayList<>()).add(e);
    }

    /**
     * Guarda l'enquesta actual a disc (format JSON) i al repositori.
     *
     * @param e Enquesta a guardar.
     * @throws IOException Si hi ha error d'escriptura a disc.
     * @throws ExcEnquestaNoTePreguntes Si s'intenta guardar una enquesta buida.
     */
    public void guardarEnquesta(Enquesta e) throws IOException {
        if (e.getNumPreguntes() == 0) throw new ExcEnquestaNoTePreguntes();

        repo.computeIfAbsent(current.getCreador().getUsername(), k->new ArrayList<>()).add(e);
        Persistencia.exportarEnquestaJSON(e);
        current = null;
    }

    /**
     * Calcula la valoració mitjana de l'enquesta llegint directament les dades del fitxer JSON.
     *
     * @param e Enquesta a consultar.
     * @return Valoració mitjana (0.0 a 5.0). Retorna 0.0 si no hi ha respostes.
     */
    public double getValoracioMitjana(Enquesta e) {
        List<Integer> vals = Persistencia.getValoracionsDesDeFitxer(e);

        if (vals.isEmpty()) return 0.0;

        double suma = 0;
        for (int v : vals) {
            suma += v;
        }

        return suma / vals.size();
    }

    /**
     * Obté el nombre total de respostes registrades per a una enquesta des del fitxer.
     *
     * @param e Enquesta a consultar.
     * @return Nombre de respostes.
     */
    public int getNumRespostes(Enquesta e) {
        // Opción A: Leer directamente del fichero JSON (según tu petición)
        return Persistencia.getNumRespostesDesDeFitxer(e);

        // Opción B (Alternativa): Si confías en que la encuesta está actualizada en RAM:
        // return e.getNumRespostes();
    }

    /**
     * Esborra completament el perfil d'un enquestador, incloent totes les seves enquestes
     * i fitxers de respostes associats del sistema de fitxers.
     *
     * @param owner Nom d'usuari de l'enquestador a eliminar.
     * @throws IOException Si hi ha errors durant l'esborrat de fitxers.
     */
    public void eliminarPerfil(String owner) throws IOException {
        Persistencia.esborrarTotesEnquestesOwner(owner);
    }

    /**
     * Llegeix el contingut brut del fitxer de respostes (CSV o JSON) per a la seva visualització.
     *
     * @param e Enquesta de la qual es volen les respostes.
     * @param format Format desitjat ("CSV" o "JSON").
     * @return Contingut del fitxer com a String, o missatge d'error si falla.
     */
    public String llegirTextRespostes(Enquesta e, String format) {
        Path path = format.equalsIgnoreCase("CSV") ? Persistencia.fitxerRespostesCSV(e) : Persistencia.fitxerRespostesJSON(e);
        if (!Files.exists(path)) return null;
        try { return Files.readString(path); } catch (IOException ex) { return "Error: " + ex.getMessage(); }
    }

    /**
     * Llegeix el contingut brut del fitxer de definició de l'enquesta (JSON).
     *
     * @param e Enquesta a llegir.
     * @return Contingut del fitxer JSON com a String.
     * @throws IOException Si hi ha error de lectura.
     */
    public String llegirTextEnquesta(Enquesta e) throws IOException {
        Path path = Persistencia.exportarEnquestaJSON(e);
        if (!Files.exists(path)) return null;
        try { return Files.readString(path); } catch (IOException ex) { return "Error: " + ex.getMessage(); }
    }

    /**
     * Elimina una enquesta específica del sistema de fitxers i de la memòria.
     *
     * @param e Enquesta a eliminar.
     * @throws IOException Si hi ha error en esborrar els fitxers físics.
     */
    public void eliminarEnquesta(Enquesta e) throws IOException {
        Persistencia.esborrarEnquesta(e);
        String owner = e.getCreador().getUsername();
        if (repo.containsKey(owner)) repo.get(owner).remove(e);
    }

    // ===============================
    //          CRUD RESPOSTA
    // ===============================
    /**
     * Processa i persisteix un nou conjunt de respostes per a una enquesta.
     *
     * <p>Aquest mètode realitza una operació crítica de fusió (merge):
     * <ol>
     * <li>Afegeix la resposta a l'objecte en memòria.</li>
     * <li>Llegeix el fitxer CSV existent, genera la línia per a la nova resposta i l'afegeix (append).</li>
     * <li>Llegeix el fitxer JSON existent i fusiona la nova resposta al array JSON existent.</li>
     * </ol>
     * Això garanteix que no es perdin dades històriques durant l'escriptura.
     *
     * @param e Enquesta a la qual pertany la resposta.
     * @param cjt Conjunt de respostes a guardar.
     * @throws IOException Si hi ha errors d'E/S durant la manipulació dels fitxers.
     */
    public void processarRespostaFinal(Enquesta e, CjtResposta cjt) throws IOException {
        // 1. Actualitzem la memòria per a la sessió actual
        e.afegirResposta(cjt);

        // 2. GUARDAR CSV DE FORMA SEGURA (APPEND)
        Path pathCSV = Persistencia.fitxerRespostesCSV(e);
        List<String> liniesExistentsCSV = new ArrayList<>();
        if (Files.exists(pathCSV)) {
            liniesExistentsCSV = Files.readAllLines(pathCSV);
        }

        // Creem una enquesta temporal només amb la NOVA resposta per generar la línia CSV correcta
        Enquesta tempE = clonarEnquestaBasic(e);
        tempE.afegirResposta(cjt);

        // Exportem la temporal (això sobrescriu el fitxer amb només la nova resposta + header)
        Persistencia.exportarRespostesCSV(tempE);

        // Llegim el resultat generat (Header + NovaLínia)
        List<String> novesLinies = Files.readAllLines(pathCSV);

        // Fusionem: Contingut Antic + (NovesLínies sense header)
        if (!liniesExistentsCSV.isEmpty()) {
            List<String> finalCSV = new ArrayList<>(liniesExistentsCSV);
            // Afegim tot el que ha generat l'exportació excepte la primera línia (header)
            for (int i = 1; i < novesLinies.size(); i++) {
                finalCSV.add(novesLinies.get(i));
            }
            Files.write(pathCSV, finalCSV);
        }

        // 3. GUARDAR JSON DE FORMA SEGURA (APPEND/MERGE)
        // La lògica és similar però manipulant Strings de JSON
        Path pathJSON = Persistencia.fitxerRespostesJSON(e);
        String jsonAntic = "";
        if (Files.exists(pathJSON)) {
            jsonAntic = Files.readString(pathJSON).trim();
        }

        // Exportem la temporal (sobrescriu amb [ {nova} ])
        Persistencia.exportarRespostesJSON(tempE);

        if (jsonAntic.endsWith("]")) {
            String jsonNou = Files.readString(pathJSON).trim();
            // Fusionem: Traiem el ']' final de l'antic i el '[' inicial del nou
            if (jsonNou.startsWith("[")) {
                String anticSenseFinal = jsonAntic.substring(0, jsonAntic.lastIndexOf(']'));
                String nouSenseInici = jsonNou.substring(jsonNou.indexOf('[') + 1);

                String jsonFusionat = anticSenseFinal + ", " + nouSenseInici;
                Files.writeString(pathJSON, jsonFusionat);
            }
        }
    }

    // =====================================
    //          HELPERS PERSISTÈNCIA
    // =====================================
    /**
     * Recarrega en memòria (memòria cau) totes les enquestes del propietari des del disc.
     * <p>Substitueix qualsevol llista prèvia en memòria per la versió persistent.</p>
     *
     * @param owner nom d'usuari propietari de les enquestes.
     */
    private void refrescarRepo(String owner){
        repo.put(owner, Persistencia.carregarEnquestesOwner(owner)); // siempre del disco
    }

    /**
     * Importa una enquesta des d'una ubicació externa del sistema de fitxers.
     * <p>Copia l'estructura de l'enquesta, la guarda al sistema propi de l'aplicació
     * i actualitza el repositori en memòria.</p>
     *
     * @param ruta Ruta absoluta o relativa al fitxer JSON a importar.
     * @throws IOException Si el fitxer no existeix o no és vàlid.
     */
    public void importarEnquestaFitxer(String ruta) throws IOException {
        Path file = Path.of(ruta);

        if (!java.nio.file.Files.exists(file)) {
            throw new IOException("El fitxer no existeix: " + ruta);
        }

        Enquesta e = Persistencia.importarEnquestaCompleta(file);

        Persistencia.exportarEnquestaJSON(e);

        Persistencia.guardarBorradorEnquesta(e);

        if (e.getNumRespostes() > 0) {
            Persistencia.exportarRespostesCSV(e);
            Persistencia.exportarRespostesJSON(e);
        }

        String owner = e.getCreador().getUsername();
        if (repo.containsKey(owner)) {
            repo.get(owner).add(e);
        }
    }

    /**
     * Helper intern per crear una còpia superficial de l'enquesta (metadata i preguntes)
     * sense les respostes.
     * <p>Utilitzat per generar fitxers temporals d'exportació sense processar tot l'historial.</p>
     *
     * @param font Enquesta original.
     * @return Nova instància d'Enquesta idèntica però sense respostes.
     */
    private Enquesta clonarEnquestaBasic(Enquesta font) {
        Enquesta copia = new EnquestaImpl(font.getTitol(), font.getCreador(), font.getDescripcio());
        // Copiem preguntes necessàries per a la capçalera del CSV
        for (int i = 0; i < font.getNumPreguntes(); i++) {
            copia.afegirPregunta(
                    font.getEnunciatPregunta(i),
                    font.getDescripcioPregunta(i),
                    font.esPreguntaObligatoria(i),
                    font.preguntaTipusNom(i), // Assegura't que retorna el String (e.g. "Numerica")
                    font.getOpcionsPregunta(i)
            );
        }
        return copia;
    }

    /**
     * Obté el codi únic d'identificació de l'enquesta generat per la persistència.
     * @param e Enquesta.
     * @return Codi alfanumèric únic.
     */
    public String getCodiEnquesta(Enquesta e) { return Persistencia.codiDe(e); }
}