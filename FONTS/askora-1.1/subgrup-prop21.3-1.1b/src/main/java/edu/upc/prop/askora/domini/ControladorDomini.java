package edu.upc.prop.askora.domini;

import edu.upc.prop.askora.domini.enquesta.Enquesta;
import edu.upc.prop.askora.domini.enquesta.PlantillaEnquesta;
import edu.upc.prop.askora.domini.respostes.CjtResposta;
import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.domini.usuari.Usuari;

import java.io.IOException;
import java.util.*;

/**
 * Controlador general de la capa de domini. Gestiona les comunicacions entre la capa de presentació i els diversos controladors de la capa de domini.
 *
 * <p>Delega les responsabilitats corresponents a {@link ControladorEnquesta}, i {@link ControladorUsuari}</p>
 *
 * <p>També guarda l'usuari amb sessió iniciada actualment mitjançant {@code current}</p>
 *
 * @see ControladorEnquesta
 * @see ControladorUsuari
 *
 * @author Martí Piris Grau
 * @author Izan Guerrero Sevilla
 */
public class ControladorDomini {
    private final ControladorUsuari CU;
    private final ControladorEnquesta CE;
    private Usuari current;

    // ============================
    //         CONSTRUCTORA
    // ============================
    /**
     * Instancia el controlador i inicialitza els controladors amb els quals es comunica
     */
    public ControladorDomini() {
        this.CU = new ControladorUsuari();
        this.CE = new ControladorEnquesta();
    }

    // ========================
    //         GETTERS
    // ========================

    /**
     * Getter del nom d'usuari amb la sessió iniciada actualment.
     * @return Nom d'usuari de l'usuari amb la sessió iniciada actualment
     */
    public String getUsernameUsuariActual() {
        return (current != null) ? current.getUsername() : "N/A";
    }

    /**
     * Getter de l'enquesta activa actualment. S'ha d'haver escollit una enquesta prèviament
     * @return Enquesta activa actualment
     */
    public Enquesta getCurrentEnquesta() {
        return CE.getCurrentEnquesta();
    }

    /**
     * Getter de les plantilles d'enquesta disponibles
     * @return Llista de diverses plantilles a partir de les quals fer-ne enquestes
     */
    public List<PlantillaEnquesta> getPlantilles() { return CE.getPlantilles(); }

    /**
     * Getter de la valoració mitjana d'una enquesta
     * @param e Enquesta de la qual retornar-ne la valoració mitjana
     * @return Mitjana de les valoracions rebudes de l'enquesta {@code e} en un número entre 0 i 5
     */
    public double getValoracioMitjana(Enquesta e) {
        return CE.getValoracioMitjana(e);
    }

    /**
     * Getter del número de respostes d'una enquesta
     * @param e Enquesta de la qual retornar-ne el número de respostes
     * @return Número de respostes registrades per a l'enquesta {@code e}
     */
    public int getNumRespostes(Enquesta e) {
        return CE.getNumRespostes(e);
    }

    /**
     * Getter d'una enquesta a partir del seu codi
     * @param query Codi de l'enquesta a obtenir
     * @return L'enquesta amb codi {@code query}
     * @throws IOException Si no es pot llegir l'enquesta del disc
     */
    public Enquesta obtenirEnquesta(String query) throws IOException {
        return CE.getEnquestaPerCodiOTitol(query);
    }

    /**
     * Getter de les enquestes que ha creat l'usuari {@code current}
     * @return Llista de totes les enquestes creades per l'usuari amb l'usuari {@code current}. Si l'usuari és un enquestat, retorna una llista buida
     */
    public java.util.List<Enquesta> getEnquestesUsuariActual() {
        if (current instanceof Enquestador) {
            return CE.getEnquestesDe(current.getUsername());
        }
        return new java.util.ArrayList<>();
    }

    /**
     * Getter del codi d'una enquesta
     * @param e Enquesta de la qual trobar-ne el codi
     * @return Codi identificador de l'enquesta
     */
    public String getCodiEnquesta(Enquesta e) {
        return CE.getCodiEnquesta(e);
    }

    /**
     * Getter de les respostes d'una enquesta en format JSON
     * @param e Enquesta les respostes de la qual es retornaran en format JSON o CSV
     * @param format Indica el format en què es retornaran les respostes
     * @return Cadena de caràcters corresponent al conjunt de respostes de l'enquesta {@code e} en format JSON o CSV segons {@code tipus}
     */
    public String getContingutRespostes(Enquesta e, String format) {
        return CE.llegirTextRespostes(e, format);
    }

    /**
     * Getter d'una enquesta en format JSON
     * @param e Enquesta que es retornarà en format JSON
     * @return Cadena de caràcters corresponent a l'enquesta e en format JSON
     * @throws IOException Error d'entrada/sortida en llegir l'arxiu que guarda l'enquesta
     */
    public String getContingutEnquesta(Enquesta e) throws IOException { return CE.llegirTextEnquesta(e); }

    /**
     * Operació que executa un algorisme de clustering sobre les respostes de l'enquesta indicada i retorna diversos resultats per ser mostrats
     * @param e Enquesta sobre la qual fer-ne el clustering
     * @param k Número de clusters a formar. Null indica trobar la k òptima mitjançant Elbow method
     * @param a Algorisme de clustering a executar. Pot ser K-Means o K-Medoids
     * @param d Funció de distància global utilitzada en l'algorisme. Pot ser L1 (Manhattan) o L2 (Euclidiana)
     * @param i Algorisme d'inicialització de les distàncies entre respostes. Pot ser aleatori o K-Means++
     * @param t Mode de tractament de respostes nules. Pot ser distància màxima o imputació per mitjana
     * @return Diversos resultats de l'algorisme de clustering per ser interpretats i mostrats per pantalla
     */
    public ResultatFinal executarClustering(Enquesta e, Integer k, EnumAlgorisme a, EnumDistancia d, EnumInicialitzacio i, EnumTractNulls t) {
        return CE.executarClustering(e, k, a, d, i, t);
    }

    // ========================
    //         SETTERS
    // ========================
    /**
     * Operació per registrar un nou usuari enquestat. Si es registra correctament, es fa login automàticament.
     * @param username Nom d'usuari que es vol registrar. Ha de ser únic en el sistema
     * @param password Contrasenya de l'usuari
     * @param email Correu electrònic del nou enquestat, opcional. Si s'introdueix, ha de seguir un format propi d'una adreça de correu electrònic
     * @param genere Gènere de l'enquestat. Només pot ser "Home" o "Dona"
     * @param dataNaix Data de naixement de l'usuari enquestat. Ha de ser una data en el passat i seguir el format AAAA-MM-DD
     * @param ciutat Ciutat de l'usuari enquestador
     */
    public void registrarEnquestat(String username, String password, String email, String genere, String dataNaix, String ciutat) throws IOException {
        current = CU.registraEnquestat(username, password, email, genere, dataNaix, ciutat);
    }

    /**
     * Operació per registrar un nou usuari enquestador. Si es registra correctament, es fa login automàticament.
     * @param username Nom d'usuari que es vol enregistrar. Ha de ser únic en el sistema
     * @param password Contrasenya de l'usuari
     * @param email Correu electrònic del nou enquestat, opcional. Si s'introdueix, ha de seguir un format propi d'una adreça de correu electrònic
     */
    public void registrarEnquestador(String username, String password, String email) throws IOException {
        current = CU.registrarEnquestador(username, password, email);
    }

    /**
     * Operació per iniciar la sessió d'un usuari. Si s'inicia correctament, s'assigna a {@code current} i es carreguen les seves enquestes des de disc, si és un usuari enquestador
     * @param username Nom de l'usuari que vol iniciar sessió
     * @param contrasenya Contrasenya de l'usuari que vol iniciar sessió
     */
    public String iniciarSessio(String username, String contrasenya){
        current = CU.login(username, contrasenya);
        if (current instanceof Enquestador) CE.carregarEnquestes(username);
        return (current instanceof Enquestador) ? "Enquestador" : "Enquestat";
    }

    /**
     * Operació per tancar la sessió de l'usuari actiu. S'assigna {@code current} a {@code null}
     */
    public void logout() {
        current = null;
    }

    /**
     * Operació que esborra el perfil amb la sessió iniciada actualment. Si es confirma, s'esborra l'usuari i les enquestes que ha creat, si és un usuari enquestador
     */
    public void esborrarPerfil() throws IOException {
        CU.eliminarUsuari(current.getUsername());
        if (current instanceof Enquestador) CE.eliminarPerfil(current.getUsername());
        current = null;
    }

    /**
     * Operació que crea una nova enquesta a partir d'un títol i una descripció.
     * @param titol Títiol de la nova enquesta. Ha de ser únic entre les enquestes creades per l'usuari creador
     * @param descripcio Descripció de la nova enquesta
     */
    public void crearEnquesta(String titol, String descripcio) {
        CE.crearEnquesta(titol, (Enquestador) current, descripcio);
    }

    /**
     * Operació que crea una nova enquesta a partir d'una plantilla d'enquesta. Mostra un missatge d'error si no es pot crear
     * @param plantilla Plantilla d'enquesta seleccionada a partir de la qual fer una nova enquesta
     * @param titol Títol de la nova enquesta. Ha de ser únic entre les enquestes creades per l'usuari creador
     * @param descripcio Descripció de la nova enquesta
     */
    public void crearEnquesta(PlantillaEnquesta plantilla, String titol, String descripcio) {
        CE.crearEnquesta((Enquestador) current, plantilla, titol, descripcio);
    }

    /**
     * Operació que selecciona una nova enquesta com l'enquesta activa.
     * @param e Enquesta que passa a ser l'activa
     */
    public void seleccionarEnquesta(Enquesta e) {
        CE.seleccionarEnquesta(e);
    }

    /**
     * Operació que guarda els canvis fets a una enquesta en el disc
     * @param e Enquesta els canvis de la qual s'han de guardar en el disc
     * @throws IOException si no s'ha pogut guardar en el disc correctament
     */
    public void guardarEnquesta(Enquesta e) throws IOException {
        CE.guardarEnquesta(e);
    }

    /**
     * Operació que importa una enquesta al sistema des d'un arxiu al disc.
     * @param path Ruta on es guarda l'enquesta que es vol importar en format JSON
     * @throws IOException si no s'ha pogut llegir l'enquesta correctament des del disc
     */
    public void importarEnquesta(String path) throws IOException {
        CE.importarEnquestaFitxer(path);
    }

    /**
     * Operació que esborra una enquesta del sistema.
     * @param e Enquesta la qual s'ha d'esborrar
     * @throws IOException si no s'ha pogut esborrar l'enquesta correcament del disc
     */
    public void esborrarEnquesta(Enquesta e) throws IOException {
        if (current instanceof Enquestador) {
            CE.eliminarEnquesta(e);
        }
    }

    /**
     * Operació que guarda en memòria la resposta a una enquesta.
     * @param e Enquesta a la qual s'estava responent
     * @param r Resposta de l'enquesta que s'ha de guardar
     * @throws IOException si no s'ha pogut escriure correctament en el disc
     */
    public void guardarResposta(Enquesta e, CjtResposta r) throws IOException {
        CE.processarRespostaFinal(e, r);
    }
}


