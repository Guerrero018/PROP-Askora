package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * Panell d'edició d'enquestes
 * <p>Es mostra una llista de preguntes amb els seus detalls i diversos botons per afegir, editar i eliminar preguntes, i guardar els canvis.</p>
 * <p>Utilitza una finestra auxiliar com a assistent per editar preguntes</p>
 *
 * @author Martí Piris Grau
 */
public class PanelEditarEnquesta implements Panel {
    private JPanel contentPane;
    private JList<String> llista;
    private final DefaultListModel<String> llistaPreguntes;
    private JTextField descripcioE;
    private JButton btnAfegirPregunta;
    private JButton btnEditarPregunta;
    private JButton btnEliminarPregunta;
    private JButton btnGuardar;

    private final Enquesta e;

    /**
     * Constructora del panell. Construeix el layout amb una llista i quatre botons.
     * <p>Si es crea una nova pregunta o s'edita una pregunta ja existent, s'obre una finestra auxiliar per configurar la pregunta.</p>
     * @param cp Controlador de presentació utilitzat per les crides a la resta del programa
     */
    public PanelEditarEnquesta(ControladorPresentacio cp) {
        this.e = cp.getCurrentEnquesta();

        llistaPreguntes = new DefaultListModel<>();
        refrescarLlista();
        setupUI();

        btnAfegirPregunta.addActionListener(e -> new assistentPregunta(this));
        btnEditarPregunta.addActionListener(ev -> {
            if (llista.getSelectedIndex() >= 0) {
                int index = llista.getSelectedIndex();
                new assistentPregunta(this,
                        e.getEnunciatPregunta(index),
                        e.getDescripcioPregunta(index),
                        e.esPreguntaObligatoria(index),
                        e.preguntaTipusNom(index),
                        e.getOpcionsPregunta(index));
            } else {
                cp.missatgeError("Tria una pregunta per editar.");
            }
        });

        btnEliminarPregunta.addActionListener(ev -> {
            if (llista.getSelectedIndex() >= 0) {
                e.eliminarPregunta(llista.getSelectedIndex());
                refrescarLlista();
            } else {
                cp.missatgeError("Tria una pregunta per eliminar.");
            }
        });

        btnGuardar.addActionListener(ev ->  {
            e.setDescripcio(descripcioE.getText());
            cp.guardarEnquesta(e);
        } );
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

        JLabel titol = new JLabel("Editar enquesta");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        contentPane.add(titol, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        gbc.gridheight = 8;
        llista = new JList<>();
        llista.setModel(this.llistaPreguntes);
        llista.setPreferredSize((new Dimension(400, 400)));
        llista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contentPane.add(llista, gbc);

        gbc.gridheight = 1;
        gbc.gridx++;
        JLabel titolEL = new JLabel("Títol:");
        titolEL.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titolEL, gbc);

        gbc.gridy++;
        JLabel titolE = new JLabel(e.getTitol());
        titolE.setHorizontalAlignment(SwingConstants.CENTER);
        titolE.setFont(new Font("SansSerif", Font.BOLD, 15));
        contentPane.add(titolE, gbc);

        gbc.gridy++;
        JLabel descripcioEL = new JLabel("Descripció:");
        descripcioEL.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(descripcioEL, gbc);

        gbc.gridy++;
        descripcioE = new JTextField();
        descripcioE.setText(e.getDescripcio());
        descripcioE.setPreferredSize(new Dimension(250, 30));
        contentPane.add(descripcioE, gbc);

        gbc.gridy++;
        btnAfegirPregunta = new JButton("Afegir pregunta");
        btnAfegirPregunta.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnAfegirPregunta, gbc);

        gbc.gridy++;
        btnEditarPregunta = new JButton("Editar pregunta");
        btnEditarPregunta.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnEditarPregunta, gbc);

        gbc.gridy++;
        btnEliminarPregunta = new JButton("Eliminar pregunta");
        btnEliminarPregunta.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnEliminarPregunta, gbc);

        gbc.gridy++;
        btnGuardar = new JButton("Guardar i sortir");
        btnGuardar.setPreferredSize(new Dimension(200, 40));
        contentPane.add(btnGuardar, gbc);
    }

    /**
     * Actualitza la llista de preguntes quan hi ha algun canvi que les afecti
     */
    public void refrescarLlista() {
        llistaPreguntes.clear();
        for (int i = 0; i < e.getNumPreguntes(); i++) {
            String oblig = e.esPreguntaObligatoria(i) ? "<font color='red'> (*)</font>" : "";
            String tipus = e.preguntaTipusNom(i);
            String enunciat = e.getEnunciatPregunta(i);

            StringBuilder sb = new StringBuilder();
            sb.append("<html>");
            sb.append("<b>P").append(i + 1).append(oblig).append(": ");
            sb.append(enunciat);
            sb.append(" <font color='gray'>[").append(tipus).append("]</font>");

            if (e.preguntaTeOpcions(i)) {
                String[] opcions = e.getOpcionsPregunta(i);
                if (opcions != null && opcions.length > 0) {
                    sb.append("<br/>");
                    sb.append("&nbsp;&nbsp;&nbsp;&nbsp;<i>Opcions: ");
                    sb.append(String.join(", ", opcions));
                    sb.append("</i>");
                }
            }
            sb.append("</html>");
            llistaPreguntes.addElement(sb.toString());
        }
    }

    /**
     * Afegeix una pregunta a l'enquesta actual i s'actualitza la llista
     * @param enunciat Enunciat de la nova pregunta
     * @param descripcio Descripció de la nova pregunta
     * @param oblig Si la nova pregunta és obligatòria
     * @param tipus Tipus de la nova pregunta (Lliure, numèrica, múltiple...)
     * @param opcions Opcions de la nova pregunta, si en té
     */
    public void afegirPregunta(String enunciat, String descripcio, boolean oblig, String tipus, String[] opcions) {
        e.afegirPregunta(enunciat, descripcio, oblig, tipus, opcions);
        refrescarLlista();
    }

    /**
     * Edita una pregunta ja existent en l'enquesta i s'actualitza la llista
     * @param enunciat Nou enunciat de la pregunta
     * @param descripcio Nova descripció de la nova pregunta
     * @param oblig Si la pregunta passa a ser obligatòria o no
     * @param tipus Nou tipus de la pregunta (Lliure, numèrica, múltiple...)
     * @param opcions Noves opcions de la pregunta, si en té
     */
    public void editarPregunta(String enunciat, String descripcio, boolean oblig, String tipus, String[] opcions) {
        e.setEnunciatPregunta(llista.getSelectedIndex(), enunciat);
        e.setDescripcioPregunta(llista.getSelectedIndex(), descripcio);
        e.setPreguntaObligatoria(llista.getSelectedIndex(), oblig);
        e.setTipusPregunta(llista.getSelectedIndex(), tipus, opcions);
        refrescarLlista();
    }

    /**
     * Panell intern encarregat d'editar una pregunta.
     * Es mostren diversos camps de text, botons radials i desplegables per tal de que l'usuari pugui configurar la nova pregunta sense que es pugui equivocar
     */
    static class assistentPregunta {
        private JFrame f;
        private JTextField enunciat;
        private JTextField descripcio;
        private JRadioButton si;
        private JRadioButton no;
        private JLabel opcionsL;
        private JComboBox<String> tipus;
        private JTextArea opcions;
        private JButton btnAcceptarSub;
        private JButton btnCancelarSub;

        /**
         * Constructora de la subclasse per a una pregunta nova.
         * @param p Panell pare per poder retornar la informació
         */
        public assistentPregunta(PanelEditarEnquesta p) {
            setupUI();
            setupListeners(p, true);
        }

        /**
         * Constructora de la subclasse per a una pregunta ja existent
         * @param p Panell pare per poder retornar la informació
         * @param enunciat Enunciat actual de la pregunta
         * @param descripcio Descripció actual de la pregunta
         * @param oblig Obligatorietat actual de la pregunta
         * @param tipus Tipus actual de la pregunta
         * @param opcions Opcions actuals de la pregunta, si en té
         */
        public assistentPregunta(PanelEditarEnquesta p, String enunciat, String descripcio, boolean oblig, String tipus, String[] opcions) {
            setupUI();
            setupListeners(p, false);

            this.enunciat.setText(enunciat);
            this.descripcio.setText(descripcio);

            if (!oblig) {
                no.setSelected(true);
            }
            this.tipus.setSelectedItem(tipus);

            String opcionsJunt = "";
            for (String o : opcions) {
                opcionsJunt = opcionsJunt.concat(o + "\n");
            }
            this.opcions.setText(opcionsJunt.trim());
        }

        /**
         * Afegeix funcionalitat als botons. El botó d'acceptar prepara les dades dels diferents camps d'entrada i crida una operació diferent de {@code PanelEditarEnquesta} depenent de si era una pregunta nova o no
         * @param p Panell pare per poder retornar la informació
         * @param preguntaNova Indica si la pregunta és nova o no
         */
        private void setupListeners(PanelEditarEnquesta p, boolean preguntaNova) {
            btnCancelarSub.addActionListener(e -> f.dispose());

                btnAcceptarSub.addActionListener(e -> {
                    String[] opcions = this.opcions.isEnabled() ? this.opcions.getText().split("\\r?\\n") : new String[]{};
                    try {
                        if (preguntaNova) {
                            p.afegirPregunta(enunciat.getText(),
                                    descripcio.getText(),
                                    si.isSelected(),
                                    (String) tipus.getSelectedItem(),
                                    opcions
                            );
                        } else {
                            p.editarPregunta(enunciat.getText(),
                                    descripcio.getText(),
                                    si.isSelected(),
                                    (String) tipus.getSelectedItem(),
                                    opcions
                            );
                        }
                        f.dispose();
                    } catch (Exception exc){
                        javax.swing.JOptionPane.showMessageDialog(null, exc.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });

            tipus.addActionListener(e -> {
                if (Objects.equals(tipus.getSelectedItem(), "Numerica") || Objects.equals(tipus.getSelectedItem(), "Lliure")) {
                    opcions.setEnabled(false);
                    opcionsL.setEnabled(false);
                } else {
                    opcions.setEnabled(true);
                    opcionsL.setEnabled(true);
                }
            });
        }

        /**
         * Inicialitza els components gràfics
         */
        private void setupUI() {
            f = new JFrame();
            f.setTitle("Editor de pregunta");
            f.setIconImage(new ImageIcon("assets/logosmall.png").getImage());

            JPanel subPane = new JPanel(new GridBagLayout());
            subPane.setPreferredSize((new Dimension(550, 600)));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.BOTH;

            JLabel titol = new JLabel("Editar pregunta");
            titol.setFont(new Font("SansSerif", Font.BOLD, 18));
            titol.setHorizontalAlignment(SwingConstants.CENTER);
            gbc.gridwidth = 3;
            gbc.anchor = GridBagConstraints.PAGE_START;
            subPane.add(titol, gbc);
            gbc.gridwidth = 1;

            gbc.gridy++;
            JLabel enunciatL = new JLabel("Enunciat");
            subPane.add(enunciatL, gbc);
            gbc.gridx++;
            gbc.gridwidth = 2;
            enunciat = new JTextField();
            enunciat.setPreferredSize(new Dimension(350, 30));
            subPane.add(enunciat, gbc);
            gbc.gridx = 0;

            gbc.gridy++;
            gbc.gridwidth = 1;
            JLabel descripcioL = new JLabel("Descripció");
            subPane.add(descripcioL, gbc);
            gbc.gridx++;
            gbc.gridwidth = 2;
            descripcio = new JTextField();
            descripcio.setPreferredSize(new Dimension(350, 30));
            subPane.add(descripcio, gbc);
            gbc.gridx = 0;

            gbc.gridy++;
            gbc.gridwidth = 1;
            JLabel obligL = new JLabel("Obligatòria?");
            subPane.add(obligL, gbc);
            gbc.gridx++;
            si = new JRadioButton("Si");
            si.setSelected(true);
            ButtonGroup bg = new ButtonGroup();
            bg.add(si);
            no = new JRadioButton("No");
            bg.add(no);
            subPane.add(si, gbc);
            gbc.gridx++;
            subPane.add(no, gbc);
            gbc.gridx = 0;

            gbc.gridy++;
            JLabel tipusL = new JLabel("Tipus de pregunta");
            subPane.add(tipusL, gbc);
            gbc.gridx++;
            gbc.gridwidth = 2;
            tipus = new JComboBox<>(new String[]{"Multiple", "Numerica", "UnicaOrdenada", "UnicaNoOrdenada", "Lliure"});
            subPane.add(tipus, gbc);
            gbc.gridx = 0;

            gbc.gridy++;
            gbc.gridwidth = 1;
            opcionsL = new JLabel("Opcions (una per línea)");
            subPane.add(opcionsL, gbc);
            gbc.gridwidth = 2;
            gbc.gridx++;
            opcions = new JTextArea();
            JScrollPane scroll = new JScrollPane(opcions, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setPreferredSize(new Dimension(350, 90));
            subPane.add(scroll, gbc);

            gbc.gridy++;
            gbc.gridx = 1;
            btnAcceptarSub = new JButton("Guardar");
            subPane.add(btnAcceptarSub, gbc);
            gbc.gridy++;
            btnCancelarSub = new JButton("Cancel·lar");
            subPane.add(btnCancelarSub, gbc);

            f.setContentPane(subPane);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        }
    }
}
