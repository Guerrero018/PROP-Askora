package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Panell de registre d'un nou usuari
 * <p>Es mostren diversos elements d'entrada per configurar el nou usuari</p>
 * <p>Hi ha una opció per triar si es fa un usuari enquestat o enquestador. Els camps d'entrada disponibles s'habiliten i deshabiliten segons sigui necessari i l'usuari que es crei serà del tipus seleccionat</p>
 *
 * @author Martí Piris Grau
 */
public class PanelRegister extends JFrame implements Panel {
    private JPanel contentPane;

    private JRadioButton enquestat;
    private JRadioButton enquestador;

    private JTextField username;

    private JPasswordField password1;
    private JPasswordField password2;

    private JTextField email;

    private JLabel genereL;
    private JComboBox<String> genere;

    private JLabel dataNaixL;
    private JTextField dataNaix;

    private JLabel ciutatL;
    private JTextField ciutat;
    private JButton btnRegistrar;
    private JButton btnCancelar;

    /**
     * Constructora del panell. Construeix el layout amb múltiples camps d'entrada i dos botons: un per registrar-se i l'altre per tornar enrere.
     * <p>S'assignen també les funcionalitats dels botons per triar el tipus d'usuari, que habiliten i deshabiliten camps d'entrada exclusius d'un tipus d'usuari</p>
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelRegister(ControladorPresentacio cp) {
        setupUI();
        enquestat.addActionListener(e -> {
            dataNaix.setEnabled(true);
            ciutat.setEnabled(true);
            genere.setEnabled(true);
            genereL.setEnabled(true);
            dataNaixL.setEnabled(true);
            ciutatL.setEnabled(true);
        });

        enquestador.addActionListener(e -> {
            dataNaix.setEnabled(false);
            ciutat.setEnabled(false);
            genere.setEnabled(false);
            genereL.setEnabled(false);
            dataNaixL.setEnabled(false);
            ciutatL.setEnabled(false);
        });

        btnCancelar.addActionListener(e -> cp.pantallaWelcome());

        btnRegistrar.addActionListener(e -> {
            if (enquestat.isSelected())
                cp.registrarEnquestat(
                        username.getText(),
                        new String(password1.getPassword()),
                        new String(password2.getPassword()),
                        email.getText(),
                        (String) genere.getSelectedItem(),
                        dataNaix.getText(),
                        ciutat.getText());
            else cp.registrarEnquestador(
                    username.getText(),
                    new String(password1.getPassword()),
                    new String(password2.getPassword()),
                    email.getText());
        });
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

        JLabel titol = new JLabel("Registrar-se");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        contentPane.add(titol, gbc);
        gbc.gridwidth = 1;

        ButtonGroup bgTipus = new ButtonGroup();
        gbc.gridy++;
        enquestat = new JRadioButton("Enquestat");
        enquestat.setHorizontalAlignment(SwingConstants.CENTER);
        enquestat.setSelected(true);
        contentPane.add(enquestat, gbc);
        gbc.gridx++;
        enquestador = new JRadioButton("Enquestador");
        enquestador.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(enquestador, gbc);
        bgTipus.add(enquestat);
        bgTipus.add(enquestador);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel usernameL = new JLabel("Nom usuari:");
        contentPane.add(usernameL, gbc);
        gbc.gridx++;
        username = new JTextField();
        username.setPreferredSize(new Dimension(150, 30));
        contentPane.add(username, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel password1L = new JLabel("Contrasenya:");
        contentPane.add(password1L, gbc);
        gbc.gridx++;
        password1 = new JPasswordField();
        password1.setPreferredSize(new Dimension(150, 30));
        contentPane.add(password1, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel password2L = new JLabel("Repetir contrasenya:");
        contentPane.add(password2L, gbc);
        gbc.gridx++;
        password2 = new JPasswordField();
        password2.setPreferredSize(new Dimension(150, 30));
        contentPane.add(password2, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        JLabel emailL = new JLabel("Correu (opcional):");
        contentPane.add(emailL, gbc);
        gbc.gridx++;
        email = new JTextField();
        email.setPreferredSize(new Dimension(150, 30));
        email.setToolTipText("Format: exemple@exemple.exemple");
        contentPane.add(email, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        genereL = new JLabel("Gènere:");
        contentPane.add(genereL, gbc);
        gbc.gridx++;
        genere = new JComboBox<>(new String[]{"Tria...", "Home", "Dona"});

        genere.setPreferredSize(new Dimension(150, 30));
        contentPane.add(genere, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        dataNaixL = new JLabel("Data naixement:");
        contentPane.add(dataNaixL, gbc);
        gbc.gridx++;
        dataNaix = new JTextField();
        dataNaix.setPreferredSize(new Dimension(150, 30));
        dataNaix.setToolTipText("Format: AAAA-MM-DD");
        contentPane.add(dataNaix, gbc);
        gbc.gridx = 0;

        gbc.gridy++;
        ciutatL = new JLabel("Ciutat:");
        contentPane.add(ciutatL, gbc);
        gbc.gridx++;
        ciutat = new JTextField();
        ciutat.setPreferredSize(new Dimension(150, 30));
        contentPane.add(ciutat, gbc);
        gbc.gridx = 0;

        gbc.gridwidth = 2;
        gbc.gridy++;
        btnRegistrar = new JButton("Registrar-se");
        btnRegistrar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnRegistrar, gbc);
        gbc.gridy++;
        btnCancelar = new JButton("Cancel·lar");
        btnCancelar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnCancelar, gbc);
    }
}
