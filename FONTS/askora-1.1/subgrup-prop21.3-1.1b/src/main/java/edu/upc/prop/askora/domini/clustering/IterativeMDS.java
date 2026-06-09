package edu.upc.prop.askora.domini.clustering;

import java.util.Random;

/**
 *
 * Implementació senzilla de MDS iteratiu (tipus SMACOF) per projectar
 * punts reals a un espai bidimensional a partir d'una matriu de distàncies.
 *
 * <p>El resultat inclou el càlcul del stress de Kruskal (Stress-1) com a
 * mesura de qualitat de la projecció.
 * </p>
 *
 * @author Iker Jiménez Rejas
 */
public class IterativeMDS {
    /** Nombre màxim d'iteracions que farà l'algorisme */
    private static final int DEFAULT_ITERATIONS = 100;
    /** Taxa d'aprenentatge per defecte utilitzada per actualitzar les posicions a cada iteració */
    private static final double DEFAULT_LEARNING_RATE = 0.01;
    /** Llavor fixa per al generador de nombres aleatoris, per garantir resultats reproduïbles */
    private static final long RANDOM_SEED = 42L;

    /**
     * Executa MDS iteratiu i retorna les coordenades 2D projectades.
     *
     * @param distances matriu NxN de distàncies originals
     * @return resultat de MDS amb coordenades i stress
     */
    public MDSResult fit(double[][] distances) {
        return fit(distances, DEFAULT_ITERATIONS, DEFAULT_LEARNING_RATE);
    }

    /**
     * Executa MDS iteratiu amb paràmetres configurables.
     *
     * @param distances matriu NxN de distàncies originals
     * @param maxIterations nombre d'iteracions
     * @param learningRate taxa d'aprenentatge
     * @return resultat de MDS amb coordenades i stress
     */
    public MDSResult fit(double[][] distances,
                         int maxIterations,
                         double learningRate) {

        int n = distances.length;
        double[][] coords = initializeRandomCoords(n);

        // Iteracions de refinament
        for (int iter = 0; iter < maxIterations; iter++) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {

                    double dx = coords[i][0] - coords[j][0];
                    double dy = coords[i][1] - coords[j][1];
                    double dist2D = Math.sqrt(dx * dx + dy * dy);

                    if (dist2D == 0.0) continue;

                    double distOriginal = distances[i][j];
                    double error = dist2D - distOriginal;

                    double factor = learningRate * error / dist2D;

                    coords[i][0] -= factor * dx;
                    coords[i][1] -= factor * dy;
                    coords[j][0] += factor * dx;
                    coords[j][1] += factor * dy;
                }
            }
        }

        double stress = computeKruskalStress(distances, coords);
        String interpretation = interpretStress(stress);

        return new MDSResult(coords, stress, interpretation);
    }

    /**
     * <p>
     * Inicialitza aleatòriament les coordenades projectades en un espai 2D,
     * utilitzant valors dins l'interval [-1, 1].
     * </p>
     *
     * @param n nombre de punts a projectar
     * @return matriu Nx2 de coordenades inicials
     */
    private double[][] initializeRandomCoords(int n) {
        Random rnd = new Random(RANDOM_SEED);
        double[][] coords = new double[n][2];

        for (int i = 0; i < n; i++) {
            coords[i][0] = 2.0 * rnd.nextDouble() - 1.0;
            coords[i][1] = 2.0 * rnd.nextDouble() - 1.0;
        }
        return coords;
    }

    /**
     * Calcula el stress de Kruskal (Stress-1) per a una projecció 2D.
     *
     * <p>
     * El stress mesura la discrepància global entre les distàncies
     * projectades i les distàncies originals.
     * </p>
     *
     * @param originalDistances matriu NxN de distàncies originals
     * @param coords2D coordenades projectades en 2D
     * @return valor del stress de Kruskal
     */
    private double computeKruskalStress(double[][] originalDistances,
                                        double[][] coords2D) {

        int n = originalDistances.length;
        double numerator = 0.0;
        double denominator = 0.0;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                double dx = coords2D[i][0] - coords2D[j][0];
                double dy = coords2D[i][1] - coords2D[j][1];
                double dist2D = Math.sqrt(dx * dx + dy * dy);

                double distOriginal = originalDistances[i][j];

                double diff = dist2D - distOriginal;
                numerator += diff * diff;
                denominator += distOriginal * distOriginal;
            }
        }

        return Math.sqrt(numerator / denominator);
    }

    /**
     * Retorna una interpretació qualitativa del valor del stress,
     * segons criteris habituals en MDS.
     *
     * @param stress valor del stress de Kruskal
     * @return interpretació qualitativa del stress
     */
    private String interpretStress(double stress) {
        if (stress < 0.05) return "Excellent";
        if (stress < 0.10) return "Molt bona";
        if (stress < 0.20) return "Acceptable";
        return "Pobre";
    }
}
