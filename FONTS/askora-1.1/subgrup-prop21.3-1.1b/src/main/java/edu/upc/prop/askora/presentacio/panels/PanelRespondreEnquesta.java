package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;
import edu.upc.prop.askora.domini.respostes.CjtRespostaImpl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * Panell dinàmic per a respondre enquestes.
 *
 * <p>Aquesta classe implementa un motor de generació de formularis. Llegeix la definició
 * de preguntes d'una {@link Enquesta} i crea els components Swing corresponents (Camps de text,
 * Spinners, CheckBoxes, RadioButtons) en temps d'execució.</p>
 *
 * <p>Utilitza el patró Strategy/Adapter mitjançant la interfície interna {@link InputPregunta}
 * per unificar el tractament de les respostes independentment del tipus de component visual.</p>
 *
 * @author Izan Guerrero Sevilla
 */
public class PanelRespondreEnquesta implements Panel {
    private JPanel mainPanel;
    private JPanel questionsPanel;

    private final List<InputPregunta> inputs = new ArrayList<>();

    private final ControladorPresentacio cp;
    private final Enquesta enquesta;

    /**
     * Constructor del panell.
     *
     * @param cp Controlador de presentació.
     * @param e  Objecte Enquesta que conté les preguntes a renderitzar.
     */
    public PanelRespondreEnquesta(ControladorPresentacio cp, Enquesta e) {
        this.cp = cp;
        this.enquesta = e;

        setupUI();
        generarFormulario();
    }

    /**
     * Retorna el panell principal amb el contingut.
     * @return Content pane.
     */
    @Override
    public JPanel getContentPane() {
        return mainPanel;
    }

    /**
     * Configura l'estructura base de la finestra: capçalera, àrea d'scroll central i botonera inferior.
     */
    private void setupUI() {
        mainPanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Responent: " + enquesta.getTitol());
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(15, 15, 15, 15));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(title, BorderLayout.NORTH);

        questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(questionsPanel);
        scrollPane.setPreferredSize(new Dimension(800, 700));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel·lar");
        JButton btnEnviar = new JButton("Enviar Respostes");

        btnCancel.addActionListener(ev -> cp.pantallaEnquestat());
        btnEnviar.addActionListener(ev -> enviarFormulario());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnEnviar);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Genera visualment les preguntes de l'enquesta.
     *
     * <p>Recorre totes les preguntes, crea un panell per a cadascuna amb el seu enunciat
     * i descripció, i invoca a {@link #crearInputSegonsTipus(int)} per obtenir el component
     * d'entrada adequat. També afegeix el control de valoració global al final.</p>
     */
    private void generarFormulario() {
        int numP = enquesta.getNumPreguntes();

        for (int i = 0; i < numP; i++) {
            JPanel pPanel = new JPanel();
            pPanel.setLayout(new BoxLayout(pPanel, BoxLayout.Y_AXIS));
            pPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
            pPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            String oblig = enquesta.esPreguntaObligatoria(i) ? " *" : "";
            JLabel lblEnunciat = new JLabel("<html><body style='width: 400px'><b>" + (i + 1) + ". " + enquesta.getEnunciatPregunta(i) + oblig + "</b></body></html>");
            JLabel lblDesc = new JLabel("<html><body style='width: 400px; color: gray'>" + enquesta.getDescripcioPregunta(i) + "</body></html>");

            pPanel.add(lblEnunciat);
            pPanel.add(lblDesc);
            pPanel.add(Box.createVerticalStrut(10));

            InputPregunta inputHandler = crearInputSegonsTipus(i);
            pPanel.add(inputHandler.getComponent());

            inputs.add(inputHandler);
            questionsPanel.add(pPanel);
            questionsPanel.add(new JSeparator());
        }

        JPanel valPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        valPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        valPanel.add(new JLabel("Valoració de l'enquesta (0-5): "));
        JSpinner valSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
        valPanel.add(valSpinner);
        valPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        questionsPanel.add(valPanel);

        mainPanel.putClientProperty("spinnerVal", valSpinner);
    }

    /**
     * Factoria que instancia la implementació correcta de {@link InputPregunta} segons el tipus de dada.
     *
     * @param index Índex de la pregunta a l'enquesta.
     * @return Una instància concreta que encapsula el component Swing (Text, Numèric, Múltiple o Únic).
     */
    private InputPregunta crearInputSegonsTipus(int index) {
        if (enquesta.preguntaTeOpcions(index)) {
            String[] ops = enquesta.getOpcionsPregunta(index);
            if (enquesta.preguntaEsMultiple(index)) {
                return new InputMultiple(ops);
            } else {
                return new InputUnica(ops, enquesta.preguntaEsUnicaOrdenada(index));
            }
        } else if (enquesta.preguntaEsNumerica(index)) {
            return new InputNumerico();
        } else {
            return new InputTexto();
        }
    }

    /**
     * Recull, valida i envia les respostes.
     *
     * <p>El procés és:</p>
     * <ol>
     * <li>Verifica que les preguntes obligatòries tinguin resposta.</li>
     * <li>Crea un objecte {@link CjtRespostaImpl}.</li>
     * <li>Recorre la llista d'inputs, extreu els valors i els afegeix al conjunt.</li>
     * <li>Envia el conjunt al controlador per a la seva persistència.</li>
     * </ol>
     */
    private void enviarFormulario() {
        for (int i = 0; i < inputs.size(); i++) {
            if (enquesta.esPreguntaObligatoria(i) && inputs.get(i).estaVacio()) {
                cp.missatgeError("La pregunta " + (i + 1) + " és obligatòria.");
                return;
            }
        }

        CjtRespostaImpl cjt = new CjtRespostaImpl(enquesta, cp.getCurrentUsername(), enquesta.getTitol());

        for (InputPregunta in : inputs) {
            cjt.afegirResposta(in.getValorRespuesta());
        }

        JSpinner valSp = (JSpinner) mainPanel.getClientProperty("spinnerVal");
        cjt.setValoracioEnquesta((Integer) valSp.getValue());

        cp.guardarResposta(cjt, enquesta);
    }

    /**
     * Interfície que defineix el contracte per als components d'entrada dinàmics.
     */
    interface InputPregunta {
        /** Retorna el component visual (JPanel, ScrollPane, etc.) per ser afegit a la vista. */
        JComponent getComponent();

        /** Retorna el valor introduït per l'usuari en el format adequat (String, Integer, Vector). */
        Object getValorRespuesta();

        /** Indica si el camp està buit, utilitzat per a la validació d'obligatorietat. */
        boolean estaVacio();
    }

    /**
     * Implementació per a preguntes de text lliure. Utilitza un JTextArea.
     */
    static class InputTexto implements InputPregunta {
        final JTextArea tf = new JTextArea(3, 40);
        final JScrollPane sp = new JScrollPane(tf);

        public JComponent getComponent() {
            tf.setLineWrap(true);
            tf.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            return sp;
        }

        public Object getValorRespuesta() {
            return tf.getText();
        }

        public boolean estaVacio() {
            return tf.getText().trim().isEmpty();
        }
    }

    /**
     * Implementació per a preguntes numèriques. Utilitza un JSpinner.
     */
    static class InputNumerico implements InputPregunta {
        final JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, -999999, 999999, 1));

        public JComponent getComponent() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
            p.add(spinner);
            return p;
        }

        public Object getValorRespuesta() {
            return spinner.getValue();
        }

        public boolean estaVacio() {
            return false;
        }
    }

    /**
     * Implementació per a preguntes de selecció única. Utilitza RadioButtons agrupats.
     * <p>Pot retornar l'índex seleccionat (si és ordenada) o el text de l'opció.</p>
     */
    static class InputUnica implements InputPregunta {
        final JPanel panel = new JPanel();
        final ButtonGroup bg = new ButtonGroup();
        final List<JRadioButton> radios = new ArrayList<>();
        final boolean ordenada;

        /**
         * Crea el grup de botons de ràdio.
         * @param ops Array d'opcions de text.
         * @param ordenada Si és true, es retornarà l'índex (1-based), si no, el text.
         */
        public InputUnica(String[] ops, boolean ordenada) {
            this.ordenada = ordenada;
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            for (String op : ops) {
                JRadioButton rb = new JRadioButton(op);
                bg.add(rb);
                panel.add(rb);
                radios.add(rb);
            }
        }

        public JComponent getComponent() {
            return panel;
        }

        public boolean estaVacio() {
            return bg.getSelection() == null;
        }

        public Object getValorRespuesta() {
            for (int i = 0; i < radios.size(); i++) {
                if (radios.get(i).isSelected()) return ordenada ? (i + 1) : radios.get(i).getText();
            }
            return ordenada ? -1 : "";
        }
    }

    /**
     * Implementació per a preguntes de selecció múltiple. Utilitza CheckBoxes.
     * <p>Retorna un Vector de Strings amb les opcions marcades.</p>
     */
    static class InputMultiple implements InputPregunta {
        final JPanel panel = new JPanel();
        final List<JCheckBox> checks = new ArrayList<>();

        public InputMultiple(String[] ops) {
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            for (String op : ops) {
                JCheckBox cb = new JCheckBox(op);
                panel.add(cb);
                checks.add(cb);
            }
        }

        public JComponent getComponent() {
            return panel;
        }

        public boolean estaVacio() {
            for (JCheckBox cb : checks) if (cb.isSelected()) return false;
            return true;
        }

        public Object getValorRespuesta() {
            Vector<String> sel = new Vector<>();
            for (JCheckBox cb : checks) if (cb.isSelected()) sel.add(cb.getText());
            return sel;
        }
    }
}