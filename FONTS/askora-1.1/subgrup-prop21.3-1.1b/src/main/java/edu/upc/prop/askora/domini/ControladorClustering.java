package edu.upc.prop.askora.domini;

import edu.upc.prop.askora.domini.clustering.*;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

import java.util.function.Function;


/**
 * Controlador per configurar i executar el clustering sobre les respostes d'una enquesta.
 *
 * <p>Responsabilitats principals:
 * <ul>
 *   <li>Demanar els paràmetres de clustering (algorisme, distància, inicialització, k).</li>
 *   <li>Invocar el model de clustering (K-Means o K-Medoids) sobre les respostes.</li>
 *   <li>Retornar una col·lecció de resultats que inclouen:
 *      <ul>
 *          <li>Etiqueta de clúster per a cada resposta (labels).</li>
 *          <li>Nombre d'iteracions realitzades.</li>
 *          <li>Puntuació de qualitat (silhouette).</li>
 *          <li>Centroide de cada clúster (K-Means).</li>
 *          <li>Índex de medoid/representant per clúster (K-Medoids).</li>
 *          <li>Coordenades en un pla 2D de cada resposta</li>
 *      </ul>
 *   </li>
 * </ul>
 *
 * <p>NOTA: Aquest controlador no modifica enquestes ni usuaris; només llegeix
 * enquestes i respostes i construeix un model de clustering temporal.</p>
 *
 * @author Iker Jiménez Rejas
 */
public class ControladorClustering {

    /**
     * Instancia el controlador de clustering
     */
    public ControladorClustering() { }

    /**
     * Flux complet de clustering:
     * <ol>
     *     <li>Configurar algorisme, distància, inicialització i k.</li>
     *     <li>Obtenir les dades necessàries de l'enquesta.</li>
     *     <li>Executar el model.</li>
     *     <li>Preparar els resultats per ser mostrats</li>
     * </ol>
     *
     * @param e Enquesta sobre la qual s'executa l'algorisme
     * @param k Nombre de clústers desitjats (pot ser null si és automàtic)
     * @param a Algorisme a utilitzar (K-Means / K-Medoids)
     * @param d Mètrica de distància (Euclidiana / Manhattan)
     * @param i Mètode d'inicialització.
     * @param t Estratègia de tractament de valors nuls.
     * @return Objecte {@link ResultatFinal} amb l'assignació de clústers i mètriques de qualitat.
     */
    public ResultatFinal executarClusteringEnquesta(Enquesta e, Integer k,
                                                    EnumAlgorisme a, EnumDistancia d, EnumInicialitzacio i, EnumTractNulls t) {

        Object[][] data = e.getMatriuRespostes();
        Function<Object[], Double>[] localDistances = e.getFuncionsDistLocal();
        int[] tipusColumnes = e.getTipusPreguntes();

        int n = data.length;
        int p = (n > 0 ? data[0].length : 0);

        Distance distance = switch (d) {
            case L1 -> new L1Distance();
            case L2 -> new L2Distance();
        };

        Initialization initialization = switch (i) {
            case RANDOM -> new RandomInitialization();
            case KMEANSPLUSPLUS -> new KMeansPlusPlusInitialization();
        };

        boolean imputeNullsForNumeric = (t == EnumTractNulls.MITJANA);

        // Construir model adequat
        ClusterModel model = switch (a) {
            case KMEANS -> new KMeansModel(tipusColumnes, distance, initialization);
            case KMEDOIDS -> new KMedoidsModel(distance, initialization);
        };

        // Executar el clustering
        ClusteringResult result = model.fit(data, k, localDistances, imputeNullsForNumeric);


        // Calcular silhouette
        double silhouette;
        try {
            silhouette = result.getSilhouette(data, localDistances, distance);
        } catch (IllegalArgumentException ex) {
            silhouette = Double.NaN;
        }

        // Visualització 2D
        Object[][] dataPerMDS = result.getProcessedData();
        double[][] distanceMatrix = construirMatriuDistancies(dataPerMDS, distance, localDistances);

        IterativeMDS mds = new IterativeMDS();
        MDSResult mdsResult = mds.fit(distanceMatrix);

        return new ResultatFinal(e.getTitol(), n, p, result.getNumClusters(), result.getIterations(), silhouette,
                result.getLabels(), result.getClusterSizes(), result.getCenters(), result.getRepresentativeIndices(),
                mdsResult.coordinates(), mdsResult.stress(), mdsResult.stressInterpretation());
    }

    /**
     * Construeix la matriu de distàncies entre totes les respostes.
     *
     * <p>La distància entre dues respostes es calcula aplicant primer les funcions
     * de distància locals per columna i, posteriorment, una distància global
     * sobre el vector resultant. El tractament dels valors {@code null} és
     * coherent amb el del clustering.</p>
     *
     * @param data dades utilitzades per al càlcul de distàncies.
     * @param distance distància global aplicada sobre les distàncies locals.
     * @param localDistances funcions de distància locals per a cada columna.
     * @return matriu de distàncies entre respostes.
     */
    private double[][] construirMatriuDistancies(Object[][] data,
                                                 Distance distance,
                                                 Function<Object[], Double>[] localDistances) {

        int n = data.length;
        int p = data[0].length;

        double[][] distances = new double[n][n];
        double[] zeros = new double[p]; // vector de referència per la distància global

        for (int i = 0; i < n; i++) {
            distances[i][i] = 0.0;

            for (int j = i + 1; j < n; j++) {

                double[] localVector = new double[p];

                for (int col = 0; col < p; col++) {
                    Object a = data[i][col];
                    Object b = data[j][col];

                    double d;
                    if (a == null && b == null) {
                        d = 0.0;
                    } else if (a == null || b == null) {
                        d = 1.0;
                    } else {
                        d = localDistances[col].apply(new Object[]{a, b});
                        // seguretat: forcem interval [0,1]
                        d = Math.max(0.0, Math.min(1.0, d));
                    }

                    localVector[col] = d;
                }

                double dist = distance.d(localVector, zeros);
                distances[i][j] = dist;
                distances[j][i] = dist;
            }
        }

        return distances;
    }
}

