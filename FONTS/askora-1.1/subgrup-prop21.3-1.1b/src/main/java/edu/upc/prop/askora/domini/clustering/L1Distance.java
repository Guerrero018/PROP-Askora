package edu.upc.prop.askora.domini.clustering;

/**
 * Distància Manhattan (L1) entre dos vectors de característiques.
 * <p>
 * Calcula la suma de les diferències absolutes per cada component. Opcionalment,
 * es pot normalitzar dividint pel nombre de dimensions (usant {@code normalizeByDim}).
 * 
 * @author Iu Franquesa Tarte
 */
public class L1Distance implements Distance {
    private final boolean normalizeByDim;

    /**
     * Crea una instància que normalitza la distància pel nombre de dimensions.
     */
    public L1Distance() { this(true); }

    /**
     * Crea una instància amb l'opció de normalitzar per dimensió.
     *
     * @param normalizeByDim si és {@code true} la suma de les diferències absolutes
     *                       es divideix entre la llargada del vector (mitjana per
     *                       dimensió). Si és {@code false} es retorna la suma bruta.
     */
    public L1Distance(boolean normalizeByDim) { this.normalizeByDim = normalizeByDim; }

    @Override
    public double d(double[] a, double[] b) {
        double s = 0.0;
        for (int i = 0; i < a.length; i++) s += Math.abs(a[i] - b[i]);
        return normalizeByDim ? s / a.length : s;
    }
}