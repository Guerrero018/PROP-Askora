package edu.upc.prop.askora.presentacio;

import edu.upc.prop.askora.domini.ControladorDomini;
import edu.upc.prop.askora.domini.enquesta.Enquesta;
import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.domini.enquesta.PlantillaEnquesta;
import edu.upc.prop.askora.domini.respostes.CjtResposta;
import edu.upc.prop.askora.presentacio.panels.*;

import javax.swing.*;
import java.io.IOException;

/**
 * Controlador general de la capa de presentació. Gestiona els canvis de pantalla, la comunicació amb la capa de domini, i el tractament d'errors.
 * <br><br>
 * La classe es divideix en diferents seccions:
 * <ol>
 *     <li>
 *         <strong>Getters:</strong> Retornen informació de la capa de domini segons es necessiti per a les pantalles.
 *     </li>
 *     <li>
 *         <strong>Setters:</strong> Provoquen canvis en la capa de domini segons les accions que faci l'usuari.
 *     </li>
 *     <li>
 *         <strong>Popups:</strong> Obren una finestra auxiliar per introduir dades necessàries, confirmar que s'ha executat una acció, o mostrar missatges d'error.
 *     </li>
 *     <li>
 *         <strong>Canvis de pantalla:</strong> Canvien el contingut de la {@link VistaPrincipal} al panell que es necesiti. També passa les dades necessàries, si ho requereix la nova pantalla.
 *     </li>
 * </ol>
 *
 * @author Martí Piris Grau
 * @author Izan Guerrero Sevilla
 */
public class ControladorPresentacio {
    private final ControladorDomini CD;
    private final VistaPrincipal v;

    // ============================
    //         CONSTRUCTORA
    // ============================

    /**
     * Constructora de la classe.
     * Inicialitza la finestra principal del programa mitjançant {@link VistaPrincipal} posant-la en la pantalla de benvinguda i instancia el {@link ControladorDomini} per establir comunicació amb la capa de domini.
     * @see ControladorDomini
     * @see VistaPrincipal
     */
    public ControladorPresentacio() {
        CD = new ControladorDomini();
        this.v = new VistaPrincipal();
        pantallaWelcome();
    }

    //================================
    //            GETTERS
    //================================

    /**
     * Getter del nom d'usuari amb la sessió iniciada actualment.
     * @return Nom d'usuari de l'usuari amb la sessió iniciada actualment
     */
    public String getCurrentUsername() { return CD.getUsernameUsuariActual(); }

    /**
     * Getter de l'enquesta activa actualment. S'ha d'haver escollit una enquesta prèviament
     * @return Enquesta activa actualment
     */
    public Enquesta getCurrentEnquesta() { return CD.getCurrentEnquesta(); }

    /**
     * Getter de les plantilles d'enquesta disponibles
     * @return Llista de diverses plantilles a partir de les quals fer-ne enquestes
     */
    public java.util.List<PlantillaEnquesta> getPlantilles() { return CD.getPlantilles(); }

    /**
     * Getter de les enquestes que ha creat l'usuari actual
     * @return Llista de totes les enquestes creades per l'usuari amb la sessió iniciada. Si l'usuari és un enquestat, retorna una llista buida
     */
    public java.util.List<Enquesta> getLlistatEnquestes() { return CD.getEnquestesUsuariActual(); }

    /**
     * Getter del codi d'una enquesta
     * @param e Enquesta de la qual trobar-ne el codi
     * @return Codi identificador de l'enquesta
     */
    public String getCodiEnquesta(Enquesta e) { return CD.getCodiEnquesta(e); }

    /**
     * Getter d'una enquesta en format JSON
     * @param e Enquesta que es retornarà en format JSON
     * @return Cadena de caràcters corresponent a l'enquesta e en format JSON
     * @throws IOException Error d'entrada/sortida en llegir l'arxiu que guarda l'enquesta
     */
    public String getTextEnquesta(Enquesta e) throws IOException {
        // Errors gestionats en el panel
        return CD.getContingutEnquesta(e);
    }

    /**
     * Getter de les respostes d'una enquesta en format JSON
     * @param e Enquesta les respostes de la qual es retornaran en format JSON o CSV
     * @param tipus Indica el format en què es retornaran les respostes
     * @return Cadena de caràcters corresponent al conjunt de respostes de l'enquesta {@code e} en format JSON o CSV segons {@code tipus}
     */
    public String getTextRespostes(Enquesta e, String tipus) { return CD.getContingutRespostes(e, tipus); }

    /**
     * Getter de la valoració mitjana d'una enquesta
     * @param e Enquesta de la qual retornar-ne la valoració mitjana
     * @return Mitjana de les valoracions rebudes de l'enquesta {@code e} en un número entre 0 i 5
     */
    public double getValoracioMitjana(Enquesta e) { return CD.getValoracioMitjana(e); }

    /**
     * Getter del número de respostes d'una enquesta
     * @param e Enquesta de la qual retornar-ne el número de respostes
     * @return Número de respostes registrades per a l'enquesta {@code e}
     */
    public int getNumRespostes(Enquesta e) { return CD.getNumRespostes(e); }

    //================================
    //            SETTERS
    //================================

    /**
     * Operació per iniciar la sessió d'un usuari. Es canvia al menú principal segons el tipus d'usuari si s'ha iniciat sessió correctament, o es mostra un missatge d'error altrament.
     * @param username Nom de l'usuari que vol iniciar sessió
     * @param password Contrasenya de l'usuari que vol iniciar sessió
     */
    public void login(String username, String password) {
        try {
            String type = CD.iniciarSessio(username, password);
            if (type.equals("Enquestador")) {
                pantallaEnquestador();
            } else if (type.equals("Enquestat")) {
                pantallaEnquestat();
            }
        } catch (Exception e) {
            missatgeError(e.getMessage());
        }
    }

    /**
     * Operació per tancar la sessió d'un usuari. Es comunica al domini que hi deixa d'haver un usuari actiu i es passa a la pantalla de benvinguda.
     */
    public void logout() {
        CD.logout();
        pantallaWelcome();
    }

    /**
     * Operació per registrar un nou usuari enquestat. Si es registra correctament, es fa login automàticament. Altrament, es mostra un missatge d'error
     * @param username Nom d'usuari que es vol registrar. Ha de ser únic en el sistema
     * @param password1 Primer camp de contrasenya nova
     * @param password2 Segon camp de contrasenya nova, per seguretat
     * @param email Correu electrònic del nou enquestat, opcional. Si s'introdueix, ha de seguir un format propi d'una adreça de correu electrònic
     * @param genere Gènere de l'enquestat. Només pot ser "Home" o "Dona"
     * @param dataNaix Data de naixement de l'usuari enquestat. Ha de ser una data en el passat i seguir el format AAAA-MM-DD
     * @param ciutat Ciutat de l'usuari enquestador
     */
    public void registrarEnquestat(String username, String password1, String password2, String email, String genere, String dataNaix, String ciutat) {
        if (!password1.equals(password2)) {
            missatgeError("Les contrasenyes no coincideixen.");
            return;
        }

        if (genere.equals("Home")) genere = "H";
        if (genere.equals("Dona")) genere = "D";

        try {
            CD.registrarEnquestat(username, password1, email, genere, dataNaix, ciutat);
            login(username, password1);
        } catch (IOException e) {
            missatgeError("Error en escriure l'usuari a disc.");
        } catch (RuntimeException e) {
            missatgeError(e.getMessage());
        }
    }

    /**
     * Operació per registrar un nou usuari enquestador. Si es registra correctament, es fa login automàticament. Altrament, es mostra un missatge d'error
     * @param username Nom d'usuari que es vol enregistrar. Ha de ser únic en el sistema
     * @param password1 Primer camp de contrasenya nova
     * @param password2 Segon camp de contrasenya nova, per seguretat
     * @param email Correu electrònic del nou enquestat, opcional. Si s'introdueix, ha de seguir un format propi d'una adreça de correu electrònic
     */
    public void registrarEnquestador(String username, String password1, String password2, String email) {
        if (!password1.equals(password2)) {
            missatgeError("Les contrasenyes no coincideixen.");
            return;
        }

        try {
            CD.registrarEnquestador(username, password1, email);
            pantallaEnquestador();
        } catch (IOException e) {
            missatgeError("Error en escriure l'usuari a disc.");
        } catch (RuntimeException e) {
            missatgeError(e.getMessage());
        }
    }

    /**
     * Operació que esborra el perfil amb la sessió iniciada actualment. Si es confirma, s'esborra l'usuari i les enquestes que ha creat, si és un usuari enquestador
     */
    public void esborrarPerfil() {
        if (popupConfirmacio("ATENCIÓ: S'esborrarà TOT. Aquesta acció no es pot desfer. Continuar?") == 0) {
            try {
                CD.esborrarPerfil();
            } catch (IOException e2) {
                missatgeError("Error en eliminar l'usuari del disc.");
            }

            pantallaWelcome();
        }
    }

    /**
     * Operació que crea una nova enquesta a partir d'un títol i una descripció. Mostra un missatge d'error si no es pot crear
     * @param titol Títiol de la nova enquesta. Ha de ser únic entre les enquestes creades per l'usuari creador
     * @param descripcio Descripció de la nova enquesta
     */
    public void crearEnquesta(String titol, String descripcio) {
        try {
            CD.crearEnquesta(titol, descripcio);
            pantallaEditarEnquesta();
        } catch (Exception e) {
            missatgeError(e.getMessage());
        }
    }

    /**
     * Operació que crea una nova enquesta a partir d'una plantilla d'enquesta. Mostra un missatge d'error si no es pot crear
     * @param seleccionada Plantilla d'enquesta seleccionada a partir de la qual fer una nova enquesta
     * @param titol Títol de la nova enquesta. Ha de ser únic entre les enquestes creades per l'usuari creador
     * @param descripcio Descripció de la nova enquesta
     */
    public void crearEnquesta(PlantillaEnquesta seleccionada, String titol, String descripcio) {
        try {
            CD.crearEnquesta(seleccionada, titol, descripcio);
            pantallaEditarEnquesta();
        } catch (Exception e) {
            missatgeError(e.getMessage());
        }
    }

    /**
     * Operació que importa una enquesta al sistema des d'un arxiu a memòria. Mostra un missatge d'error si no es pot importar
     * @param path Ruta on es guarda l'enquesta que es vol importar en format JSON
     */
    public void importarEnquesta(String path) {
        try {
            CD.importarEnquesta(path);
            missatgeConfirmacio("Enquesta importada correctament al sistema.");
        } catch (IOException e) {
            missatgeError("Error de lectura/escriptura: " + e.getMessage());
        } catch (Exception e) {
            missatgeError("Error inesperat en importar: " + e.getMessage());
        }
    }

    /**
     * Operació que obté una enquesta a partir del seu codi i passa a la pantalla per respondre-la
     * @param query Codi de l'enquesta a respondre
     */
    public void buscarIRespondreEnquesta(String query) {
        try {
            Enquesta e = CD.obtenirEnquesta(query);

            if (e != null) {
                pantallaRespondreEnquesta(e);
            } else {
                missatgeError("No s'ha trobat cap enquesta amb aquest codi o títol.");
            }
        } catch (Exception e) {
            missatgeError("Error buscant l'enquesta: " + e.getMessage());
        }
    }

    /**
     * Operació que guarda els canvis fets a una enquesta en memòria i torna al menú d'enquestador. Mostra un error si no s'han pogut guardar els canvis
     * @param e Enquesta els canvis de la qual s'han de guardar en memòria
     */
    public void guardarEnquesta(Enquesta e) {
        try {
            CD.guardarEnquesta(e);
            missatgeConfirmacio("Enquesta guardada correctament.");
            pantallaEnquestador();
        } catch (Exception ex) {
            missatgeError("Error en guardar l'enquesta: " + ex.getMessage());
        }
    }

    /**
     * Operació que guarda en memòria la resposta a una enquesta i torna al menú d'enquestat. Mostra un error si no s'ha pogut guardar
     * @param resposta Resposta de l'enquesta que s'ha de guardar
     * @param enquesta Enquesta a la qual s'estava responent
     */
    public void guardarResposta(CjtResposta resposta, Enquesta enquesta) {
        try {
            CD.guardarResposta(enquesta, resposta);
            missatgeConfirmacio("Resposta guardada correctament.");
            pantallaEnquestat();
        } catch (Exception e) {
            missatgeError("Error guardant la resposta: " + e.getMessage());
        }
    }

    /**
     * Operació que selecciona una nova enquesta com l'enquesta activa. L'utilitzen les pantalles que treballin sobre una enquesta.
     * @param e Enquesta que passa a ser l'activa
     */
    public void seleccionarEnquesta(Enquesta e) {
        try {
            CD.seleccionarEnquesta(e);
        } catch (Exception ex) {
            missatgeError("Error en triar l'enquesta: " + ex.getMessage());
        }
    }

    /**
     * Operació que esborra una enquesta del sistema. Mostra un error si no s'ha pogut esborrar correctament
     * @param e Enquesta la qual s'ha d'esborrar
     */
    public void esborrarEnquesta(Enquesta e) {
        try {
            CD.esborrarEnquesta(e);
            missatgeConfirmacio("Enquesta esborrada correctament.");
        } catch (Exception ex) {
            missatgeError("Error en esborrar l'enquesta: " + ex.getMessage());
        }
    }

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
        // Excepcions capturades a PanelResultatClustering
        return CD.executarClustering(e, k, a, d, i, t);
    }

    //================================
    //             POPUPS
    //================================

    /**
     * Finestra auxiliar que informa d'un error en executar una operació. Es mostra un botó per tancar la finestra
     * @param missatge Missatge d'error que es mostra
     */
    public void missatgeError(String missatge) {
        javax.swing.JOptionPane.showMessageDialog(null, missatge, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Finestra auxiliar per informar a l'usuari que una operació s'ha executat correctament
     * @param missatge Missatge de confirmació que es mostra
     */
    public void missatgeConfirmacio(String missatge) {
        javax.swing.JOptionPane.showMessageDialog(null, missatge, "Askora", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Finestra auxiliar per demanar confirmació a l'usuari d'una operació perillosa. Mostra dues opcions: Acceptar i cancel·lar
     * @param missatge Missatge que es mostra a l'usuari per demanar-li confirmació
     * @return Decisió que ha pres l'usuari. 0 si ha acceptat, 1 si ha cancel·lat
     */
    public int popupConfirmacio(String missatge) {
        return javax.swing.JOptionPane.showConfirmDialog(null, missatge, "Atenció", JOptionPane.OK_CANCEL_OPTION);
    }

    //================================
    //       CANVIS DE PANTALLA
    //================================

    /**
     * Canvia el programa a la pantalla de benvinguda
     */
    public void pantallaWelcome() {
        v.CanviaPanel(new PanelWelcome(this));
        v.setLocationRelativeTo(null);
    }

    /**
     * Canvia el programa a la pantalla de login
     */
    public void pantallaLogin() {
        v.CanviaPanel(new PanelLogin(this));
    }

    /**
     * Canvia el programa a la pantalla de registrar usuari
     */
    public void pantallaRegister() {
        v.CanviaPanel(new PanelRegister(this));
    }

    /**
     * Canvia el programa a la pantalla de menú d'usuari enquestador
     */
    public void pantallaEnquestador() {
        v.CanviaPanel(new PanelMenuEnquestador(this));
    }

    /**
     * Canvia el programa a la pantalla de menú d'usuari enquestat
     */
    public void pantallaEnquestat() {
        v.CanviaPanel(new PanelMenuEnquestat(this));
    }

    /**
     * Canvia el programa a la pantalla de respondre una enquesta
     * @param e Enquesta a respondre
     */
    public void pantallaRespondreEnquesta(Enquesta e) {
        v.CanviaPanel(new PanelRespondreEnquesta(this, e));
    }

    /**
     * Canvia el programa a la pantalla de crear una nova enquesta
     */
    public void pantallaCrearEnquesta() {
        v.CanviaPanel(new PanelCrearEnquesta(this));
    }

    /**
     * Canvia el programa a la pantalla d'editar una enquesta
     */
    public void pantallaEditarEnquesta() {
        v.CanviaPanel(new PanelEditarEnquesta(this));
    }

    /**
     * Canvia el programa a la pantalla de crear una nova enquesta a partir d'una plantilla
     */
    public void pantallaCrearDesDePlantilla() {
        v.CanviaPanel(new PanelCrearEnquestaPlantilla(this));
    }

    /**
     * Canvia el programa a la pantalla de selecció d'enquestes per iniciar l'algorisme de clustering
     */
    public void pantallaClustering() {
        v.CanviaPanel(new PanelSeleccioClustering(this));
    }

    /**
     * Canvia el programa a la pantalla de configuració de clustering
     * @param e Enquesta a partir de la qual fer-ne el clustering
     */
    public void pantallaConfigurarClustering(Enquesta e) {
        v.CanviaPanel(new PanelConfiguracioClustering(this, e));
    }

    /**
     * Canvia el programa a la pantalla de resultats de l'algorisme de clustering
     * @param e Enquesta sobre la qual fer-ne el clustering
     * @param alg Algorisme de clustering a executar. Pot ser K-Means o K-Medoids
     * @param dist Funció de distància global utilitzada en l'algorisme. Pot ser L1 (Manhattan) o L2 (Euclidiana)
     * @param init Algorisme d'inicialització de les distàncies entre respostes. Pot ser aleatori o K-Means++
     * @param imputeNulls de tractament de respostes nules. Pot ser distància màxima o imputació per mitjana
     * @param k Número de clusters a formar. Null indica trobar la k òptima mitjançant Elbow method
     */
    public void pantallaResultatClustering(Enquesta e, EnumAlgorisme alg, EnumDistancia dist, EnumInicialitzacio init, EnumTractNulls imputeNulls, Integer k) {
        v.CanviaPanel(new PanelResultatClustering(this, e, alg, dist, init, imputeNulls, k));
    }

    /**
     * Canvia el programa a la pantalla de consulta d'enquestes per seleccionar una enquesta i passar a la pantalla corresponent
     * @param mode Acció que passarà amb l'enquesta seleccionada un cop es confirmi la selecció. Pot ser Consultar o Editar
     */
    public void pantallaConsultarEnquesta(Accio_Enquesta mode) {
        v.CanviaPanel(new PanelConsultarEnquesta(this, mode));
    }

    /**
     * Canvia el programa a la pantalla de detalls d'una enquesta. S'utilitza l'enquesta actual guardada en el domini seleccionada a la pantalla de consulta
     */
    public void pantallaDetallEnquesta() {
        v.CanviaPanel(new PanelDetallEnquesta(this));
    }

    /**
     * Canvia el programa a la pantalla d'esborrat d'enquesta
     */
    public void pantallaEsborrarEnquesta() {
        v.CanviaPanel(new PanelEsborrarEnquesta(this));
    }

    /**
     * Canvia el programa a la pantalla d'exportació d'una enquesta
     */
    public void pantallaExportarEnquesta() {
        v.CanviaPanel(new PanelExportarEnquesta(this));
    }

    /**
     * Canvia el programa a la pantalla d'exportació de respostes d'una enquesta
     */
    public void pantallaExportarRespostes() {
        v.CanviaPanel(new PanelExportarRespostes(this));
    }
}
