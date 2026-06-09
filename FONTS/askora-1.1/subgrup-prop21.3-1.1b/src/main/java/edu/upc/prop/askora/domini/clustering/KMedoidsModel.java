package edu.upc.prop.askora.domini.clustering;

import java.util.Arrays;
import java.util.Random;
import java.util.function.Function;

/**
 * Implementació de K-Medoids (PAM) per a dades heterogènies (Object[][]).
 * 
 * <p>Aquesta implementació utilitza l'algoritme Partitioning Around Medoids (PAM) adaptat per treballar amb dades heterogènies mitjançant la combinació de:</p>
 * <ul>
 * <li>localDistances[j]: distància local NORMALITZADA en [0,1] per a la columna j</li>
 * </ul>
 * 
 * <p>Funcionalitats principals:</p>
 * <ul>
 * <li>Inicialització configurable amb diferents estratègies</li>
 * <li>Assignació al medoid més proper</li>
 * <li>Actualització de medoids per mínim cost intra-clúster</li>
 * <li>Estructura de resultat (ClusteringResult amb labels, representativeIndices com medoids, etc.)</li>
 * </ul>
 * 
 * @author Iu Franquesa Tarte
 */
public class KMedoidsModel implements ClusterModel {

    /** Mètrica de distància global utilitzada per l'algoritme de clustering */
    private final Distance distance;
    
    /** Estratègia d'inicialització utilitzada per l'algoritme de clustering */
    private final Initialization initialization;

    /**
     * Constructor de KMedoidsModel.
     * 
     * @param distance mètrica de distància global a utilitzar
     * @param initializationStrategy estratègia d'inicialització a utilitzar
     * @throws IllegalArgumentException si distance o initialization són null
     */
    public KMedoidsModel(Distance distance, Initialization initializationStrategy) { 
        if (distance == null) { throw new IllegalArgumentException("La distància no pot ser null"); }
        if (initializationStrategy == null) { throw new IllegalArgumentException("L'estratègia d'inicialització no pot ser null"); }
        this.distance = distance;
        this.initialization = initializationStrategy;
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
     * Entrena el model K-Medoids sobre dades heterogènies amb selecció automàtica de K.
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
     * @return resultat del clustering amb etiquetes i medoids
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    @Override
    public ClusteringResult fit(Object[][] data, Integer k,
                                Function<Object[], Double>[] localDistances,
                                boolean imputeNullsForNumeric) {
        validateInputParameters(data, k, localDistances, this.distance);
        
        // Aplicar imputació si es demana
        Object[][] processedData = data;
        if (imputeNullsForNumeric) {
            processedData = imputeNullsWithMeanAutoDetect(data);
        }
        
        // Si k és null, calcular-lo amb Elbow Method
        if (k == null) {
            int optimalK = chooseKByElbow(processedData, localDistances);
            k = Integer.valueOf(optimalK);
        }
        
        return kmedoids(processedData, k.intValue(), localDistances, this.distance);
    }

    /**
     * Versió de conveniència que retorna els clústers com Object[][], on cada fila del resultat és un clúster amb les files originals assignades.
     *
     * @param responses matriu de respostes (n x p), heterogènia per columnes
     * @param k nombre de clústers
     * @param localDistances vector de funcions de distància locals normalitzades per cada columna
     * @param globalDistance mètrica global (L1, Euclidiana, ...) sobre el vector de distàncies locals
     * @return matriu de clústers on cada fila conté les respostes assignades a aquest clúster
     */
    public Object[][] getClusters(Object[][] responses, int k, Function<Object[], Double>[] localDistances, Distance globalDistance) {

        ClusteringResult result = kmedoids(responses, k, localDistances, globalDistance);

        Object[][] clusters = new Object[k][];
        int[] counts = new int[k];
        for (int label : result.getLabels())
            counts[label]++;

        for (int c = 0; c < k; c++)
            clusters[c] = new Object[counts[c]];
        Arrays.fill(counts, 0);

        for (int i = 0; i < responses.length; i++) {
            int c = result.getLabels()[i];
            clusters[c][counts[c]++] = responses[i];
        }
        return clusters;
    }

    /**
     * Versió "response" que retorna ClusteringResult amb labels, medoids, etc.
     *
     * @param responses matriu de respostes (n x p), heterogènia per columnes
     * @param k nombre de clústers
     * @param localDistances vector de funcions de distància locals normalitzades per cada columna
     * @param globalDistance mètrica global (L1, Euclidiana, ...) sobre el vector de distàncies locals
     * @return resultat del clustering amb assignacions i informació dels medoids
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    public ClusteringResult kmedoids(Object[][] responses, int k, Function<Object[], Double>[] localDistances, Distance globalDistance) {

        validateInputParameters(responses, k, localDistances, globalDistance);

        final int n = responses.length;
        final int p = responses[0].length;
        final double[] zeros = new double[p]; // vector zero per a la mètrica global
        final int MAX_ITERATIONS = 100;
        final long SEED = 42L;
        final Random random = new Random(SEED);

        // Distància fila-fila basada en distàncies locals + mètrica global
        java.util.function.BiFunction<Integer, Integer, Double> distanceFunction = (i, j) -> {
            double[] localDistanceVector = new double[p];
            for (int column = 0; column < p; column++) {
                Object valueA = responses[i][column];
                Object valueB = responses[j][column];
                
                // Tractament de Nulls
                double localDistance;
                if (valueA == null && valueB == null) {
                    localDistance = 0.0;
                } else if (valueA == null ^ valueB == null) {
                    localDistance = 1.0; // penalització màxima si un és null i l'altre no
                } else {
                    // Crida a la distància local externa (retorna [0,1])
                    localDistance = localDistances[column].apply(new Object[] { valueA, valueB });
                    if (localDistance < 0)
                        localDistance = 0;
                    else if (localDistance > 1)
                        localDistance = 1;
                }
                localDistanceVector[column] = localDistance;
            }
            // Norma global sobre el vector de distàncies locals (vs. zero)
            return globalDistance.d(localDistanceVector, zeros);
        };

        // Inicialització amb l'estratègia configurada
        int[] medoids = this.initialization.initialize(n, k, distanceFunction, random);
        
        // Consolidar medoids idèntics
        consolidateIdenticalMedoids(medoids, k, distanceFunction, n);

        // Bucle PAM
        int[] labels = new int[n];
        assignPointsToMedoids(n, k, distanceFunction, medoids, labels);

        double previousCost = calculateTotalCost(n, distanceFunction, medoids, labels);
        int iteration;
        for (iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            boolean changed = updateMedoids(n, k, distanceFunction, medoids, labels);
            assignPointsToMedoids(n, k, distanceFunction, medoids, labels);
            double newCost = calculateTotalCost(n, distanceFunction, medoids, labels);
            if (!changed || Math.abs(previousCost - newCost) < 1e-12) {
                previousCost = newCost;
                break;
            }
            previousCost = newCost;
        }

        // Construcció del resultat
        return new ClusteringResult(
                labels,             // assignació fila->clúster
                k,                  // nombre de clústers
                iteration + 1,      // iteracions realitzades
                Double.NaN,         // mètrica global (no calculada aquí)
                null,               // representants (null per dades mixtes)
                medoids,            // índexs dels medoids
                responses           // dades utilitzades
        );
    }

    // =========================================================================================
    // Helpers
    // =========================================================================================

    /**
     * Valida els paràmetres d'entrada per a l'algoritme K-Medoids.
     * 
     * @param data matriu de dades
     * @param k nombre de clústers
     * @param localDistances funcions de distància locals
     * @param globalDistance algoritme de distància global
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    private static void validateInputParameters(Object[][] data, Integer k, Function<Object[], Double>[] localDistances, Distance globalDistance) {
        if (data == null || data.length == 0) throw new IllegalArgumentException("respostes buit");
        // k pot ser null per activar Elbow Method
        if (k != null) {
            int n = data.length;
            if (k <= 0 || k > n) throw new IllegalArgumentException("k ha d'estar en 1..n");
        }
        int n = data.length, p = data[0].length;
        for (int i = 1; i < n; i++)
            if (data[i].length != p) throw new IllegalArgumentException("files de diferent longitud");
        if (localDistances == null || localDistances.length != p) throw new IllegalArgumentException("localDistances ha de tenir longitud = #columnes");
        if (globalDistance == null) throw new IllegalArgumentException("globalDistance no pot ser null");
    }

    /**
     * Assigna cada punt al medoid més proper. (Assegura que punts propers es mantinguin al mateix cluster quan sigui possible)
     * 
     * @param n nombre de punts
     * @param k nombre de clústers
     * @param distanceFunction funció de distància
     * @param medoids array d'índexs de medoids
     * @param labels array de sortida amb les assignacions
     */
    private static void assignPointsToMedoids(int n, int k, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction, int[] medoids, int[] labels) {
        for (int i = 0; i < n; i++) {
            double bestDistance = Double.POSITIVE_INFINITY;
            int bestCluster = 0;
            
            // Si el punt és un medoid, assignar-lo al seu propi cluster
            boolean isMedoid = false;
            for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {
                if (medoids[clusterIndex] == i) {
                    bestCluster = clusterIndex;
                    bestDistance = 0.0;
                    isMedoid = true;
                    break;
                }
            }
            
            if (!isMedoid) {
                // Primer: buscar si hi ha punts idèntics ja assignats
                boolean foundIdenticalPoint = false;
                for (int j = 0; j < i; j++) {
                    if (distanceFunction.apply(i, j) < 1e-15) { // Punts idèntics
                        bestCluster = labels[j];
                        bestDistance = distanceFunction.apply(i, medoids[bestCluster]);
                        foundIdenticalPoint = true;
                        break;
                    }
                }
                
                // Si no hi ha punts idèntics ja processats, buscar el medoid més proper
                if (!foundIdenticalPoint) {
                    for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {
                        double distance = distanceFunction.apply(i, medoids[clusterIndex]);
                        if (distance < bestDistance || (Math.abs(distance - bestDistance) < 1e-15 && clusterIndex < bestCluster)) {
                            bestDistance = distance;
                            bestCluster = clusterIndex;
                        }
                    }
                }
            }
            
            labels[i] = bestCluster;
        }
    }

    /**
     * Actualitza els medoids per minimitzar el cost intra-clúster (Evita que punts idèntics siguin medoids de clusters diferents si és possible).
     * 
     * @param n nombre de punts
     * @param k nombre de clústers
     * @param distanceFunction funció de distància
     * @param medoids array de medoids a actualitzar
     * @param labels assignacions actuals
     * @return true si algun medoid ha canviat
     */
    private static boolean updateMedoids(int n, int k, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction, int[] medoids, int[] labels) {
        boolean changed = false;
        for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {
            int memberCount = 0; // membres del clúster clusterIndex
            for (int i = 0; i < n; i++)
                if (labels[i] == clusterIndex)
                    memberCount++;
            
            if (memberCount == 0) {
                // Cluster buit: trobar el punt més llunyà dels medoids existents
                int newMedoid = findFarthestPointFromMedoids(n, medoids, k, clusterIndex, distanceFunction);
                if (newMedoid != medoids[clusterIndex]) {
                    medoids[clusterIndex] = newMedoid;
                    changed = true;
                }
                continue;
            }

            int[] members = new int[memberCount];
            for (int i = 0, memberIndex = 0; i < n; i++)
                if (labels[i] == clusterIndex)
                    members[memberIndex++] = i;

            int bestMedoid = medoids[clusterIndex];
            double bestSum = calculateIntraClusterSum(members, distanceFunction, bestMedoid);

            for (int candidate : members) {
                if (candidate == bestMedoid)
                    continue;
                    
                // Verificar si aquest candidat és idèntic a algun altre medoid
                boolean isIdenticalToOtherMedoid = false;
                for (int otherClusterIndex = 0; otherClusterIndex < k; otherClusterIndex++) {
                    if (otherClusterIndex != clusterIndex && 
                        distanceFunction.apply(candidate, medoids[otherClusterIndex]) < 1e-15) {
                        isIdenticalToOtherMedoid = true;
                        break;
                    }
                }
                
                // Si el candidat és idèntic a un altre medoid, saltar-lo tret que sigui l'únic candidat
                if (isIdenticalToOtherMedoid && members.length > 1) {
                    continue;
                }
                
                double sum = calculateIntraClusterSum(members, distanceFunction, candidate);
                if (sum + 1e-15 < bestSum) {
                    bestSum = sum;
                    bestMedoid = candidate;
                }
            }
            if (bestMedoid != medoids[clusterIndex]) {
                medoids[clusterIndex] = bestMedoid;
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Calcula la suma de distàncies intra-clúster respecte a un candidat a medoid.
     * 
     * @param members membres del clúster
     * @param distanceFunction funció de distància
     * @param medoidCandidate candidat a medoid
     * @return suma de distàncies
     */
    private static double calculateIntraClusterSum(int[] members, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction, int medoidCandidate) {
        double sum = 0.0;
        for (int member : members)
            if (member != medoidCandidate) sum += distanceFunction.apply(member, medoidCandidate);
        return sum;
    }

    /**
     * Calcula el cost total del clustering actual.
     * 
     * @param n nombre de punts
     * @param distanceFunction funció de distància
     * @param medoids array de medoids
     * @param labels assignacions
     * @return cost total
     */
    private static double calculateTotalCost(int n, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction, int[] medoids, int[] labels) {
        double totalCost = 0.0;
        for (int i = 0; i < n; i++)
            totalCost += distanceFunction.apply(i, medoids[labels[i]]);
        return totalCost;
    }

    /**
     * Troba el punt més llunyà dels medoids existents per assignar-lo a un cluster buit.
     * 
     * @param n nombre total de punts
     * @param medoids array de medoids actuals
     * @param k nombre de clusters
     * @param emptyClusterIndex índex del cluster buit
     * @param distanceFunction funció de distància
     * @return índex del punt més llunyà dels medoids existents
     */
    private static int findFarthestPointFromMedoids(int n, int[] medoids, int k, int emptyClusterIndex, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction) {
        double maxMinDistance = -1.0;
        int farthestPoint = 0;
        
        for (int pointIndex = 0; pointIndex < n; pointIndex++) {
            // Trobar la distància mínima d'aquest punt als medoids existents (excepte el del cluster buit)
            double minDistanceToMedoids = Double.POSITIVE_INFINITY;
            for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {
                if (clusterIndex == emptyClusterIndex) continue; // Saltar el cluster buit
                double distance = distanceFunction.apply(pointIndex, medoids[clusterIndex]);
                if (distance < minDistanceToMedoids) {
                    minDistanceToMedoids = distance;
                }
            }
            
            // Si aquest punt està més llunyà que el millor trobat fins ara
            if (minDistanceToMedoids > maxMinDistance) {
                maxMinDistance = minDistanceToMedoids;
                farthestPoint = pointIndex;
            }
        }
        
        return farthestPoint;
    }

    /**
     * Consolida medoids idèntics reemplaçant duplicats amb punts diferents.
     * 
     * @param medoids array de medoids a consolidar
     * @param k nombre de clusters
     * @param distanceFunction funció de distància
     * @param n nombre total de punts
     */
    private static void consolidateIdenticalMedoids(int[] medoids, int k, java.util.function.BiFunction<Integer, Integer, Double> distanceFunction, int n) {
        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                double distanceBetweenMedoids = distanceFunction.apply(medoids[i], medoids[j]);
                // Si els medoids i i j són idèntics
                if (distanceBetweenMedoids < 1e-15) {
                    // Trobar un punt diferent per reemplaçar el medoid j
                    boolean foundReplacement = false;
                    for (int candidate = 0; candidate < n; candidate++) {
                        boolean isAlreadyMedoid = false;
                        boolean isIdenticalToExistingMedoid = false;
                        
                        // Verificar si el candidat ja és un medoid
                        for (int m = 0; m < k; m++) {
                            if (medoids[m] == candidate) {
                                isAlreadyMedoid = true;
                                break;
                            }
                        }
                        
                        if (!isAlreadyMedoid) {
                            // Verificar si el candidat és idèntic a algun medoid existent
                            for (int m = 0; m < k; m++) {
                                if (m != j && distanceFunction.apply(candidate, medoids[m]) < 1e-15) {
                                    isIdenticalToExistingMedoid = true;
                                    break;
                                }
                            }
                            
                            if (!isIdenticalToExistingMedoid) {
                                medoids[j] = candidate;
                                foundReplacement = true;
                                break;
                            }
                        }
                    }
                    
                    // Si no es pot trobar cap punt diferent, mantenir el medoid original
                    // Això pot passar si realment tots els punts són idèntics
                }
            }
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
     * Escull la millor K segons el mètode Elbow clàssic per al model K-Medoids.
     * 
     * <p>Aquest mètode implementa l'algoritme Elbow Method que determina automàticament
     * el nombre òptim de clústers analitzant la reducció de la suma d'errors quadràtics (SSE)
     * conforme augmenta el nombre de clústers.</p>
     * 
     * @param data matriu de dades heterogènies (n x p) sobre la qual determinar K
     * @param localDistances funcions de distància locals normalitzades per cada columna
     * @return nombre òptim de clústers segons el criteri Elbow per K-Medoids
     */
    private int chooseKByElbow(Object[][] data, Function<Object[], Double>[] localDistances) {
        final int n = data.length;
        if (n <= 1) return 1;

        int maxK = Math.max(2, (int) Math.ceil(Math.sqrt(n))); // límit adaptatiu basat en l'arrel quadrada de n (arbitrari)
        double[] costs = new double[maxK + 1]; // indexem per k

        for (int k = 1; k <= maxK; k++) {
            ClusteringResult r = kmedoids(data, k, localDistances, this.distance);
            
            // Calcular cost total: suma de distàncies entre cada punt i el seu medoid
            double totalCost = 0.0;
            int[] labels = r.getLabels();
            int[] medoidIndices = r.getRepresentativeIndices();
            final int p = data[0].length;
            double[] zeros = new double[p];

            for (int i = 0; i < data.length; i++) {
                int medoidIdx = medoidIndices[labels[i]];
                
                // Construir vector local entre data[i] i data[medoidIdx]
                double[] localVector = new double[p];
                for (int col = 0; col < p; col++) {
                    Object a = data[i][col];
                    Object b = data[medoidIdx][col];
                    double d;
                    if (a == null && b == null) d = 0.0;
                    else if (a == null ^ b == null) d = 1.0;
                    else d = Math.max(0.0, Math.min(1.0, localDistances[col].apply(new Object[]{a, b})));
                    localVector[col] = d;
                }
                double dist = this.distance.d(localVector, zeros);
                totalCost += dist;
            }
            costs[k] = totalCost;
        }

        // Punts extrems per la línia
        double x1 = 1.0, y1 = costs[1];
        double x2 = maxK, y2 = costs[maxK];

        // Si la sèrie és monotonament plana, retornem 1 per defecte
        if (Double.compare(y1, y2) == 0) return 1;

        double maxDistance = -1.0;
        int bestK = 1;

        // Calculem distància perpendicular per cada k
        for (int k = 1; k <= maxK; k++) {
            double x0 = k;
            double y0 = costs[k];
            // Distància punt-recta: |(y2 - y1)*x0 - (x2 - x1)*y0 + x2*y1 - y2*x1| / sqrt(...)
            double num = Math.abs((y2 - y1) * x0 - (x2 - x1) * y0 + x2 * y1 - y2 * x1);
            double den = Math.sqrt((y2 - y1) * (y2 - y1) + (x2 - x1) * (x2 - x1));
            double dist = den == 0.0 ? 0.0 : num / den;
            if (dist > maxDistance) {
                maxDistance = dist;
                bestK = k;
            }
        }

        // assegurar rang vàlid
        if (bestK < 1) bestK = 1;
        if (bestK > n) bestK = n;

        return bestK;
    }
}