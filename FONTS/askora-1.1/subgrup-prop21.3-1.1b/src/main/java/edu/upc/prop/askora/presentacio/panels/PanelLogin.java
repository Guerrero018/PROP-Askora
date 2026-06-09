package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Panell d'inici de sessió
 * <p>Es mostra un camp de text per al nom d'usuari i la contrasenya</p>
 * <p>Hi ha dos botons: un per iniciar sessió i un altre per tornar enrere</p>
 *
 * @author Martí Piris Grau
 */
public class PanelLogin implements Panel {
    private JPanel contentPane;
    private JTextField username;
    private JPasswordField password;
    private JButton btnLogin;
    private JButton btnCancel;

    /**
     * Constructora del panell. S'assignen les funcionalitats dels botons que són fer login i tornar a la pantalla de benvinguda
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelLogin(ControladorPresentacio cp) {
        setupUI();

        btnLogin.addActionListener(e -> cp.login(username.getText(), new String(password.getPassword())));
        btnCancel.addActionListener(e -> cp.pantallaWelcome());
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

        JLabel titol = new JLabel("Iniciar sessió");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.PAGE_START;
        contentPane.add(titol, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        JLabel usernameL = new JLabel("Nom usuari");
        contentPane.add(usernameL, gbc);
        gbc.gridx++;
        username = new JTextField();
        username.setPreferredSize(new Dimension(150, 30));
        contentPane.add(username, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel passwordL = new JLabel("Contrasenya");
        contentPane.add(passwordL, gbc);
        gbc.gridx++;
        password = new JPasswordField();
        password.setPreferredSize(new Dimension(150, 30));
        contentPane.add(password, gbc);
        gbc.gridx = 0;

        gbc.gridwidth = 2;
        gbc.gridy++;
        btnLogin = new JButton("Iniciar sessió");
        btnLogin.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnLogin, gbc);
        gbc.gridy++;
        btnCancel = new JButton("Cancel·lar");
        btnCancel.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCancel, gbc);
    }
}
