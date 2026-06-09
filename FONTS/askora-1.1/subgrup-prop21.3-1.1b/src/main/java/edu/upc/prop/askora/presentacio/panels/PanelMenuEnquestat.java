package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * Menú principal per a l'usuari amb rol d'Enquestat.
 * <p>Utilitza finestres emergents (JOptionPane) amb instruccions en gris i cursiva.</p>
 */
public class PanelMenuEnquestat implements Panel {
    private JPanel contentPane;
    private JLabel benvinguda;
    private JButton btnRespondreCodi;
    private JButton btnImportar;
    private JButton btnEsborrarPerfil;
    private JButton btnTancarSessio;

    public PanelMenuEnquestat(ControladorPresentacio cp) {
        setupUI();

        benvinguda.setText("Benvingut/da, " + cp.getCurrentUsername());

        // 1. Respondre per Codi (MODIFICAT AMB ESTIL GRIS I CURSIVA)
        btnRespondreCodi.addActionListener(e -> {

            String missatge = "<html>" +
                    "<font color='gray'><i>" +
                    "<b>Format del codi:</b> owner_slug<br>" +
                    "on:<br>" +
                    "<ul>" +
                    "<li><b>owner</b> = username de l’enquestador</li>" +
                    "<li><b>slug</b>  = slug del titol de l’enquesta</li>" +
                    "</ul>" +
                    "</i></font>" +
                    "<br>" +
                    "Introdueix el codi a continuació:" +
                    "</html>";

            // Mostrem el quadre de diàleg
            String input = JOptionPane.showInputDialog(
                    contentPane,
                    missatge,
                    "Respondre Enquesta",
                    JOptionPane.QUESTION_MESSAGE
            );

            // Validació
            if (input != null && !input.trim().isEmpty()) {
                cp.buscarIRespondreEnquesta(input.trim());
            }
        });

        // 2. Importar JSON
        btnImportar.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Seleccionar Enquesta (JSON)");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Arxius JSON (*.json)", "json"));

            int userSelection = fileChooser.showOpenDialog(contentPane);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToImport = fileChooser.getSelectedFile();
                cp.importarEnquesta(fileToImport.getAbsolutePath());
            }
        });

        // 3. Esborrar Perfil
        btnEsborrarPerfil.addActionListener(e -> cp.esborrarPerfil());

        // 4. Logout
        btnTancarSessio.addActionListener(e -> cp.logout());
    }

    @Override
    public JPanel getContentPane() {
        return contentPane;
    }

    /**
     * Configuració visual del panell principal (Layout de botons)
     */
    private void setupUI() {
        contentPane = new JPanel(new GridBagLayout());
        contentPane.setPreferredSize(new Dimension(700, 700));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        benvinguda = new JLabel("Menú Enquestat");
        benvinguda.setFont(new Font("SansSerif", Font.BOLD, 18));
        benvinguda.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(benvinguda, gbc);

        gbc.gridy++;
        btnRespondreCodi = new JButton("Respondre per codi/títol");
        btnRespondreCodi.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnRespondreCodi, gbc);

        gbc.gridy++;
        btnImportar = new JButton("Importar enquesta (JSON)");
        btnImportar.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnImportar, gbc);

        gbc.gridy++;
        contentPane.add(Box.createVerticalStrut(20), gbc);

        gbc.gridy++;
        btnEsborrarPerfil = new JButton("Esborrar perfil");
        btnEsborrarPerfil.setForeground(Color.RED);
        btnEsborrarPerfil.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnEsborrarPerfil, gbc);

        gbc.gridy++;
        btnTancarSessio = new JButton("Tancar sessió");
        btnTancarSessio.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnTancarSessio, gbc);
    }
}