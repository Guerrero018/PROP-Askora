package edu.upc.prop.askora.domini.clustering;

import java.util.Random;
import java.util.function.Function;
import java.util.Arrays;
import edu.upc.prop.askora.domini.enquesta.Enquesta;

/**
 * Implementació de K-Means per a dades heterogènies (Object[][]).
 *
 * <p>Aquesta implementació adapta l'algoritme K-Means per treballar amb dades
 * heterogènies, utilitzant distàncies locals per columna (normalitzades en [0,1])
 * i una mètrica global (com Euclidiana o L1) per combinar-les.</p>
 *
 * <p>Funcionalitats principals:</p>
 * <ul>
 *     <li>Inicialització configurable mitjançant una estratègia definida externament</li>
 *     <li>Assignació de punts al centroide més proper</li>
 *     <li>Recàlcul dels centroides segons el tipus de variable de cada columna</li>
 *     <li>Comprovació de convergència basada en el moviment total dels centroides</li>
 * </ul>
 *
 * @author Iker Jiménez Rejas
 */

public class KMeansModel implements ClusterModel {

    /** Mètrica de distància global utilitzada per l'algoritme de clustering */
    private final Distance distance;

    /** Estratègia d'inicialització utilitzada per l'algoritme de clustering */
    private final Initialization initialization;

    private final int[] tipusColumnes;

    /**
     * Constructor de KMeansModel.
     *
     * @param tipusColumnes array amb els tipus de cadascuna de les preguntes
     * @param distance mètrica de distància global a utilitzar
     * @param initializationStrategy estratègia d'inicialització a utilitzar
     * @throws IllegalArgumentException si {@code distance} o {@code initializationStrategy} són null
     */
    public KMeansModel(int[] tipusColumnes, Distance distance, Initialization initializationStrategy) {
        this.distance = distance;
        this.tipusColumnes = tipusColumnes;
        this.initialization = initializationStrategy;
    }

    /**
     * Entrena el model K-Means sobre dades heterogènies.
     *
     * <p>Combina distàncies locals per columna (segons {@code localDistances})
     * amb una mètrica global per determinar la similitud entre respostes.</p>
     * 
     * <p>Si el paràmetre {@code k} és {@code null}, el mètode utilitza automàticament
     * l'algoritme Elbow Method per determinar el nombre òptim de clústers. Aquest procés
     * analitza la reducció de l'SSE (suma d'errors quadràtics) per diferents valors de K
     * i selecciona el punt de "colze" com a K òptima.</p>
     *
     * @param data matriu de dades heterogènies (n x p) on cada fila és un conjunt de respostes
     * @param k nombre de clústers desitjats (si {@code null}, es determina automàticament)
     * @param localDistances vector de funcions de distància locals normalitzades per cada columna
     * @param imputeNullsForNumeric si és {@code true}, s'imputen els valors nuls en columnes
     *                              numèriques amb la mitjana; si és {@code false}, s'utilitza
     *                              distància màxima
     * @return resultat del clustering amb etiquetes i centroides
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    @Override
    public ClusteringResult fit(Object[][] data, Integer k,
                                Function<Object[], Double>[] localDistances,
                                boolean imputeNullsForNumeric) {
        validateInputs(data, k, localDistances);

        // Aplicar imputació si es demana
        Object[][] processedData = data;
        if (imputeNullsForNumeric) {
            processedData = imputeNullsWithMeanAutoDetect(data);
        }

        // Si k null, calcular-la amb Elbow Method
        if (k == null) {
            int optimalK = chooseKByElbow(processedData, localDistances);
            k = Integer.valueOf(optimalK);
        }

        return kmeans(processedData, k.intValue(), localDistances, this.distance);
    }

    /**
     * Obté la mètrica de distància global utilitzada pel model.
     *
     * @return la mètrica de distància configurada
     */
    @Override
    public Distance getDistance() {
        return distance;
    }

    /**
     * Obté l'estratègia d'inicialització utilitzada pel model.
     *
     * @return l'estratègia d'inicialització configurada
     */
    @Override
    public Initialization getInitialization() {
        return initialization;
    }

    /**
     * Implementació principal de l'algorisme K-Means per a dades heterogènies.
     *
     * <p>El procés inclou:
     * <ol>
     *     <li>Inicialització dels centroides amb una estratègia donada</li>
     *     <li>Assignació de punts al centroide més proper</li>
     *     <li>Recàlcul dels centroides segons el tipus de cada columna</li>
     *     <li>Comprovació de convergència</li>
     * </ol>
     *
     * @param data matriu de dades heterogènies (n x p)
     * @param k nombre de clústers
     * @param localDistances funcions de distàncies locals per columna
     * @param globalDistance mètrica global per combinar distàncies locals
     * @return resultat del clustering amb assignacions i centroides finals
     */
    private ClusteringResult kmeans(
            Object[][] data,
            int k,
            Function<Object[], Double>[] localDistances,
            Distance globalDistance) {

        // PARÀMETRES BÀSICS
        final int n = data.length;  // nombre de files (punts)
        final int p = data[0].length;   // nombre de columnes (preguntes)
        final double[] zeros = new double[p];   // vector zero per a la mètrica global
        final long SEED = 42L;  // seed fixa per a resultats reproduïbles
        final Random random = new Random(SEED);

        // FUNCIÓ DE DISTÀNCIA ENTRE FILES
        java.util.function.BiFunction<Integer, Integer, Double> distanceFunction = (i, j) -> {
            double[] localVector = new double[p];

            for (int col = 0; col < p; col++) {
                Object a = data[i][col];
                Object b = data[j][col];
                double d;

                // Tractament de valors nuls
                if (a == null && b == null) d = 0.0;
                else if (a == null ^ b == null) d = 1.0;
                else d = Math.max(0.0, Math.min(1.0, localDistances[col].apply(new Object[]{a, b})));

                localVector[col] = d;
            }

            return globalDistance.d(localVector, zeros);
        };

        // INICIALITZACIÓ DELS CENTROIDES
        int[] initialIndices = initialization.initialize(n, k, distanceFunction, random);
        Object[][] centroids = new Object[k][p];

        for (int cluster = 0; cluster < k; cluster++) {
            centroids[cluster] = Arrays.copyOf(data[initialIndices[cluster]], p);
        }

        // ITERACIÓ I CONVERGÈNCIA
        final int MAX_ITERATIONS = 100;
        final double TOLERANCE = 1e-6;
        int[] labels = new int[n];
        int iteration = 0;

        for (iteration = 0; iteration < MAX_ITERATIONS; iteration++) {

            // Assignar cada punt al centroide més proper
            for (int i = 0; i < n; i++) {
                double bestDist = Double.POSITIVE_INFINITY;
                int bestCluster = 0;

                // Buscar el centroide més proper
                for (int c = 0; c < k; c++) {
                    double[] localVector = new double[p];

                    for (int col = 0; col < p; col++) {
                        Object a = data[i][col];
                        Object b = centroids[c][col];
                        double d;
                        if (a == null && b == null) d = 0.0;
                        else if (a == null ^ b == null) d = 1.0;
                        else d = Math.max(0.0, Math.min(1.0, localDistances[col].apply(new Object[]{a, b})));
                        localVector[col] = d;
                    }

                    double dist = globalDistance.d(localVector, zeros);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestCluster = c;
                    }
                }

                labels[i] = bestCluster;
            }

            // Recalcular els nous centroides
            Object[][] newCentroids = new Object[k][p];

            for (int cluster = 0; cluster < k; cluster++) {
                // Comptar quants punts té el cluster
                int count = 0;
                for (int i = 0; i < n; i++) {
                    if (labels[i] == cluster) count++;
                }

                // Si el clúster està buit, mantenim el centroide anterior
                if (count == 0) {
                    newCentroids[cluster] = Arrays.copyOf(centroids[cluster], p);
                    continue;
                }

                // Recollim els membres d'aquest clúster
                Object[][] members = new Object[count][p];
                for (int i = 0, idx = 0; i < n; i++) {
                    if (labels[i] == cluster) members[idx++] = data[i];
                }

                // Calcular el valor representatiu per a cada columna
                for (int col = 0; col < p; col++) {
                    Object representative = computeColumnRepresentative(members, col, tipusColumnes[col]);
                    newCentroids[cluster][col] = representative;
                }
            }

            // Comprovar la convergència
            // Calculem la suma total de canvis entre els centroides antics i els nous
            double totalChange = 0.0;
            for (int c = 0; c < k; c++) {
                double[] localVector = new double[p];
                for (int col = 0; col < p; col++) {
                    Object a = centroids[c][col];
                    Object b = newCentroids[c][col];
                    double d;
                    if (a == null && b == null) d = 0.0;
                    else if (a == null ^ b == null) d = 1.0;
                    else d = Math.max(0.0, Math.min(1.0, localDistances[col].apply(new Object[]{a, b})));
                    localVector[col] = d;
                }
                totalChange += globalDistance.d(localVector, zeros);
            }

            // Si el canvi total és petit, hem arribat a la convergència
            if (totalChange < TOLERANCE) {
                centroids = newCentroids;
                break;
            }

            // Actualitzar els centroides per a la següent iteració
            centroids = newCentroids;
        }

        // RESULTAT FINAL
        return new ClusteringResult(
                labels,         // assignacions fila -> clúster
                k,              // nombre de clústers
                iteration + 1,  // iteracions realitzades
                Double.NaN,     // mètrica de qualitat (no calculada aquí)
                centroids,      // centroides finals
                null,           // sense representants específics
                data            // dades utilitzades
        );
    }

    /**
     * Escull la millor K segons el mètode Elbow clàssic per al model K-Means.
     * 
     * <p>Aquest mètode implementa l'algoritme Elbow Method que determina automàticament
     * el nombre òptim de clústers analitzant la reducció de la suma d'errors quadràtics (SSE)
     * conforme augmenta el nombre de clústers.</p>
     * 
     * @param data matriu de dades heterogènies (n x p) sobre la qual determinar K
     * @param localDistances funcions de distància locals normalitzades per cada columna
     * @return nombre òptim de clústers segons el criteri Elbow
     */
    private int chooseKByElbow(Object[][] data, Function<Object[], Double>[] localDistances) {
        final int n = data.length;
        if (n <= 1) return 1;

        int maxK = Math.max(2, (int) Math.ceil(Math.sqrt(n))); // límit adaptatiu basat en l'arrel quadrada de n (arbitrari)
        double[] sses = new double[maxK + 1]; // indexem per k

        for (int k = 1; k <= maxK; k++) {
            ClusteringResult r = kmeans(data, k, localDistances, this.distance);
            // calcular SSE: suma de quadrats de la distància entre punt i centroide
            double sse = 0.0;
            Object[][] centers = r.getCenters();
            int[] labels = r.getLabels();
            final int p = data[0].length;
            double[] zeros = new double[p];

            for (int i = 0; i < data.length; i++) {
                int c = labels[i];
                // Construir vector local entre data[i] i center[c]
                double[] localVector = new double[p];
                for (int col = 0; col < p; col++) {
                    Object a = data[i][col];
                    Object b = centers[c][col];
                    double d;
                    if (a == null && b == null) d = 0.0;
                    else if (a == null ^ b == null) d = 1.0;
                    else d = Math.max(0.0, Math.min(1.0, localDistances[col].apply(new Object[]{a, b})));
                    localVector[col] = d;
                }
                double dist = this.distance.d(localVector, zeros);
                sse += dist * dist;
            }
            sses[k] = sse;
        }

        // Punts extrems per la línia
        double x1 = 1.0, y1 = sses[1];
        double x2 = maxK, y2 = sses[maxK];

        // Si la sèrie és monotonament plana, retornem 1 per defecte
        if (Double.compare(y1, y2) == 0) return 1;

        double maxDistance = -1.0;
        int bestK = 1;

        // Calculem distància perpendicular per cada k
        for (int k = 1; k <= maxK; k++) {
            double x0 = k;
            double y0 = sses[k];
            // Distància punt-recta: |(y2 - y1)*x0 - (x2 - x1)*y0 + x2*y1 - y2*x1| / sqrt(...)
            double num = Math.abs((y2 - y1) * x0 - (x2 - x1) * y0 + x2 * y1 - y2 * x1);
            double den = Math.sqrt((y2 - y1) * (y2 - y1) + (x2 - x1) * (x2 - x1));
            double dist = den == 0.0 ? 0.0 : num / den;
            if (dist > maxDistance) {
                maxDistance = dist;
                bestK = k;
            }
        }

        // assegurar rang valid
        if (bestK < 1) bestK = 1;
        if (bestK > n) bestK = n;

        return bestK;
    }

    /**
     * Calcula el valor representatiu (component del centroide) per a una columna
     * donada d'un clúster, segons la seva tipologia.
     *
     * @param members files del clúster (submatriu de respostes)
     * @param col índex de la columna
     * @param type tipus de variable:
     *             1 = numèrica,
     *             2 = única (qualitativa única),
     *             3 = múltiple (qualitativa múltiple),
     *             4 = oberta (format lliure)
     * @return Object representatiu del centroide per a aquesta columna
     */
    private static Object computeColumnRepresentative(Object[][] members, int col, int type) {
        if (members == null || members.length == 0) return null;

        switch (type) {

            // Tipus 1: Variable numèrica -> mitjana aritmètica
            case 1: {
                double sum = 0.0;
                int count = 0;
                for (Object[] row : members) {
                    Object v = row[col];
                    if (v instanceof Number) {
                        sum += ((Number) v).doubleValue();
                        count++;
                    }
                }
                return count > 0 ? sum / count : null;
            }

            // Tipus 2: Variable qualitativa amb 1 valor possible -> moda
            case 2: {
                java.util.Map<String, Integer> freq = new java.util.HashMap<>();
                for (Object[] row : members) {
                    Object v = row[col];
                    if (v != null) {
                        String s = v.toString().trim();
                        if (!s.isEmpty()) {
                            freq.put(s, freq.getOrDefault(s, 0) + 1);
                        }
                    }
                }
                return freq.entrySet().stream()
                        .max(java.util.Map.Entry.comparingByValue())
                        .map(java.util.Map.Entry::getKey)
                        .orElse(null);
            }

            // Tipus 3: Variable qualitativa amb més d’un valor possible
            case 3: {
                java.util.Map<String, Integer> freq = new java.util.HashMap<>();

                for (Object[] row : members) {
                    Object v = row[col];
                    if (v instanceof java.util.List<?>) {
                        for (Object item : (java.util.List<?>) v) {
                            if (item != null) {
                                String s = item.toString().trim();
                                if (!s.isEmpty()) {
                                    freq.put(s, freq.getOrDefault(s, 0) + 1);
                                }
                            }
                        }
                    }
                }

                // Triem el valor més freqüent
                String mostFrequent = freq.entrySet().stream()
                        .max(java.util.Map.Entry.comparingByValue())
                        .map(java.util.Map.Entry::getKey)
                        .orElse(null);

                // Retornem com a llista per mantenir coherència de tipus
                java.util.Vector<String> result = new java.util.Vector<>();
                if (mostFrequent != null) result.add(mostFrequent);

                return result;
            }

            // Tipus 4: Variable string en format lliure (oberta)
            case 4: {
                java.util.Map<String, Integer> freq = new java.util.HashMap<>();

                for (Object[] row : members) {
                    Object v = row[col];
                    if (v != null) {
                        // Extreiem paraules del text (simplificació: separació per espais)
                        String[] words = v.toString().toLowerCase().split("\\s+");
                        for (String w : words) {
                            // Només considerem paraules amb significat (mínim 4 caràcters)
                            if (w.length() > 3) {
                                freq.put(w, freq.getOrDefault(w, 0) + 1);
                            }
                        }
                    }
                }

                // Retornem la paraula semànticament més freqüent
                return freq.entrySet().stream()
                        .max(java.util.Map.Entry.comparingByValue())
                        .map(java.util.Map.Entry::getKey)
                        .orElse(null);
            }

            // Cas per defecte
            default:
                throw new IllegalArgumentException("Tipus de columna desconegut: " + type);
        }
    }

    /**
     * Imputa els valors nuls de les columnes numèriques amb la mitjana dels valors no nuls,
     * utilitzant detecció automàtica de columnes numèriques.
     *
     * <p>Aquest mètode crea una còpia de les dades originals i substitueix els valors
     * nuls en les columnes que contenen almenys un valor numèric (instanceof Number)
     * per la mitjana aritmètica dels valors no nuls de la mateixa columna.</p>
     *
     * @param data matriu de dades heterogènies original
     * @return nova matriu amb els valors nuls imputats en columnes numèriques
     */
    private static Object[][] imputeNullsWithMeanAutoDetect(Object[][] data) {
        if (data == null || data.length == 0) return data;
        
        final int n = data.length;
        final int p = data[0].length;
        
        // Crear còpia de les dades
        Object[][] imputedData = new Object[n][p];
        for (int i = 0; i < n; i++) {
            imputedData[i] = Arrays.copyOf(data[i], p);
        }
        
        // Detectar i processar cada columna numèrica
        for (int col = 0; col < p; col++) {
            // Detectar si la columna és numèrica
            boolean isNumericColumn = false;
            for (int row = 0; row < n && !isNumericColumn; row++) {
                if (data[row][col] instanceof Number) {
                    isNumericColumn = true;
                }
            }
            
            if (isNumericColumn) {
                // Calcular la mitjana dels valors no nuls
                double sum = 0.0;
                int count = 0;
                
                for (int row = 0; row < n; row++) {
                    Object value = data[row][col];
                    if (value instanceof Number) {
                        sum += ((Number) value).doubleValue();
                        count++;
                    }
                }
                
                // Si hi ha almenys un valor no nul, imputar
                if (count > 0) {
                    double mean = sum / count;
                    
                    for (int row = 0; row < n; row++) {
                        if (data[row][col] == null) {
                            imputedData[row][col] = mean;
                        }
                    }
                }
            }
        }
        
        return imputedData;
    }

    /**
     * Valida els paràmetres d'entrada per a dades heterogènies.
     *
     * @param data matriu de dades heterogènies
     * @param k nombre de clústers
     * @param localDistances funcions de distància locals per columna
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    private static void validateInputs(Object[][] data, Integer k,
                                       Function<Object[], Double>[] localDistances) {
        if (data == null || data.length == 0) { throw new IllegalArgumentException("La matriu de dades no pot estar buida"); }
        if (k != null) {
            if (k <= 0) { throw new IllegalArgumentException("El nombre de clústers ha de ser positiu"); }
            if (k > data.length) { throw new IllegalArgumentException("El nombre de clústers no pot excedir el nombre de respostes"); }
        }
        // Verificar que totes les files tinguin la mateixa longitud
        int numColumns = data[0].length;
        for (int i = 1; i < data.length; i++) {
            if (data[i].length != numColumns) {
                throw new IllegalArgumentException("Totes les files han de tenir la mateixa longitud");
            }
        }
        // Verificar localDistances
        if (localDistances == null || localDistances.length != numColumns) {
            throw new IllegalArgumentException(
                    "localDistances ha de tenir la mateixa longitud que el nombre de columnes"
            );
        }
    }
}