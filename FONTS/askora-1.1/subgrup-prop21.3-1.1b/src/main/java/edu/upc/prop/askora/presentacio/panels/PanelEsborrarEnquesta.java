package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panell que permet a l'enquestador eliminar les seves enquestes.
 *
 * <p>Aquesta vista llista totes les enquestes disponibles i gestiona el flux d'eliminació
 * segura mitjançant popups de confirmació.</p>
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelEsborrarEnquesta implements Panel {
    private JPanel contentPane;
    private JList<String> jListNoms;
    private DefaultListModel<String> listModel;
    private JButton btnEsborrar;
    private JButton btnCancel;

    private List<Enquesta> llistaEnquestesReals;

    /**
     * Constructor del panell.
     * <p>Inicialitza la UI i carrega les dades. Defineix el listener del botó d'esborrar
     * per gestionar la confirmació i la crida al controlador.</p>
     *
     * @param cp Controlador de presentació.
     */
    public PanelEsborrarEnquesta(ControladorPresentacio cp) {
        setupUI();
        carregarDades(cp);

        btnEsborrar.addActionListener(e -> {
            int idx = jListNoms.getSelectedIndex();
            if (idx >= 0) {
                Enquesta seleccionada = llistaEnquestesReals.get(idx);
                int confirm = cp.popupConfirmacio("Segur que vols esborrar: " + seleccionada.getTitol() + "?");

                if (confirm == JOptionPane.YES_OPTION) {
                    cp.esborrarEnquesta(seleccionada);
                    // Refresquem la llista
                    carregarDades(cp);
                }
            } else {
                cp.missatgeError("Selecciona una enquesta per esborrar.");
            }
        });

        btnCancel.addActionListener(e -> cp.pantallaEnquestador());
    }

    /**
     * Recupera el llistat d'enquestes actualitzat del controlador i refresca el JList.
     *
     * <p>Si no hi ha enquestes, deshabilita el botó d'esborrar i mostra un missatge informatiu.</p>
     *
     * @param cp Controlador de presentació.
     */
    private void carregarDades(ControladorPresentacio cp) {
        this.llistaEnquestesReals = cp.getLlistatEnquestes();
        listModel.clear();
        if (llistaEnquestesReals.isEmpty()) {
            listModel.addElement("No hi ha enquestes.");
            btnEsborrar.setEnabled(false);
        } else {
            btnEsborrar.setEnabled(true);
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
     * Configura la disposició dels elements gràfics utilitzant GridBagLayout.
     * <p>Crea el títol, la llista amb scroll i els botons d'acció.</p>
     */
    private void setupUI() {
        contentPane = new JPanel(new GridBagLayout());
        contentPane.setPreferredSize((new Dimension(700, 700)));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        gbc.fill = GridBagConstraints.BOTH;

        JLabel titol = new JLabel("Esborrar Enquesta");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setForeground(Color.RED);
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

        gbc.gridy++;
        btnEsborrar = new JButton("Eliminar definitivament");
        btnEsborrar.setForeground(Color.RED);
        btnEsborrar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnEsborrar, gbc);

        gbc.gridx++;
        btnCancel = new JButton("Cancel·lar");
        btnCancel.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCancel, gbc);
    }
}