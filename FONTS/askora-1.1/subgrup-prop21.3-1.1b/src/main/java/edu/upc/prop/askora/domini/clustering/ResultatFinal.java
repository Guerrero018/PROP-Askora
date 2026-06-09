package edu.upc.prop.askora.domini.clustering;

/**
 * Resultat final de l'execució d'un algorisme de clustering
 *
 * <p>
 * Conté una combinació de resultats de {@link ClusteringResult} i {@link MDSResult}, i altres paràmetres de l'execució
 * </p>
 */
public record ResultatFinal(String enquestaTitol, int nRespostes, int nVariables, int kFinal, int iteracions,
                            Double silhouette, int[] labels, int[] clusterSizes, Object[][] centers, int[] representativeIndices,
                            double[][] coords2D, double mdsStress, String mdsStressInterpretation) {

}
