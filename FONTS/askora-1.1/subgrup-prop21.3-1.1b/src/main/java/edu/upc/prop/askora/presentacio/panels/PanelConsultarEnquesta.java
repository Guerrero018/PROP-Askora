package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panell genèric per a llistar i seleccionar enquestes.
 *
 * <p>Aquesta classe s'utilitza tant per al cas d'ús de <b>Consultar Enquesta</b> com per
 * al d'<b>Editar Enquesta</b>. El comportament del botó principal varia segons el mode
 * indicat al constructor.</p>
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelConsultarEnquesta implements Panel {
    private JPanel contentPane;
    private JList<String> jListNoms;
    private DefaultListModel<String> listModel;
    private JButton btnVeure;
    private JButton btnTornar;

    private final List<Enquesta> llistaEnquestesReals;

    /**
     * Constructor del panell.
     * <p>Configura la UI segons el mode i carrega les dades. Defineix l'acció del botó
     * principal per redirigir a la pantalla de detalls o d'edició.</p>
     *
     * @param cp   Controlador de presentació.
     * @param mode Enumeració {@link Accio_Enquesta} que defineix l'objectiu (CONSULTAR o EDITAR).
     */
    public PanelConsultarEnquesta(ControladorPresentacio cp, Accio_Enquesta mode) {
        this.llistaEnquestesReals = cp.getLlistatEnquestes();

        setupUI(mode);
        carregarLlista(cp);

        btnVeure.addActionListener(e -> {
            int idx = jListNoms.getSelectedIndex();
            if (idx >= 0) {
                Enquesta seleccionada = llistaEnquestesReals.get(idx);
                cp.seleccionarEnquesta(seleccionada);
                switch (mode) {
                    case CONSULTAR:
                        cp.pantallaDetallEnquesta();
                        break;
                    case EDITAR:
                        cp.pantallaEditarEnquesta();
                        break;
                }
            } else {
                cp.missatgeError("Selecciona una enquesta de la llista.");
            }
        });

        btnTornar.addActionListener(e -> cp.pantallaEnquestador());
    }

    /**
     * Omple el model de dades de la llista visual amb les enquestes obtingudes del controlador.
     *
     * @param cp Controlador de presentació per obtenir metadades (codi).
     */
    private void carregarLlista(ControladorPresentacio cp) {
        listModel.clear();
        if (llistaEnquestesReals.isEmpty()) {
            listModel.addElement("No hi ha enquestes.");
            btnVeure.setEnabled(false);
        } else {
            for (Enquesta enq : llistaEnquestesReals) {
                String codi = cp.getCodiEnquesta(enq);
                listModel.addElement(enq.getTitol() + " [" + codi + "]");
            }
        }
    }

    /**
     * Retorna el panell principal amb el contingut.
     * @return Content pane.
     */
    public JPanel getContentPane() {
        return contentPane;
    }

    /**
     * Inicialitza els components gràfics.
     * <p>Adapta el títol de la finestra i el text del botó d'acció segons el mode seleccionat.</p>
     *
     * @param mode Mode d'operació (CONSULTAR o EDITAR).
     */
    private void setupUI(Accio_Enquesta mode) {
        contentPane = new JPanel(new GridBagLayout());
        contentPane.setPreferredSize((new Dimension(700, 700)));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        gbc.fill = GridBagConstraints.BOTH;

        String text;
        text = switch (mode) {
            case CONSULTAR -> "Consultar enquestes";
            case EDITAR -> "Editar enquestes";
        };
        JLabel titol = new JLabel(text);
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridwidth = 2;
        contentPane.add(titol, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        listModel = new DefaultListModel<>();
        jListNoms = new JList<>(listModel);
        jListNoms.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(jListNoms);
        scroll.setPreferredSize(new Dimension(400, 400));

        gbc.gridwidth = 2;
        contentPane.add(scroll, gbc);
        gbc.gridwidth = 1;

        String text_boto;
        text_boto = switch (mode) {
            case CONSULTAR -> "Veure detalls";
            case EDITAR -> "Editar enquesta";
        };
        gbc.gridy++;
        btnVeure = new JButton(text_boto);
        btnVeure.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnVeure, gbc);

        gbc.gridx++;
        btnTornar = new JButton("Tornar");
        btnTornar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnTornar, gbc);
    }
}