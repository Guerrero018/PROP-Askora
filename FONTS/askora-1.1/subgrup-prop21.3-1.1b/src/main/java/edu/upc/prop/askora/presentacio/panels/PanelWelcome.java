package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Panell de benvinguda al programa.
 * <p>Es mostra el logo del programa, un botó per iniciar sessió i un botó per registrar-se.</p>
 * <p>En iniciar el programa o en tancar la sessió es passa a aquesta pantalla</p>
 *
 * @author Martí Piris Grau
 */
public class PanelWelcome implements Panel {
    private JPanel contentPane;
    private JLabel logo;
    private JButton btnLogin;
    private JButton btnRegister;

    /**
     * Constructora del panell. Construeix el layout amb un logo i dos botons, d'inici de sessió i de enregistrament
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelWelcome(ControladorPresentacio cp) {
        setupUI();

        btnLogin.addActionListener(e -> cp.pantallaLogin());
        btnRegister.addActionListener(e -> cp.pantallaRegister());

        Image img_logo = new ImageIcon("assets/logo.png").getImage().getScaledInstance(300, 300, Image.SCALE_DEFAULT);
        logo.setIcon(new ImageIcon(img_logo));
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
        gbc.fill = GridBagConstraints.HORIZONTAL;

        logo = new JLabel("");
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(logo, gbc);

        gbc.gridy++;
        btnLogin = new JButton("Iniciar sessió");
        btnLogin.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnLogin, gbc);

        gbc.gridy++;
        btnRegister = new JButton("Registrar-se");
        btnRegister.setPreferredSize(new Dimension(250, 40));
        contentPane.add(btnRegister, gbc);
    }

    /**
     * Getter del panell de continguts. Necessari per poder canviar a aquesta pantalla
     * @return El panell de continguts
     */
    public JPanel getContentPane() {
        return contentPane;
    }
}
