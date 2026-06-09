package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;

/**
 * Panell que mostra el detall tècnic i estadístic d'una enquesta seleccionada.
 *
 * <p>Aquesta vista permet a l'usuari visualitzar:
 * <ul>
 * <li>Metadades bàsiques (títol, codi, data de creació).</li>
 * <li>Estadístiques simples (nombre de respostes, valoració mitjana).</li>
 * <li>Llista detallada de preguntes i les seves opcions.</li>
 * <li>Botons per visualitzar les exportacions en format CSV i JSON.</li>
 * </ul>
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelDetallEnquesta implements Panel {
    private JPanel contentPane;
    private final ControladorPresentacio cp;
    private final Enquesta enquesta;

    /**
     * Constructor del panell de detalls.
     * <p>Recupera l'enquesta actual del controlador i inicia la construcció de la interfície.</p>
     *
     * @param cp Instància del Controlador de Presentació per gestionar la navegació i dades.
     */
    public PanelDetallEnquesta(ControladorPresentacio cp) {
        this.cp = cp;
        this.enquesta = cp.getCurrentEnquesta();
        initUI();
    }

    /**
     * Inicialitza i construeix la jerarquia de components de la interfície gràfica.
     *
     * <p>El mètode s'encarrega de:</p>
     * <ol>
     * <li>Configurar el Layout principal (BorderLayout).</li>
     * <li>Crear el panell d'informació general (Fitxa) i omplir-lo amb dades.</li>
     * <li>Generar la llista de preguntes amb format HTML per a estils rics.</li>
     * <li>Configurar els botons d'acció per a l'exportació.</li>
     * </ol>
     */
    private void initUI() {
        contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Fitxa de l'Enquesta"));

        afegirDada(infoPanel, "Títol:", enquesta.getTitol());

        String codi = cp.getCodiEnquesta(enquesta);
        afegirDada(infoPanel, "Codi:", codi);

        afegirDada(infoPanel, "Descripció:", enquesta.getDescripcio());
        afegirDada(infoPanel, "Data Creació:", enquesta.getDataCreacio().toString());
        afegirDada(infoPanel, "Núm Preguntes:", String.valueOf(enquesta.getNumPreguntes()));

        int numRespostesReals = cp.getNumRespostes(enquesta);
        afegirDada(infoPanel, "Respostes Registrades:", String.valueOf(numRespostesReals));

        if (numRespostesReals > 0) {
            double mitjana = cp.getValoracioMitjana(enquesta);
            if (mitjana >= 0) {
                afegirDada(infoPanel, "Valoració Mitjana:", String.format("%.1f / 5,0", mitjana));
            } else {
                afegirDada(infoPanel, "Valoració Mitjana:", "Sense valoracions");
            }
        } else {
            afegirDada(infoPanel, "Valoració Mitjana:", "Sense valoracions");
        }

        contentPane.add(infoPanel, BorderLayout.NORTH);

        DefaultListModel<String> modelPreguntes = new DefaultListModel<>();
        for (int i = 0; i < enquesta.getNumPreguntes(); i++) {
            String oblig = enquesta.esPreguntaObligatoria(i) ? "<font color='red'>(*)</font>" : "";
            String tipus = enquesta.preguntaTipusNom(i);
            String enunciat = enquesta.getEnunciatPregunta(i);

            StringBuilder sb = new StringBuilder();
            sb.append("<html>");
            sb.append("<b>P").append(i + 1).append("</b> ").append(oblig).append(": ");
            sb.append(enunciat);
            sb.append(" <font color='gray'>[").append(tipus).append("]</font>");

            if (enquesta.preguntaTeOpcions(i)) {
                String[] opcions = enquesta.getOpcionsPregunta(i);
                if (opcions != null && opcions.length > 0) {
                    sb.append("<br/>");
                    sb.append("&nbsp;&nbsp;&nbsp;&nbsp;<i>Opcions: ");
                    sb.append(String.join(", ", opcions));
                    sb.append("</i>");
                }
            }
            sb.append("</html>");
            modelPreguntes.addElement(sb.toString());
        }

        JList<String> llistaPreguntes = new JList<>(modelPreguntes);
        llistaPreguntes.setFixedCellHeight(-1);

        JScrollPane scroll = new JScrollPane(llistaPreguntes);
        scroll.setBorder(BorderFactory.createTitledBorder("Detall de Preguntes i Opcions"));
        contentPane.add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel filesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        filesPanel.setBorder(BorderFactory.createTitledBorder("Resultats i Exportació"));

        JButton btnVeureCSV = new JButton("Veure CSV");
        JButton btnVeureJSON = new JButton("Veure JSON");

        btnVeureCSV.addActionListener(e -> mostrarDialegFitxer("CSV"));
        btnVeureJSON.addActionListener(e -> mostrarDialegFitxer("JSON"));

        filesPanel.add(new JLabel("Veure fitxers exportats: "));
        filesPanel.add(btnVeureCSV);
        filesPanel.add(btnVeureJSON);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnTornar = new JButton("Tornar enrere");
        btnTornar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTornar.addActionListener(e -> cp.pantallaConsultarEnquesta(Accio_Enquesta.CONSULTAR));

        navPanel.add(btnTornar);
        bottomPanel.add(filesPanel, BorderLayout.CENTER);
        bottomPanel.add(filesPanel, BorderLayout.CENTER);
        bottomPanel.add(navPanel, BorderLayout.SOUTH);

        contentPane.add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Mètode auxiliar per afegir un parell Etiqueta-Valor a un panell amb GridLayout.
     * <p>Afegeix primer l'etiqueta alineada a la dreta i després el valor en negreta.</p>
     *
     * @param p     Panell on afegir els components.
     * @param label Text de l'etiqueta (ex: "Títol:").
     * @param value Valor associat (ex: "Enquesta Satisfacció").
     */
    private void afegirDada(JPanel p, String label, String value) {
        p.add(new JLabel(label, SwingConstants.RIGHT));
        JLabel valLabel = new JLabel(" " + value);
        valLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        p.add(valLabel);
    }

    /**
     * Obre un quadre de diàleg modal mostrant el contingut del fitxer exportat.
     *
     * <p>Sol·licita al controlador el text del fitxer. Si no existeix o hi ha error,
     * mostra un missatge d'alerta. En cas contrari, mostra el text en un JTextArea
     * no editable dins d'un JScrollPane.</p>
     *
     * @param tipus Tipus de fitxer a visualitzar ("CSV" o "JSON").
     */
    private void mostrarDialegFitxer(String tipus) {
        String contingut = cp.getTextRespostes(enquesta, tipus);

        if (contingut == null) {
            cp.missatgeError("No s'ha trobat el fitxer " + tipus + ".\nAssegura't d'haver exportat l'enquesta.");
            return;
        }

        if (contingut.startsWith("Error")) {
            cp.missatgeError(contingut);
            return;
        }

        JTextArea textArea = new JTextArea(contingut);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(contentPane, scroll, "Visualitzant " + tipus, JOptionPane.PLAIN_MESSAGE);
    }

    /**
     * Retorna el component principal (contentPane) per ser integrat a la finestra principal.
     *
     * @return JPanel principal amb tot el contingut.
     */
    @Override
    public JPanel getContentPane() {
        return contentPane;
    }
}