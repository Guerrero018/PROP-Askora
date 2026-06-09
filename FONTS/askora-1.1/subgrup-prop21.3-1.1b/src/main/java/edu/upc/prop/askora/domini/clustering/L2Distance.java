package edu.upc.prop.askora.domini.clustering;

/**
 * Distància Euclidiana (L2) entre dos vectors de característiques.
 * <p>
 * Aquesta classe calcula l'arrel quadrada de la suma dels quadrats de les diferències
 * de cada component. Opcionalment, es pot normalitzar dividint pel nombre de dimensions
 * (usant {@code normalizeByDim}).
 * 
 * @author Iu Franquesa Tarte
 */
public class L2Distance implements Distance {
    private final boolean normalizeByDim;

    /**
     * Crea una instància que normalitza la distància pel nombre de dimensions.
     */
    public L2Distance() { this(true); }

    /**
     * Crea una instància amb l'opció de normalitzar per dimensió.
     *
     * @param normalizeByDim si és {@code true} la distància Euclidiana es divideix
     *                       entre la llargada del vector (mitjana per dimensió).
     *                       Si és {@code false} es retorna la distància sense normalitzar.
     */
    public L2Distance(boolean normalizeByDim) { this.normalizeByDim = normalizeByDim; }

    @Override
    public double d(double[] a, double[] b) {
        double s = 0.0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            s += diff * diff;
        }
        double result = Math.sqrt(s);
        return normalizeByDim ? result / a.length : result;
    }
}