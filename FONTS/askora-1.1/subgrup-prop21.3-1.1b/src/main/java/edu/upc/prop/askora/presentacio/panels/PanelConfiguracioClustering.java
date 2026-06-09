package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;

/**
 * Panell de configuració per a l'execució d'algorismes de clustering.
 *
 * <p>Permet configurar tots els paràmetres necessaris abans de llançar el procés
 * d'agrupament de respostes.</p>
 *
 * @author Askora Team
 */
public class PanelConfiguracioClustering extends JPanel implements Panel {
    private final JComboBox<String> comboAlgo;
    private final JComboBox<String> comboDist;
    private final JComboBox<String> comboInit;
    private final JSpinner spinnerK;
    private final JRadioButton rbNullMax;
    private final JRadioButton rbNullImpute;
    private final JRadioButton rbKManual;
    private final JRadioButton rbKAuto;


    /**
     * Constructor principal. Construeix el formulari i defineix la lògica d'interacció.
     *
     * <p>El constructor realitza les següents tasques:</p>
     * <ul>
     * <li>Defineix el GridBagLayout per al formulari.</li>
     * <li>Inicialitza els components de selecció (Combos, RadioButtons).</li>
     * <li>Configura la lògica de validació del nombre de clústers (K) basant-se en
     * el nombre de respostes disponibles.</li>
     * <li>Afegeix els listeners per activar/desactivar l'entrada manual de K.</li>
     * <li>Defineix l'acció del botó "Executar", que recull tots els valors, els converteix
     * als Enums del domini i crida al {@link ControladorPresentacio}.</li>
     * </ul>
     *
     * @param cp Controlador de presentació per gestionar la navegació i execució.
     * @param e  Enquesta sobre la qual es realitzarà el clustering.
     */
    public PanelConfiguracioClustering(ControladorPresentacio cp, Enquesta e) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titol
        JLabel title = new JLabel("Configuració Paràmetres");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        // Algorisme
        gbc.gridy++; gbc.gridwidth = 1;
        add(new JLabel("Algorisme:"), gbc);
        gbc.gridx = 1;
        comboAlgo = new JComboBox<>(new String[]{"K-Means", "K-Medoids"});
        add(comboAlgo, gbc);

        // Distancia
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Distància:"), gbc);
        gbc.gridx = 1;
        comboDist = new JComboBox<>(new String[]{"L1 (Manhattan)", "L2 (Euclidiana)"});
        add(comboDist, gbc);

        // Inicialització
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Inicialització:"), gbc);
        gbc.gridx = 1;
        comboInit = new JComboBox<>(new String[]{"Aleatòria", "K-Means++"});
        add(comboInit, gbc);

        // Tractament nulls
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Tractament de nulls:"), gbc);
        gbc.gridx = 1;

        rbNullMax = new JRadioButton("Distància màxima", true);
        rbNullImpute = new JRadioButton("Imputar per mitjana");

        ButtonGroup bgNulls = new ButtonGroup();
        bgNulls.add(rbNullMax);
        bgNulls.add(rbNullImpute);

        JPanel pnlNulls = new JPanel(new GridLayout(2, 1));
        pnlNulls.add(rbNullMax);
        pnlNulls.add(rbNullImpute);

        add(pnlNulls, gbc);

        // Selecció de k
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Nombre de clústers:"), gbc);
        gbc.gridx = 1;

        rbKManual = new JRadioButton("Manual", true);
        rbKAuto = new JRadioButton("Automàtic (Elbow)");

        ButtonGroup bgK = new ButtonGroup();
        bgK.add(rbKManual);
        bgK.add(rbKAuto);

        int maxK = cp.getNumRespostes(e);
        if (maxK == 0) {
            cp.missatgeError("Aquesta enquesta encara no té respostes.");
            cp.pantallaClustering();
        }
        spinnerK = new JSpinner(new SpinnerNumberModel(Math.min(2, maxK), 1, maxK, 1));

        rbKManual.addActionListener(ev -> spinnerK.setEnabled(true));
        rbKAuto.addActionListener(ev -> spinnerK.setEnabled(false));

        JPanel pnlK = new JPanel(new GridLayout(3, 1));
        pnlK.add(rbKManual);
        pnlK.add(rbKAuto);
        pnlK.add(spinnerK);

        add(pnlK, gbc);

        // Botons
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        JPanel pnlBtn = new JPanel();
        JButton btnCancel = new JButton("Cancel·lar");
        JButton btnOk = new JButton("Executar");

        btnCancel.addActionListener(ev -> cp.pantallaClustering());
        btnOk.addActionListener(ev -> {
            EnumAlgorisme alg = comboAlgo.getSelectedIndex() == 0 ? EnumAlgorisme.KMEANS : EnumAlgorisme.KMEDOIDS;
            EnumDistancia dist = comboDist.getSelectedIndex() == 0 ? EnumDistancia.L1 : EnumDistancia.L2;
            EnumInicialitzacio init = comboInit.getSelectedIndex() == 0 ? EnumInicialitzacio.RANDOM : EnumInicialitzacio.KMEANSPLUSPLUS;

            EnumTractNulls imputeNulls = rbNullImpute.isSelected() ? EnumTractNulls.MITJANA : EnumTractNulls.DISTMAX;

            Integer k = rbKManual.isSelected()
                    ? (Integer) spinnerK.getValue()
                    : null;

            // Executar clustering i passar a la pantalla de resultats
            cp.pantallaResultatClustering(e, alg, dist, init, imputeNulls, k);

        });

        pnlBtn.add(btnCancel);
        pnlBtn.add(btnOk);
        add(pnlBtn, gbc);
    }

    /**
     * Retorna el propi panell ja que aquesta classe estén directament de JPanel.
     * @return this instance.
     */
    @Override
    public JPanel getContentPane() { return this; }
}