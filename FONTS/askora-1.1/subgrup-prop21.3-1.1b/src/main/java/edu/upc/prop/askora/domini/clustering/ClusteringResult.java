package edu.upc.prop.askora.domini.clustering;

import java.util.Arrays;
import java.util.function.Function;

/**
 * Resultat genèric d'un algoritme de clustering.
 * Disseny perquè diferents models (k-medoids, k-means, etc.) puguin compartir-lo.
 *
 * <p>Camps clau:</p><ul>
 * <li>labels: assignació de cada fila al clúster [0..k-1]</li>
 * <li>k: nombre de clústers</li>
 * <li>iterations: nombre d'iteracions (si aplica)</li>
 * <li>score: mètrica agregada (per convenció, silhouette)</li>
 * <li>centers: representants de cada clúster com a files (p.ex., centroides o medoides). Pot ser null.</li>
 * <li>representativeIndices: índexs dels representants a X (p.ex., medoides), si aplica. Pot ser null.</li>
 * </ul>
 *
 * @author Iu Franquesa Tarte
 */
public class ClusteringResult {
    /** Assignació de cada element al seu clúster [0..k-1] */
    private final int[] labels;
    /** Nombre de clústers */
    private final int k;
    /** Nombre d'iteracions executades per l'algoritme */
    private final int iterations;
    /** Puntuació de qualitat del clustering (per convenció, silhouette) */
    private final double score;
    /** Centres dels clústers com a files (p.ex., centroides o medoides) */
    private final Object[][] centers;
    /** Índexs dels representants a les dades originals (p.ex., índexs de medoides) */
    private final int[] representativeIndices;
    /** Matriu de dades realment utilitzada (computada o no) */
    private final Object[][] processedData;

    /**
     * Constructor del resultat de clustering.
     * 
     * @param labels                assignació de cada element al seu clúster [0..k-1]
     * @param k                     nombre de clústers
     * @param iterations            nombre d'iteracions executades
     * @param score                 puntuació de qualitat (per convenció, silhouette)
     * @param centers               centres dels clústers (pot ser null)
     * @param representativeIndices índexs dels representants (pot ser null)
     * @param processedData         matriu de dades utilitzada (computada o no)
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    public ClusteringResult(int[] labels, int k, int iterations,
                            double score, Object[][] centers,
                            int[] representativeIndices,
                            Object[][] processedData) {
        // Validacions bàsiques
        if (labels == null) { throw new IllegalArgumentException("labels no pot ser null"); }
        if (k <= 0) { throw new IllegalArgumentException("k ha de ser positiu"); }
        if (iterations < 0) { throw new IllegalArgumentException("iterations no pot ser negatiu"); }
        // Validar consistencia entre labels y k
        if (labels.length > 0) {
            int maxLabel = Arrays.stream(labels).max().orElse(-1);
            int minLabel = Arrays.stream(labels).min().orElse(k);
            if (maxLabel >= k) { throw new IllegalArgumentException("Existeix una etiqueta >= k (" + maxLabel + " >= " + k + ")"); }
            if (minLabel < 0) { throw new IllegalArgumentException("Existeix una etiqueta negativa: " + minLabel); }
        }
        // Validar representativeIndices si està present
        if (representativeIndices != null && representativeIndices.length != k) { throw new IllegalArgumentException( "representativeIndices ha de tenir longitud k (" + k + "), té: " + representativeIndices.length); }
        // Validar centers si està present
        if (centers != null && centers.length != k) { throw new IllegalArgumentException("centers ha de tenir k files (" + k + "), té: " + centers.length); }

        this.labels = Arrays.copyOf(labels, labels.length);
        this.k = k;
        this.iterations = iterations;
        this.score = score;
        this.centers = centers != null ? deepCopyMatrix(centers) : null;
        this.representativeIndices = representativeIndices != null ? Arrays.copyOf(representativeIndices, representativeIndices.length) : null;
        this.processedData = processedData;
    }

    /**
     * Obté les etiquetes d'assignació de clúster.
     * 
     * @return còpia de l'array d'etiquetes de clúster [0..k-1]
     */
    public int[] getLabels() { return Arrays.copyOf(labels, labels.length); } // copia defensiva

    /**
     * Obté el nombre de clústers.
     * 
     * @return nombre de clústers k
     */
    public int getNumClusters() { return k; }

    /**
     * Obté el nombre d'iteracions executades per l'algoritme.
     * 
     * @return nombre d'iteracions
     */
    public int getIterations() { return iterations; }

    /**
     * Obté la puntuació de qualitat del clustering.
     * 
     * @return puntuació (per convenció, silhouette)
     */
    public double getScore() { return score; }

    /**
     * Obté els centres dels clústers.
     * 
     * @return còpia de la matriu de centres, o null si no hi ha centres
     */
    public Object[][] getCenters() { return centers != null ? deepCopyMatrix(centers) : null; }

    /**
     * Obté els índexs dels representants dels clústers.
     * 
     * @return còpia de l'array d'índexs representatius, o null si no n'hi ha
     */
    public int[] getRepresentativeIndices() { return representativeIndices != null ? Arrays.copyOf(representativeIndices, representativeIndices.length) : null; }

    /**
     * Obté el nombre d'elements de cada clúster.
     * 
     * @return array on l'índex i conté el nombre d'elements del clúster i
     */
    public int[] getClusterSizes() {
        int[] sizes = new int[k];
        for (int label : labels) {
            if (label >= 0 && label < k) {
                sizes[label]++;
            }
        }
        return sizes;
    }

    /**
     * Obté els índexs de les files assignades a un clúster específic.
     * 
     * @param clusterId l'ID del clúster. Ha de ser entre 0 i k-1.
     * @return array amb els índexs de les files en aquest clúster
     * @throws IllegalArgumentException si clusterId no està en el rang vàlid
     */
    public int[] getClusterMembers(int clusterId) {
        if (clusterId < 0 || clusterId >= k) { throw new IllegalArgumentException("clusterId ha d'estar entre [0, " + (k - 1) + "], rebut: " + clusterId); }

        // Contar membres
        int count = 0;
        for (int label : labels) {
            if (label == clusterId)
                count++;
        }

        // Recolectar indexos
        int[] members = new int[count];
        int idx = 0;
        for (int i = 0; i < labels.length; i++) {
            if (labels[i] == clusterId) {
                members[idx++] = i;
            }
        }
        return members;
    }

    /**
     * Calcula i retorna la puntuació silhouette per a aquest resultat de clustering.
     * 
     * <p>Aquest mètode de conveniència calcula la puntuació silhouette per al resultat
     * actual utilitzant les dades originals i les funcions de distància proporcionades.</p>
     * 
     * @param data matriu de dades originals heterogènies (n x p)
     * @param localDistances funcions de distància locals normalitzades per cada columna
     * @param globalDistance mètrica de distància global per combinar distàncies locals
     * @return puntuació silhouette per a aquest resultat de clustering
     */
    public double getSilhouette(Object[][] data, Function<Object[], Double>[] localDistances, Distance globalDistance) {
        return calculateSilhouette(data, this, localDistances, globalDistance);
    }

    /**
     * Retorna les dades realment utilitzades pel clustering
     * (després d'aplicar imputació, si escau).
     *
     * @return dades processades
     */
    public Object[][] getProcessedData() {
        return processedData;
    }

    /**
     * Verifica si el resultat té representants vàlids (medoides/centroides).
     * 
     * @return true si hi ha centres o índexs representatius
     */
    public boolean hasRepresentatives() { return centers != null || representativeIndices != null; }

    /**
     * Verifica si tots els clústers tenen almenys un element.
     * 
     * @return true si tots els clústers estan poblats
     */
    public boolean allClustersPopulated() {
        int[] sizes = getClusterSizes();
        for (int size : sizes) {
            if (size == 0)
                return false;
        }
        return true;
    }

    /**
     * Obté l'índex del medoid per a un clúster específic.
     * Només funciona si representativeIndices no és null.
     * 
     * @param clusterId l'ID del clúster
     * @return l'índex del medoid, o -1 si no hi ha medoids definits
     * @throws IllegalArgumentException si clusterId no està en el rang vàlid
     */
    public int getMedoidIndex(int clusterId) {
        if (representativeIndices == null) return -1;
        if (clusterId < 0 || clusterId >= k) { throw new IllegalArgumentException("clusterId ha d'estar entre [0, " + (k - 1) + "], rebut: " + clusterId); }
        return representativeIndices[clusterId];
    }

    /**
     * Còpia defensiva d'una matriu 2D.
     * 
     * @param matrix la matriu a copiar
     * @return còpia profunda de la matriu, o null si la matriu és null
     */
    private static Object[][] deepCopyMatrix(Object[][] matrix) {
        if (matrix == null)
            return null;
        Object[][] copy = new Object[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            if (matrix[i] != null) {
                copy[i] = Arrays.copyOf(matrix[i], matrix[i].length);
            }
        }
        return copy;
    }

    /**
     * Calcula la puntuació silhouette per al resultat del clustering.
     * 
     * <p>Aquest mètode és genèric i pot ser utilitzat per qualsevol algoritme de clustering
     * (K-means, K-medoids, etc.) que treballi amb dades heterogènies.</p>
     * 
     * @param data matriu de dades originals heterogènies (n x p)
     * @param result resultat del clustering amb labels d'assignació
     * @param localDistances funcions de distància locals normalitzades per cada columna
     * @param globalDistance mètrica de distància global per combinar distàncies locals
     * @return puntuació silhouette mitjana del clustering
     */
    private static double calculateSilhouette(Object[][] data, ClusteringResult result,  Function<Object[], Double>[] localDistances, Distance globalDistance) {
        if (data == null || result == null || localDistances == null || globalDistance == null) throw new IllegalArgumentException("Els paràmetres no poden ser null");
        
        int n = data.length;
        int p = data[0].length;
        double[] zeros = new double[p];

        // Funció de distància fila-fila
        java.util.function.BiFunction<Integer, Integer, Double> distFunc = (i, j) -> {
            double[] dlocal = new double[p];
            for (int col = 0; col < p; col++) {
                Object a = data[i][col];
                Object b = data[j][col];

                double d;
                if (a == null && b == null) {
                    d = 0.0;
                } else if (a == null ^ b == null) {
                    d = 1.0;
                } else {
                    d = localDistances[col].apply(new Object[]{a, b});
                    d = Math.max(0.0, Math.min(1.0, d));
                }
                dlocal[col] = d;
            }
            return globalDistance.d(dlocal, zeros);
        };

        int[] labels = result.getLabels();
        double totalSilhouette = 0.0;
        int validPoints = 0;
        
        for (int i = 0; i < n; i++) {
            int clusterI = labels[i];
            
            // Calcular a(i) - distància mitjana intra-clúster
            double aI = 0.0;
            int countIntra = 0;
            for (int j = 0; j < n; j++) {
                if (i != j && labels[j] == clusterI) {
                    aI += distFunc.apply(i, j);
                    countIntra++;
                }
            }
            if (countIntra > 0) aI /= countIntra;
            
            // Calcular b(i) - distància mitjana mínima inter-clúster
            double bI = Double.POSITIVE_INFINITY;
            for (int k = 0; k < result.getNumClusters(); k++) {
                if (k != clusterI) {
                    double avgDist = 0.0;
                    int countInter = 0;
                    for (int j = 0; j < n; j++) {
                        if (labels[j] == k) {
                            avgDist += distFunc.apply(i, j);
                            countInter++;
                        }
                    }
                    if (countInter > 0) {
                        avgDist /= countInter;
                        bI = Math.min(bI, avgDist);
                    }
                }
            }
            
            // Calcular silhouette per al punt i
            if (countIntra > 0 && bI != Double.POSITIVE_INFINITY) {
                double silhouette = (bI - aI) / Math.max(aI, bI);
                totalSilhouette += silhouette;
                validPoints++;
            }
        }
        
        return validPoints > 0 ? totalSilhouette / validPoints : 0.0;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ClusteringResult{");
        sb.append("k=").append(k);
        sb.append(", iterations=").append(iterations);
        sb.append(", score=").append(Double.isNaN(score) ? "N/A" : String.format("%.4f", score));

        // Informació sobre la mida dels clusters
        int[] sizes = getClusterSizes();
        sb.append(", clusterSizes=").append(Arrays.toString(sizes));

        // Informació sobre representants
        if (representativeIndices != null) {
            sb.append(", medoids=").append(Arrays.toString(representativeIndices));
        }

        if (centers != null) {
            sb.append(", hasCenters=true");
        }

        // Informació sobre població de clusters
        sb.append(", allPopulated=").append(allClustersPopulated());

        // Mostrar algunes etiquetes si no són masses
        if (labels.length <= 20) {
            sb.append(", labels=").append(Arrays.toString(labels));
        } else {
            sb.append(", labels=[").append(labels[0]).append(",...,").append(labels[labels.length - 1]).append("] (").append(labels.length).append(" total)");
        }

        sb.append('}');
        return sb.toString();
    }
}