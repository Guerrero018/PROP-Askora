package edu.upc.prop.askora.presentacio.panels;

import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.presentacio.ControladorPresentacio;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panell gràfic que mostra el resultat final del procés de clustering
 * aplicat a una enquesta.
 * <p>
 * Inclou informació descriptiva de l'execució, l'assignació de respostes
 * als clústers, els representants (centroides o medoides) i una projecció
 * 2D mitjançant MDS.
 *
 * @author Iker Jiménez Rejas
 */
public class PanelResultatClustering extends JPanel implements Panel {
    /** Controlador de presentació per coordinar la navegació i accions */
    private final ControladorPresentacio cp;
    /** Algorisme de clustering utilitzat (K-Means o K-Medoids) */
    private final EnumAlgorisme alg;
    /** Mètrica de distància utilitzada pel clustering */
    private final EnumDistancia dist;
    /** Estratègia d'inicialització dels clústers */
    private final EnumInicialitzacio init;
    /** Tractament aplicat als valors nuls */
    private final EnumTractNulls imputeNulls;
    /** Nombre de clústers desitjats */
    private final Integer k;
    /** Enquesta sobre la qual s'executa el clustering */
    private Enquesta enquesta;
    /** Resultat final del clustering */
    private ResultatFinal resultat;

    /**
     * Constructor del panell de resultats de clustering.
     *
     * @param cp controlador de presentació
     * @param e enquesta analitzada
     * @param alg algorisme de clustering
     * @param dist distància utilitzada
     * @param init inicialització dels clústers
     * @param imputeNulls tractament de valors nuls
     * @param k nombre de clústers
     */
    public PanelResultatClustering(ControladorPresentacio cp,
                                   Enquesta e, EnumAlgorisme alg, EnumDistancia dist, EnumInicialitzacio init, EnumTractNulls imputeNulls, Integer k) {
        this.cp = cp;
        this.enquesta = e;
        this.alg = alg;
        this.dist = dist;
        this.init = init;
        this.k = k;
        this.imputeNulls = imputeNulls;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setPreferredSize(new Dimension(900, 600));

        // UI inicial “carregant…”
        add(buildLoadingView(), BorderLayout.CENTER);

        // executar en background y després muntar tabs
        executarClusteringAsync();
    }

    /**
     * Construeix el text descriptiu amb els metadades del resultat.
     *
     * @return text informatiu del clustering
     */
    private String buildMetaText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Enquesta: ").append(resultat.enquestaTitol()).append("\n");
        sb.append("Algorisme: ").append(alg == EnumAlgorisme.KMEANS ? "K-Means" : "K-Medoids").append("\n");
        sb.append("Distància: ").append(dist == EnumDistancia.L1 ? "L1" : "L2").append("\n");
        sb.append("Inicialització: ").append(init == EnumInicialitzacio.RANDOM ? "Random" : "K-Means++").append("\n");
        sb.append("n (respostes): ").append(resultat.nRespostes())
                .append(" · p (variables): ").append(resultat.nVariables())
                .append(" · k: ").append(resultat.kFinal())
                .append(" · iteracions: ").append(resultat.iteracions())
                .append("\n");
        sb.append("Silhouette: ");
        if (resultat.silhouette() == null) sb.append("N/A");
        else sb.append(String.format(java.util.Locale.ROOT, "%.4f", resultat.silhouette()));
        return sb.toString();
    }

    /**
     * Construeix la pestanya amb l'assignació de cada resposta al seu clúster.
     *
     * @return component gràfic de l'assignació
     */
    private JComponent buildAssignacioTab() {
        String[] cols = {"Resposta", "Clúster"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (int i = 0; i < resultat.labels().length; i++) {
            model.addRow(new Object[]{i + 1, "C" + resultat.labels()[i]});
        }
        JTable table = new JTable(model);
        return new JScrollPane(table);
    }

    /**
     * Construeix la pestanya dels representants dels clústers.
     * <ul>
     *     <li>K-Means: centroides</li>
     *     <li>K-Medoids: medoides</li>
     * </ul>
     *
     * @return component gràfic dels representants
     */
    private JComponent buildRepresentantsTab() {
        // K-MEANS -> matriu de centroides (clusters x preguntes)
        if (alg == EnumAlgorisme.KMEANS) {
            int k = resultat.kFinal();
            int p = resultat.nVariables();
            // Text explicatiu
            JTextArea info = new JTextArea(
                    "Cada fila representa un cluster.\n" +
                            "Cada columna Qi representa el valor mitjà del centroide " +
                            "par la pregunta i."
            );
            info.setEditable(false);
            info.setFocusable(false);
            info.setOpaque(false);
            info.setLineWrap(true);
            info.setWrapStyleWord(true);
            info.setFont(new Font("SansSerif", Font.PLAIN, 12));
            info.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

            // Columnes
            String[] cols = new String[p + 1];
            cols[0] = "Clúster";
            for (int j = 0; j < p; j++) {
                cols[j + 1] = "Q" + (j + 1);
            }

            // Data
            Object[][] data = new Object[k][p + 1];

            for (int c = 0; c < k; c++) {
                data[c][0] = "C" + (c);
                Object[] centroide = resultat.centers()[c];
                for (int j = 0; j < p; j++) {
                    Object v = (j < centroide.length ? centroide[j] : null);
                    data[c][j + 1] = (v == null ? "-" : formatValor(v));
                }
            }

            // Taula
            DefaultTableModel model = new DefaultTableModel(data, cols) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            JTable table = new JTable(model);
            table.setRowSelectionAllowed(false);
            table.setFillsViewportHeight(true);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            JScrollPane scroll = new JScrollPane(table);

            JPanel panel = new JPanel(new BorderLayout());
            panel.add(info, BorderLayout.NORTH);
            panel.add(scroll, BorderLayout.CENTER);

            return panel;
        }

        // K-MEDOIDS -> cluster -> medoid (resposta representativa)
        String[] cols = {"Clúster", "Medoid (resposta)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        if (resultat.representativeIndices() != null) {
            for (int c = 0; c < resultat.representativeIndices().length; c++) {
                model.addRow(new Object[]{ "C" + (c), resultat.representativeIndices()[c] + 1 });
            }
        }

        JTable table = new JTable(model);
        return new JScrollPane(table);
    }

    /**
     * Dona format textual a un valor del centroide.
     *
     * @param valor valor a formatar
     * @return representació en string
     */
    private static String formatValor(Object valor) {
        if (valor == null) return "null";
        if (valor instanceof java.util.List<?> list) return list.toString();
        return String.valueOf(valor);
    }

    /**
     * Construeix la pestanya de projecció 2D mitjançant MDS.
     *
     * @return component gràfic de projecció
     */
    private JComponent buildProjectionTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFocusable(false);
        info.setOpaque(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        info.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        StringBuilder sb = new StringBuilder();

        sb.append("Cada punt representa una resposta projectada en 2D.\n");

        if (alg == EnumAlgorisme.KMEDOIDS) {
            sb.append("Els punts marcats amb '*' corresponen als medoides ")
                    .append("(respostes representatives de cada cluster).\n");
        }

        sb.append("\n")
                .append("Nivell d'interpretació del MDS (Stress): ")
                .append(String.format("%.4f", resultat.mdsStress()));

        if (resultat.mdsStressInterpretation() != null && !resultat.mdsStressInterpretation().isEmpty()) {
            sb.append(" — ").append(resultat.mdsStressInterpretation());
        }

        info.setText(sb.toString());


        panel.add(info, BorderLayout.NORTH);

        panel.add(new ScatterPlotPanel(resultat), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Mostra una vista de càrrega mentre s'executa el clustering.
     *
     * @return component de càrrega
     */
    private JComponent buildLoadingView() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(new JLabel("Executant clustering. Si us plau, espera..."), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    /**
     * Executa el clustering de forma asíncrona utilitzant SwingWorker
     * i actualitza la interfície quan finalitza.
     */
    private void executarClusteringAsync() {
        SwingWorker<ResultatFinal, Void> worker = new SwingWorker<>() {
            @Override
            protected ResultatFinal doInBackground() {
                return cp.executarClustering(enquesta, k, alg, dist, init, imputeNulls); // mètode privat (sense Swing)
            }

            @Override
            protected void done() {
                try {
                    resultat = get();
                    removeAll();
                    add(buildResultView(), BorderLayout.CENTER);
                    revalidate();
                    repaint();
                } catch (Exception ex) {
                    cp.missatgeError("Error executant el clustering: " + ex.getMessage());
                    cp.pantallaConfigurarClustering(enquesta);
                }
            }
        };
        worker.execute();
    }

    /**
     * Construeix la vista principal amb totes les pestanyes de resultats.
     *
     * @return component principal del panell
     */
    private JComponent buildResultView() {
        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Resultat del clustering", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(title, BorderLayout.NORTH);

        JTextArea meta = new JTextArea();
        meta.setEditable(false);
        meta.setFocusable(false);
        meta.setOpaque(false);
        meta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        meta.setText(buildMetaText());
        header.add(meta, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assignació", buildAssignacioTab());
        tabs.addTab(alg == EnumAlgorisme.KMEANS ? "Centroides" : "Medoids",
                buildRepresentantsTab());
        tabs.addTab("Projecció 2D", buildProjectionTab());
        root.add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton backToConfig = new JButton("Tornar a configurar");
        JButton backToList = new JButton("Tornar a enquestes");
        backToConfig.addActionListener(ev -> cp.pantallaConfigurarClustering(enquesta));
        backToList.addActionListener(ev -> cp.pantallaClustering());
        footer.add(backToConfig);
        footer.add(backToList);

        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    /**
     * Retorna el panell principal per a la integració amb el sistema de pantalles.
     *
     * @return panell actual
     */
    @Override
    public JPanel getContentPane() {
        return this;
    }

    /**
     * Panell intern per representar gràficament una projecció 2D
     * de les respostes sense utilitzar llibreries externes.
     */
    private static class ScatterPlotPanel extends JPanel {
        /** Resultat del clustering a visualitzar */
        private final ResultatFinal r;

        /**
         * Constructor del panell de dispersió.
         *
         * @param r resultat del clustering
         */
        ScatterPlotPanel(ResultatFinal r) {
            this.r = r;
            setPreferredSize(new Dimension(700, 450));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        }

        /**
         * Dibuixa els punts projectats en 2D i els acoloreix segons el clúster.
         *
         * @param g context gràfic
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (r.coords2D() == null || r.coords2D().length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int pad = 35;

                double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
                double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
                for (double[] xy : r.coords2D()) {
                    if (xy[0] < minX) minX = xy[0];
                    if (xy[0] > maxX) maxX = xy[0];
                    if (xy[1] < minY) minY = xy[1];
                    if (xy[1] > maxY) maxY = xy[1];
                }
                double rangeX = (maxX - minX);
                double rangeY = (maxY - minY);
                if (rangeX == 0) rangeX = 1;
                if (rangeY == 0) rangeY = 1;

                // Eixos
                g2.setColor(Color.GRAY);
                g2.drawLine(pad, h - pad, w - pad, h - pad);
                g2.drawLine(pad, pad, pad, h - pad);

                // Punts
                for (int i = 0; i < r.coords2D().length; i++) {
                    double x = r.coords2D()[i][0];
                    double y = r.coords2D()[i][1];
                    int px = pad + (int) ((x - minX) / rangeX * (w - 2 * pad));
                    int py = (h - pad) - (int) ((y - minY) / rangeY * (h - 2 * pad));

                    // Color per cluster
                    int cluster = (r.labels() != null && i < r.labels().length) ? r.labels()[i] : 0;
                    g2.setColor(palette(cluster));
                    int ra = 6;
                    g2.fillOval(px - ra, py - ra, 2 * ra, 2 * ra);

                    g2.setColor(Color.DARK_GRAY);
                    g2.setFont(getFont().deriveFont(Font.PLAIN, 10f));

                    String label = String.valueOf(i + 1);
                    if (r.representativeIndices() != null) {
                        for (int m : r.representativeIndices()) {
                            if (m == i) {
                                label = label + "*";
                                break;
                            }
                        }
                    }
                    g2.drawString(label, px + 6, py - 6);
                }
            } finally {
                g2.dispose();
            }
        }

        /**
         * Retorna un color associat a un identificador de clúster.
         *
         * @param c identificador del clúster
         * @return color assignat
         */
        private Color palette(int c) {
            // Paleta curta i repetible; suficient per a una demo.
            return switch (Math.floorMod(c, 10)) {
                case 0 -> new Color(31, 119, 180);
                case 1 -> new Color(255, 127, 14);
                case 2 -> new Color(44, 160, 44);
                case 3 -> new Color(214, 39, 40);
                case 4 -> new Color(148, 103, 189);
                case 5 -> new Color(140, 86, 75);
                case 6 -> new Color(227, 119, 194);
                case 7 -> new Color(127, 127, 127);
                case 8 -> new Color(188, 189, 34);
                default -> new Color(23, 190, 207);
            };
        }
    }
}
