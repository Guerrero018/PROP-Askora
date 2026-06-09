package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Menú principal (Dashboard) per a l'usuari amb rol d'Enquestador.
 *
 * <p>Aquesta classe actua com a punt central de navegació, oferint accés a:</p>
 * <ul>
 * <li>Creació d'enquestes (buit o plantilla).</li>
 * <li>Gestió d'enquestes (consultar, editar, esborrar).</li>
 * <li>Anàlisi de dades (clustering) i exportació.</li>
 * <li>Gestió del compte.</li>
 * </ul>
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelMenuEnquestador implements Panel {
    private JPanel contentPane;
    private JLabel benvinguda;

    private JButton btnCrear;
    private JButton btnCrearPlantilla;
    private JButton btnConsultar;
    private JButton btnEditar;
    private JButton btnClustering;
    private JButton btnExportarEnquesta;
    private JButton btnExportarRespostes;
    private JButton btnEsborrarEnquesta;
    private JButton btnEsborrarPerfil;
    private JButton btnTancarSessio;

    /**
     * Constructor del menú. Enllaça cada botó amb la crida corresponent al controlador.
     *
     * @param cp Controlador de presentació per gestionar la navegació.
     */
    public PanelMenuEnquestador(ControladorPresentacio cp) {
        setupUI();

        benvinguda.setText("Benvingut/da a ASKORA, " + cp.getCurrentUsername());

        // (1) Crear enquesta
        btnCrear.addActionListener(e -> cp.pantallaCrearEnquesta());

        // (2) Crear des de plantilla
        btnCrearPlantilla.addActionListener(e -> cp.pantallaCrearDesDePlantilla());

        // (3) Consultar enquestes
        btnConsultar.addActionListener(e -> cp.pantallaConsultarEnquesta(Accio_Enquesta.CONSULTAR));

        // (4) Modificar/editar enquesta
        btnEditar.addActionListener(e -> cp.pantallaConsultarEnquesta(Accio_Enquesta.EDITAR));

        // (5) Opcions de clustering
        btnClustering.addActionListener(e -> cp.pantallaClustering());

        // (6) Exportar enquesta a JSON
        btnExportarEnquesta.addActionListener(e -> cp.pantallaExportarEnquesta());

        // (7) Exportar respostes a CSV/JSON
        btnExportarRespostes.addActionListener(e -> cp.pantallaExportarRespostes());

        // (8) Esborrar enquesta
        btnEsborrarEnquesta.addActionListener(e -> cp.pantallaEsborrarEnquesta());

        // (9) Esborrar perfil
        btnEsborrarPerfil.addActionListener(e -> cp.esborrarPerfil());

        // (0) Tancar Sessió
        btnTancarSessio.addActionListener(e -> cp.logout());
    }

    /**
     * Retorna el panell principal amb el contingut.
     * @return Content pane.
     */
    @Override
    public JPanel getContentPane() {
        return contentPane;
    }

    /**
     * Construeix la UI organitzada per seccions temàtiques utilitzant GridBagLayout.
     * <p>Utilitza mètodes auxiliars per evitar duplicació de codi en la creació de components.</p>
     */
    private void setupUI() {
        contentPane = new JPanel(new GridBagLayout());
        contentPane.setPreferredSize(new Dimension(700, 750)); // Un poco más alto por la cantidad de botones

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        benvinguda = new JLabel("Menú Enquestador");
        benvinguda.setFont(new Font("SansSerif", Font.BOLD, 18));
        benvinguda.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(20, 10, 20, 10);
        contentPane.add(benvinguda, gbc);

        gbc.insets = new Insets(5, 50, 5, 50); // Márgenes laterales para que los botones no sean tan anchos

        addSectionLabel("Creació", gbc);
        btnCrear = createStyledButton("Crear enquesta");
        contentPane.add(btnCrear, gbc);

        gbc.gridy++;
        btnCrearPlantilla = createStyledButton("Crear des de plantilla");
        contentPane.add(btnCrearPlantilla, gbc);

        addSectionLabel("Gestió", gbc);
        btnConsultar = createStyledButton("Consultar enquesta");
        contentPane.add(btnConsultar, gbc);

        gbc.gridy++;
        btnEditar = createStyledButton("Editar enquesta");
        contentPane.add(btnEditar, gbc);

        gbc.gridy++;
        btnEsborrarEnquesta = createStyledButton("Esborrar enquesta");
        btnEsborrarEnquesta.setForeground(Color.RED);
        contentPane.add(btnEsborrarEnquesta, gbc);

        addSectionLabel("Dades i Anàlisi", gbc);
        btnClustering = createStyledButton("Clustering");
        contentPane.add(btnClustering, gbc);

        gbc.gridy++;
        btnExportarEnquesta = createStyledButton("Exportar enquesta (JSON)");
        contentPane.add(btnExportarEnquesta, gbc);

        gbc.gridy++;
        btnExportarRespostes = createStyledButton("Exportar respostes (CSV/JSON)");
        contentPane.add(btnExportarRespostes, gbc);

        addSectionLabel("Compte", gbc);
        btnEsborrarPerfil = createStyledButton("Esborrar perfil");
        btnEsborrarPerfil.setForeground(Color.RED);
        contentPane.add(btnEsborrarPerfil, gbc);

        gbc.gridy++;
        btnTancarSessio = createStyledButton("Tancar sessió");
        contentPane.add(btnTancarSessio, gbc);
    }

    /**
     * Mètode auxiliar per afegir una etiqueta de secció separadora al Layout.
     *
     * @param text Text de la secció (ex: "Creació").
     * @param gbc  Restriccions del GridBag actuals.
     */
    private void addSectionLabel(String text, GridBagConstraints gbc) {
        gbc.gridy++;
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(Color.GRAY);
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        contentPane.add(label, gbc);
        gbc.gridy++;
    }

    /**
     * Fàbrica de botons estilitzats per mantenir la coherència visual.
     *
     * @param text Text del botó.
     * @return JButton configurat amb mida preferida.
     */
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(300, 35));
        return btn;
    }
}