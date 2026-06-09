package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Panell de creació d'enquestes des de zero.
 * <p>L'usuari només indica el títol de l'enquesta i la descripció.</p>
 * <p>Un cop creada, es passa a la pantalla d'edició d'enquesta per poder editar-la i afegir preguntes</p>
 *
 * @author Martí Piris Grau
 */
public class PanelCrearEnquesta implements Panel{
    private JPanel contentPane;
    private JTextField titolE;
    private JTextField descripcio;
    private JButton btnCrear;
    private JButton btnCancel;

    /**
     * Constructora del panell. Construeix el layout amb dues caixes de text i dos botons. S'assigna la funcionalitat corresponent a cada botó:
     * <ul>
     *     <li>En clicar sobre el botó de crear, es crea l'enquesta i es passa a la pantalla d'edició</li>
     *     <li>En clicar sobre el botó de cancel·lar, es torna al menú d'enquestador</li>
     * </ul>
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelCrearEnquesta(ControladorPresentacio cp) {
        setupUI();
        btnCrear.addActionListener(e -> cp.crearEnquesta(titolE.getText(), descripcio.getText()));
        btnCancel.addActionListener(e -> cp.pantallaEnquestador());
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

        JLabel titol = new JLabel("Crear nova enquesta");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.PAGE_START;
        contentPane.add(titol, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        JLabel titolL = new JLabel("Títol");
        contentPane.add(titolL, gbc);
        gbc.gridx++;
        titolE = new JTextField();
        titolE.setPreferredSize(new Dimension(250, 30));
        contentPane.add(titolE, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel descripcioL = new JLabel("Descripció");
        contentPane.add(descripcioL, gbc);
        gbc.gridx++;
        descripcio = new JTextField();
        descripcio.setPreferredSize(new Dimension(250, 30));
        contentPane.add(descripcio, gbc);
        gbc.gridx = 0;

        gbc.gridwidth = 2;
        gbc.gridy++;
        btnCrear = new JButton("Crear");
        btnCrear.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCrear, gbc);
        gbc.gridy++;
        btnCancel = new JButton("Cancel·lar");
        btnCancel.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCancel, gbc);
    }
}
