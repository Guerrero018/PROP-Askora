package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.PlantillaEnquesta;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panell de creació d'enquestes des d'una plantilla preestablerta.
 * <p>Es mostra una sèrie de plantilles que l'usuari pot triar. També tria el títol de la nova enquesta.</p>
 * <p>Un cop creada, es passa a la pantalla d'edició d'enquesta per poder editar-la i afegir preguntes</p>
 *
 * @author Martí Piris Grau
 */
public class PanelCrearEnquestaPlantilla implements Panel {
    private JPanel contentPane;
    private JList<String> jListNoms;
    private DefaultListModel<String> listModel;
    private JTextField titolE;
    private JTextField descripcioE;
    private JButton btnCrear;
    private JButton btnTornar;

    private final List<PlantillaEnquesta> llistaPlantilles;

    /**
     * Constructora del panell. Construeix el layout amb dues caixes de text, dos botons i una llista. S'assigna la funcionalitat corresponent a cada botó:
     * <ul>
     *     <li>En clicar sobre el botó de crear, es crea l'enquesta i es passa a la pantalla d'edició</li>
     *     <li>En clicar sobre el botó de cancel·lar, es torna al menú d'enquestador</li>
     * </ul>
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelCrearEnquestaPlantilla(ControladorPresentacio cp) {
        this.llistaPlantilles = cp.getPlantilles();

        setupUI();

        listModel.clear();
        for (PlantillaEnquesta p : llistaPlantilles) {
            listModel.addElement(p.getTitol());
        }

        btnCrear.addActionListener(e -> {
            int idx = jListNoms.getSelectedIndex();
            if (idx >= 0) {
                PlantillaEnquesta seleccionada = llistaPlantilles.get(idx);
                cp.crearEnquesta(seleccionada, titolE.getText(), descripcioE.getText());
            } else {
                cp.missatgeError("Selecciona una plantilla de la llista.");
            }
        });

        btnTornar.addActionListener(e -> cp.pantallaEnquestador());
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

        JLabel titol = new JLabel("Crear enquesta a partir de plantilla");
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
        scroll.setPreferredSize(new Dimension(400, 300));

        gbc.gridwidth = 2;
        contentPane.add(scroll, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        JLabel titolEL = new JLabel("Títol:");
        titolEL.setHorizontalAlignment(SwingConstants.LEFT);
        contentPane.add(titolEL, gbc);

        gbc.gridy++;
        JLabel descripcioEL = new JLabel("Descripció:");
        descripcioEL.setHorizontalAlignment(SwingConstants.LEFT);
        contentPane.add(descripcioEL, gbc);

        gbc.gridy--;
        gbc.gridx++;
        titolE = new JTextField();
        titolE.setPreferredSize(new Dimension(200, 30));
        contentPane.add(titolE, gbc);

        gbc.gridy++;
        descripcioE = new JTextField();
        descripcioE.setPreferredSize(new Dimension(200, 30));
        contentPane.add(descripcioE, gbc);

        gbc.gridx--;
        gbc.gridy++;
        btnCrear = new JButton("Crear");
        btnCrear.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCrear, gbc);

        gbc.gridx++;
        btnTornar = new JButton("Tornar");
        btnTornar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnTornar, gbc);
    }
}