package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

/**
 * Panell d'exportació d'enquestes
 * <p>Es mostra una llista d'enquestes per ser exportades en format JSON</p>
 * <p>Hi ha dos botons: un per exportar l'enquesta seleccionada i un altre per tornar enrere</p>
 *
 * @author Martí Piris Grau
 */
public class PanelExportarRespostes implements Panel {
    private JPanel contentPane;
    private JList<String> jListNoms;
    private DefaultListModel<String> listModel;
    private JButton btnExportar;
    private JButton btnCancel;
    private JComboBox<String> format;

    private List<Enquesta> llistaEnquestes;

    /**
     * Constructora del panell. Construeix el layout amb una llista, un desplegable i dos botons.
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelExportarRespostes(ControladorPresentacio cp) {
        setupUI();
        carregarDades(cp);

        btnExportar.addActionListener(e -> {
            int idx = jListNoms.getSelectedIndex();
            String extensio = "."+(format.getSelectedItem());
            extensio = extensio.toLowerCase();
            if (idx >= 0) {
                Enquesta seleccionada = llistaEnquestes.get(idx);
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
                chooser.setDialogTitle("Selecciona directori per exportar");
                if (extensio.contains("json")){
                    chooser.setFileFilter(new FileNameExtensionFilter("Arxius JSON (*.json)", "json"));
                } else {
                    chooser.setFileFilter(new FileNameExtensionFilter("Arxius CSV (*.csv)", "csv"));
                }
                chooser.setSelectedFile(new File("respostes" + extensio));

                int userSelection = chooser.showSaveDialog(contentPane);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    try {
                        File f = new File(cp.getTextRespostes(seleccionada, (String) format.getSelectedItem()));
                        String filename = chooser.getSelectedFile().toString();
                        filename = (filename.endsWith(extensio)) ? filename : filename+extensio;
                        try(FileWriter fw = new FileWriter(filename)) {
                            fw.write(f.toString());
                            cp.missatgeConfirmacio("Respostes exportades correctament.");
                        }
                    } catch (Exception exc) {
                        cp.missatgeError("Error en exportar les respostes: " + exc.getMessage());
                    }
                }

            } else {
                cp.missatgeError("Selecciona una enquesta per exportar.");
            }
        });

        btnCancel.addActionListener(e -> cp.pantallaEnquestador());
    }

    /**
     * Obté les dades de totes les enquestes i les carrega a la llista perquè l'usuari pugui triar
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    private void carregarDades(ControladorPresentacio cp) {
        this.llistaEnquestes = cp.getLlistatEnquestes();
        listModel.clear();
        if (llistaEnquestes.isEmpty()) {
            listModel.addElement("No hi ha enquestes.");
            btnExportar.setEnabled(false);
        } else {
            btnExportar.setEnabled(true);
            for (Enquesta enq : llistaEnquestes) {
                String codi = cp.getCodiEnquesta(enq);
                listModel.addElement(enq.getTitol() + " [" + codi + "]");
            }
        }
    }

    /**
     * Getter del panell de continguts. Necessari per poder canviar a aquesta pantalla
     * @return El panell de continguts
     */
    public JPanel getContentPane() {
        return contentPane;
    }

    /**
     * Inicialitza els components gràfics
     */
    private void setupUI() {
        contentPane = new JPanel(new GridBagLayout());
        contentPane.setPreferredSize((new Dimension(700, 700)));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        gbc.fill = GridBagConstraints.BOTH;

        JLabel titol = new JLabel("Exportar Respostes");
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

        gbc.gridy++;
        format = new JComboBox<>(new String[]{"JSON", "CSV"});
        format.setSelectedItem("JSON");
        contentPane.add(format, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        btnExportar = new JButton("Exportar respostes");
        btnExportar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnExportar, gbc);

        gbc.gridx++;
        btnCancel = new JButton("Cancel·lar");
        btnCancel.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCancel, gbc);
    }
}