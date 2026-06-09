package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panell per a llistar i seleccionar enquestes per executar clustering.
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelSeleccioClustering extends JPanel implements Panel {
    private JList<String> jList;
    private List<Enquesta> llistaEnquestes;

    /**
     * Constructora del panell.
     * <p>Configura la UI segons el mode i carrega les dades. Defineix les accions dels botons del panell</p>
     *
     * @param cp   Controlador de presentació.
     */
    public PanelSeleccioClustering(ControladorPresentacio cp) {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Selecciona Enquesta per Clustering", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(title, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();
        jList = new JList<>(model);
        llistaEnquestes = cp.getLlistatEnquestes();

        if (llistaEnquestes.isEmpty()) {
            model.addElement("No tens enquestes.");
            jList.setEnabled(false);
        } else {
            for (Enquesta e : llistaEnquestes) {
                String codi = cp.getCodiEnquesta(e);
                int nResp = cp.getNumRespostes(e);
                model.addElement(e.getTitol() + " [" + codi + "] (" + nResp + " respostes)");
            }
        }

        add(new JScrollPane(jList), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton btnBack = new JButton("Tornar");
        JButton btnNext = new JButton("Següent");

        btnBack.addActionListener(e -> cp.pantallaEnquestador());
        btnNext.addActionListener(e -> {
            int idx = jList.getSelectedIndex();
            if (idx == -1) {
                cp.missatgeError("Selecciona una enquesta.");
                return;
            }
            Enquesta sel = llistaEnquestes.get(idx);
            cp.pantallaConfigurarClustering(sel);
        });

        if (llistaEnquestes.isEmpty()) btnNext.setEnabled(false);

        btnPanel.add(btnBack);
        btnPanel.add(btnNext);
        add(btnPanel, BorderLayout.SOUTH);
    }

    /**
     * Retorna el propi panell ja que aquesta classe estén directament de JPanel.
     * @return this instance.
     */
    @Override
    public JPanel getContentPane() { return this; }
}