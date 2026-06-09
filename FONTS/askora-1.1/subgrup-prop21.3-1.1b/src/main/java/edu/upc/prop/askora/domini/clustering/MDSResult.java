package edu.upc.prop.askora.domini.clustering;

/**
 * Resultat d'una projecció mitjançant MDS iteratiu.
 *
 * <p>
 * Conté les coordenades projectades en 2D, el valor del stress de Kruskal
 * i una interpretació qualitativa del mateix.
 * </p>
 *
 * @author Iker Jiménez Rejas
 */
public record MDSResult(double[][] coordinates, double stress, String stressInterpretation) {
}
