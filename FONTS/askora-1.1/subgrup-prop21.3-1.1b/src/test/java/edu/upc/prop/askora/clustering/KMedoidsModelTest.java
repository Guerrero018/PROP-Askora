package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertArrayEquals;

import edu.upc.prop.askora.domini.clustering.*;
import org.junit.*;
import java.util.function.Function;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class KMedoidsModelTest {
    private KMedoidsModel kMedoidsModel;
    private L2Distance euclideanDistance;
    private L1Distance l1Distance;
    private RandomInitialization randomInit;
    private KMeansPlusPlusInitialization kMeansPlusPlus;
    private Function<Object[], Double>[] localDistances;

    @Before
    @SuppressWarnings("unchecked")
    public void init() {
        euclideanDistance = new L2Distance();
        l1Distance = new L1Distance();
        randomInit = new RandomInitialization();
        kMeansPlusPlus = new KMeansPlusPlusInitialization();
        
        kMedoidsModel = new KMedoidsModel(euclideanDistance, randomInit);
        
        // Funcions de distància locals senzilles per als tests
        localDistances = new Function[2];
        localDistances[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 10.0; // "Normalitzat"
        };
        localDistances[1] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            String s1 = vals[0].toString();
            String s2 = vals[1].toString();
            return s1.equals(s2) ? 0.0 : 1.0;
        };
    }

    @Test
    public void constructorBasic() {
        KMedoidsModel model = new KMedoidsModel(euclideanDistance, randomInit);
        
        assertEquals(euclideanDistance, model.getDistance());
        assertEquals(randomInit, model.getInitialization());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorDistanceNull() {
        new KMedoidsModel(null, randomInit);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorInitializationNull() {
        new KMedoidsModel(euclideanDistance, null);
    }

    @Test
    public void fitBasic() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);

        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
        assertEquals(data.length, result.getLabels().length);
        assertNotNull(result.getRepresentativeIndices());
        assertEquals(k.intValue(), result.getRepresentativeIndices().length);
    }

    @Test
    public void labelsEnRangCorrecte() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        for (int label : result.getLabels()) {
            assertTrue(label >= 0 && label < k.intValue());
        }
    }

    @Test
    public void medoidsUnics() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        int[] medoids = result.getRepresentativeIndices();
        Set<Integer> uniqueMedoids = new HashSet<>();
        for (int medoid : medoids) {
            uniqueMedoids.add(medoid);
        }
        
        assertEquals(k.intValue(), uniqueMedoids.size());
    }

    @Test
    public void medoidsEnRangCorrecte() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        int[] medoids = result.getRepresentativeIndices();
        for (int medoid : medoids) {
            assertTrue(medoid >= 0 && medoid < data.length);
        }
    }

    @Test
    public void casLimitKUn() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "B"},
            {3.0, "C"}
        };
        Integer k = Integer.valueOf(1);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertEquals(1, result.getNumClusters());
        assertEquals(1, result.getRepresentativeIndices().length);
        
        // Tots els punts han d'estar al mateix clúster
        for (int label : result.getLabels()) {
            assertEquals(0, label);
        }
    }

    @Test
    public void casLimitKEqualN() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "B"},
            {3.0, "C"}
        };
        Integer k = Integer.valueOf(3);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertEquals(3, result.getNumClusters());
        assertEquals(3, result.getRepresentativeIndices().length);
        
        // Cada punt ha de ser un medoid
        int[] medoids = result.getRepresentativeIndices();
        Arrays.sort(medoids);
        int[] expectedMedoids = {0, 1, 2};
        assertArrayEquals(expectedMedoids, medoids);
    }

    @Test
    public void getClusters() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        Object[][] clusters = kMedoidsModel.getClusters(data, k, localDistances, euclideanDistance);
        
        assertEquals(k.intValue(), clusters.length);
        
        // Verificar que tots els punts estan assignats
        int totalPoints = 0;
        for (Object[] cluster : clusters) {
            totalPoints += cluster.length;
        }
        assertEquals(data.length, totalPoints);
    }

    @Test
    public void kmedoidsDirecte() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.kmedoids(data, k, localDistances, euclideanDistance);
        
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
        assertEquals(data.length, result.getLabels().length);
    }

    @Test
    public void diferentsDistancies() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        KMedoidsModel modelEuclidean = new KMedoidsModel(euclideanDistance, randomInit);
        KMedoidsModel modelL1 = new KMedoidsModel(l1Distance, randomInit);
        
        ClusteringResult resultEuclidean = modelEuclidean.fit(data, k, localDistances, false);
        ClusteringResult resultL1 = modelL1.fit(data, k, localDistances, false);
        
        // Ambdós han de produir resultats vàlids
        assertEquals(k.intValue(), resultEuclidean.getNumClusters());
        assertEquals(k.intValue(), resultL1.getNumClusters());
    }

    @Test
    public void diferentsInicialitzacions() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {8.0, "B"},
            {9.0, "B"},
            {10.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        KMedoidsModel modelRandom = new KMedoidsModel(euclideanDistance, randomInit);
        KMedoidsModel modelKMeansPlusPlus = new KMedoidsModel(euclideanDistance, kMeansPlusPlus);
        
        ClusteringResult resultRandom = modelRandom.fit(data, k, localDistances, false);
        ClusteringResult resultKMeansPlusPlus = modelKMeansPlusPlus.fit(data, k, localDistances, false);
        
        // Ambdós han de produir resultats vàlids
        assertEquals(k.intValue(), resultRandom.getNumClusters());
        assertEquals(k.intValue(), resultKMeansPlusPlus.getNumClusters());
    }

    @Test
    public void dadesAmbValorsNull() {
        Object[][] data = {
            {1.0, null},
            {2.0, "A"},
            {null, "B"},
            {8.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
    }

    @Test
    public void dadesIdentiques() {
        Object[][] data = {
            {5.0, "X"},
            {5.0, "X"},
            {5.0, "X"},
            {5.0, "X"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
    }

    @Test
    public void iteracionsPositives() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertTrue(result.getIterations() > 0);
    }

    @Test
    public void resultatsEsperatsDataSimple() {
        // Cas simple amb 2 clusters ben separats
        // Punts: (1,"A"), (2,"A"), (8,"B"), (9,"B")
        // Distància esperada: els dos primers punts haurien d'estar junts, els dos últims junts
        Object[][] data = {
            {1.0, "A"}, // índex 0
            {2.0, "A"}, // índex 1  
            {8.0, "B"}, // índex 2
            {9.0, "B"}  // índex 3
        };
        Integer k = Integer.valueOf(2);
        
        // Funcions de distància que prioritzen la diferència numèrica
        Function<Object[], Double>[] localDistancesSpecific = new Function[2];
        localDistancesSpecific[0] = (Object[] vals) -> {
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 8.0; // Normalitzat entre 0-1
        };
        localDistancesSpecific[1] = (Object[] vals) -> {
            String s1 = vals[0].toString();
            String s2 = vals[1].toString();
            return s1.equals(s2) ? 0.0 : 1.0;
        };
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistancesSpecific, false);
        
        // Verificar que els clusters estan ben formats
        int[] labels = result.getLabels();
        
        // Els punts 0 i 1 haurien d'estar al mateix cluster (valors 1 i 2, ambdós "A")
        assertEquals(labels[0], labels[1]);
        
        // Els punts 2 i 3 haurien d'estar al mateix cluster (valors 8 i 9, ambdós "B")  
        assertEquals(labels[2], labels[3]);
        
        // Els clusters haurien de ser diferents
        assertTrue(labels[0] != labels[2]);
        
        // Verificar medoids: haurien de ser un punt de cada grup
        int[] medoids = result.getRepresentativeIndices();
        Set<Integer> medoidSet = new HashSet<>();
        for (int medoid : medoids) {
            medoidSet.add(medoid);
        }
        
        // Un medoid hauria de ser del grup {0,1} i l'altre del grup {2,3}
        boolean medoidDelPrimerGrup = medoidSet.contains(0) || medoidSet.contains(1);
        boolean medoidDelSegonGrup = medoidSet.contains(2) || medoidSet.contains(3);
        assertTrue(medoidDelPrimerGrup);
        assertTrue(medoidDelSegonGrup);
    }

    @Test
    public void resultatsEsperatsDataLineal() {
        // Punts en una línia: 1, 2, 3, 4, 5
        // Amb k=2, esperem clusters {1,2,3} i {4,5} o similar
        Object[][] data = {
            {1.0, "X"}, // índex 0
            {2.0, "X"}, // índex 1
            {3.0, "X"}, // índex 2
            {4.0, "X"}, // índex 3
            {5.0, "X"}, // índex 4
            {6.0, "X"}  // índex 5
        };
        Integer k = Integer.valueOf(2);
        
        Function<Object[], Double>[] localDistancesLinear = new Function[2];
        localDistancesLinear[0] = (Object[] vals) -> {
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 4.0; // "Normalitzat"
        };
        localDistancesLinear[1] = (Object[] vals) -> 0.0; // Tots iguals
        
        ClusteringResult result = kMedoidsModel.fit(data, k, localDistancesLinear, false);
        
        int[] labels = result.getLabels();
        
        // Verificar que hi ha exactament 2 clusters
        Set<Integer> uniqueLabels = new HashSet<>();
        for (int label : labels) {
            uniqueLabels.add(label);
        }
        assertEquals(2, uniqueLabels.size());
        
        // Els medoids haurien de ser punts que minimitzen la distància intra-cluster
        int[] medoids = result.getRepresentativeIndices();
        Arrays.sort(medoids); // Ordenar per poder comparar fàcilment
        
        // Per a punts en línia 1,2,3,4,5,6 amb k=2, els medoids òptims són els índexs 1 i 4
        // Això minimitza la suma de distàncies: cluster {0,1,2} amb medoid 1, cluster {3,4,5} amb medoid 4
        int[] expectedMedoids = {1, 4};
        assertArrayEquals(expectedMedoids, medoids);
    }

    @Test
    public void resultatsEsperatsDistanciaZero() {
        // Cas on alguns punts tenen distància zero (són idèntics)
        Object[][] data = {
            {5.0, "X"}, // índex 0 - idèntic a 1
            {5.0, "X"}, // índex 1 - idèntic a 0  
            {10.0, "Y"}, // índex 2 - diferent
            {15.0, "Z"}  // índex 3 - diferent
        };
        Integer k = Integer.valueOf(3);
        
        Function<Object[], Double>[] exactDistances = new Function[2];
        exactDistances[0] = (Object[] vals) -> {
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 10.0; // "Normalitzat"
        };
        exactDistances[1] = (Object[] vals) -> {
            String s1 = vals[0].toString();
            String s2 = vals[1].toString();
            return s1.equals(s2) ? 0.0 : 1.0;
        };
        
        ClusteringResult result = kMedoidsModel.fit(data, k, exactDistances, false);
        
        int[] labels = result.getLabels();
        
        // Els punts 0 i 1 haurien d'estar al mateix cluster (són idèntics)
        assertEquals(labels[0], labels[1]);
        
        // Els punts 2 i 3 haurien d'estar en clusters diferents dels anteriors
        assertTrue(labels[2] != labels[0] || labels[3] != labels[0]);
    }

    @Test
    public void resultatsEsperatsDadesCaotiques() {
        // Cas molt més complex amb múltiples duplicats, valors nulls, extrems i patrons caòtics
        Object[][] data = {
            // Grup d'idèntics 1 (índexs 0-4)
            {100.0, "CHAOS"}, {100.0, "CHAOS"}, {100.0, "CHAOS"}, {100.0, "CHAOS"}, {100.0, "CHAOS"},
            
            // Grup d'idèntics 2 amb null (índexs 5-8)
            {null, "NULL_GROUP"}, {null, "NULL_GROUP"}, {null, "NULL_GROUP"}, {null, "NULL_GROUP"},
            
            // Punts extrems separats (índexs 9-12)
            {-999.99, "EXTREME_LOW"}, {9999.99, "EXTREME_HIGH"}, {0.0001, "MICRO"}, {-0.0001, "ANTI_MICRO"},
            
            // Grup quasi-idèntics amb petites variacions (índexs 13-18)
            {50.0, "SIMILAR"}, {50.001, "SIMILAR"}, {49.999, "SIMILAR"}, {50.002, "SIMILAR"}, {49.998, "SIMILAR"}, {50.0005, "SIMILAR"},
            
            // Punts amb categories duplicades però valors diferents (índexs 19-24)
            {1.0, "MIXED"}, {200.0, "MIXED"}, {-50.0, "MIXED"}, {75.5, "MIXED"}, {123.456, "MIXED"}, {0.0, "MIXED"},
            
            // Més duplicats exactes dispersos (índexs 25-30)
            {42.0, "ANSWER"}, {42.0, "ANSWER"}, {42.0, "ANSWER"}, {-42.0, "ANSWER"}, {42.0, "QUESTION"}, {42.0, "ANSWER"},
            
            // Valors amb nulls en primera columna (índexs 31-35)
            {null, "FIRST_NULL"}, {null, "FIRST_NULL"}, {null, "DIFFERENT"}, {null, "ANOTHER"}, {null, "FIRST_NULL"},
            
            // Seqüència numèrica amb categories repetides (índexs 36-45)
            {1.0, "SEQ"}, {2.0, "SEQ"}, {3.0, "SEQ"}, {4.0, "SEQ"}, {5.0, "SEQ"},
            {6.0, "SEQ"}, {7.0, "SEQ"}, {8.0, "SEQ"}, {9.0, "SEQ"}, {10.0, "SEQ"},
            
            // Decimals amb moltes cifres (índexs 46-50)
            {3.141592653589793, "PI"}, {2.718281828459045, "E"}, {1.414213562373095, "SQRT2"}, 
            {1.618033988749895, "GOLDEN"}, {0.577215664901532, "EULER_MASCHERONI"},
            
            // Punts completament nulls (índexs 51-53)
            {null, null}, {null, null}, {null, null},
            
            // Outliers extrems (índexs 54-58)
            {Double.MAX_VALUE, "MAX"}, {Double.MIN_VALUE, "MIN"}, {Double.POSITIVE_INFINITY, "INF_POS"}, 
            {Double.NEGATIVE_INFINITY, "INF_NEG"}, {Double.NaN, "NOT_A_NUMBER"},
            
            // Grup amb strings molt similars (índexs 59-65)
            {10.0, "ABCD"}, {10.0, "ABCE"}, {10.0, "ABCF"}, {10.0, "ABCG"}, {10.0, "ABCH"}, 
            {10.0, "ABCD"}, {10.0, "ABCD"}, // Repetits
            
            // Valors fraccionaris molt petits (índexs 66-70)
            {0.000001, "TINY"}, {0.0000001, "TINIER"}, {0.00000001, "TINIEST"}, 
            {-0.000001, "NEG_TINY"}, {0.000001, "TINY"}, // Repetit
            
            // Grup final d'idèntics (índexs 71-75)
            {777.777, "LUCKY"}, {777.777, "LUCKY"}, {777.777, "LUCKY"}, 
            {777.777, "LUCKY"}, {777.777, "UNLUCKY"} // Un diferent
        };
        
        Integer k = Integer.valueOf(12); // Número de clusters relativament alt per a la quantitat de dades
        
        // Funcions de distància que manegen casos especials
        Function<Object[], Double>[] chaoticDistances = new Function[2];
        chaoticDistances[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 5.0; // Penalització alta per nulls
            
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            
            // Manejar infinits i NaN
            if (Double.isNaN(v1) || Double.isNaN(v2)) return 10.0;
            if (Double.isInfinite(v1) || Double.isInfinite(v2)) {
                if (v1 == v2) return 0.0;
                return 15.0;
            }
            
            // Normalització logarítmica per valors extrems
            double diff = Math.abs(v1 - v2);
            if (diff == 0.0) return 0.0;
            
            return Math.min(Math.log(1 + diff), 20.0); // Capejat a 20
        };
        
        chaoticDistances[1] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 3.0;
            
            String s1 = vals[0].toString();
            String s2 = vals[1].toString();
            
            if (s1.equals(s2)) return 0.0;
            
            // Distància de Levenshtein simplificada
            if (s1.length() == s2.length()) {
                int diff = 0;
                for (int i = 0; i < s1.length(); i++) {
                    if (s1.charAt(i) != s2.charAt(i)) diff++;
                }
                return diff * 0.5;
            }
            
            return 2.0; // Diferents longituds
        };
        
        ClusteringResult result = kMedoidsModel.fit(data, k, chaoticDistances, false);
        
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
        assertEquals(data.length, result.getLabels().length);
        
        int[] labels = result.getLabels();
        int[] medoids = result.getRepresentativeIndices();
        
        // Verificacions bàsiques
        assertTrue(result.getIterations() > 0);
        assertEquals(k.intValue(), medoids.length);
        
        // Els punts idèntics haurien d'estar al mateix cluster
        // Grup 1: índexs 0-4 (tots {100.0, "CHAOS"})
        for (int i = 1; i < 5; i++) {
            assertEquals(labels[0], labels[i]);
        }
        
        // Grup de nulls: índexs 5-8 (tots {null, "NULL_GROUP"})
        for (int i = 6; i < 8; i++) {
            assertEquals(labels[5], labels[i]);
        }
        
        // Verificar que els medoids són índexs vàlids
        for (int medoid : medoids) {
            assertTrue(medoid >= 0 && medoid < data.length);
        }
        
        // Verificar que tots els labels són vàlids
        for (int label : labels) {
            assertTrue(label >= 0 && label < k);
        }
        
        // Verificar que els punts completament nulls estan agrupats junts
        // Índexs 51-53: {null, null}
        assertEquals(labels[51], labels[52]);
        assertEquals(labels[51], labels[53]);
               
        // Duplicats exactes dispersos haurien d'estar junts: índexs 25, 26, 27, 30 (tots {42.0, "ANSWER"})
        assertEquals(labels[25], labels[26]);
        assertEquals(labels[25], labels[27]);
        assertEquals(labels[25], labels[30]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorDataNull() {
        kMedoidsModel.fit(null, 2, localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorDataBuida() {
        Object[][] data = {};
        kMedoidsModel.fit(data, 2, localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKZero() {
        Object[][] data = {{1.0, "A"}};
        kMedoidsModel.fit(data, 0, localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKNegatiu() {
        Object[][] data = {{1.0, "A"}};
        kMedoidsModel.fit(data, -1, localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKMajorQueN() {
        Object[][] data = {{1.0, "A"}};
        kMedoidsModel.fit(data, 2, localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorLocalDistancesNull() {
        Object[][] data = {{1.0, "A"}};
        kMedoidsModel.fit(data, 1, null, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorLocalDistancesLongitudIncorrecta() {
        Object[][] data = {{1.0, "A"}};
        Function<Object[], Double>[] wrongLocalDistances = new Function[1]; // Hauria de ser 2
        wrongLocalDistances[0] = (vals) -> 0.0;
        kMedoidsModel.fit(data, 1, wrongLocalDistances, false);
    }

    @Test
    public void consistenciaResultats() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {7.0, "B"},
            {8.0, "B"},
            {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);
        
        // Els resultats han de ser consistents amb múltiples execucions (mateixa seed interna)
        ClusteringResult result1 = kMedoidsModel.fit(data, k, localDistances, false);
        ClusteringResult result2 = kMedoidsModel.fit(data, k, localDistances, false);
        
        assertArrayEquals(result1.getLabels(), result2.getLabels());
        assertArrayEquals(result1.getRepresentativeIndices(), result2.getRepresentativeIndices());
    }

    @Test
    public void automaticKSelection() {
        Object[][] data = {
            {1.0, "A"},
            {2.0, "A"},
            {3.0, "A"},
            {7.0, "B"},
            {8.0, "B"},
            {9.0, "B"},
            {15.0, "C"},
            {16.0, "C"}
        };
        
        ClusteringResult result = kMedoidsModel.fit(data, null, localDistances, false);
        
        assertNotNull(result);
        // Verificar que la selecció de K es raonable. Per aquest dataset hauría d'estar entre 2 i 4
        assertTrue(result.getNumClusters() >= 2 && result.getNumClusters() <= 4);
        assertEquals(data.length, result.getLabels().length);
        assertNotNull(result.getRepresentativeIndices());
        assertEquals(result.getNumClusters(), result.getRepresentativeIndices().length);
    }
    
    @Test
    public void imputacioNullsKMedoidsBasic() {
        // Dades amb valors null en columnes numèriques
        Object[][] data = {
            {1.0, "A"},   // sense nulls
            {null, "A"},  // null en columna numèrica
            {3.0, "B"},   // sense nulls
            {null, "B"}   // null en columna numèrica  
        };
        Integer k = Integer.valueOf(2);
        
        // Test amb imputació activada
        ClusteringResult resultAmbImputacio = kMedoidsModel.fit(data, k, localDistances, true);
        assertNotNull(resultAmbImputacio);
        assertEquals(k.intValue(), resultAmbImputacio.getNumClusters());
    }
    
    @Test
    public void imputacioNullsKMedoidsDeteccioAutomatica() {
        // Dataset més complex amb múltiples columnes numèriques i categòriques
        Object[][] data = {
            {25.0, 50000.0, "Barcelona", "Engineer"},
            {null, 55000.0, "Madrid", "Engineer"},     // null en edat
            {30.0, null, "Sevilla", "Designer"},        // null en salari
            {35.0, 60000.0, "Barcelona", null},         // null en categoria (no numèrica)
            {null, null, "Valencia", "Manager"},        // nulls múltiples
            {40.0, 70000.0, "Madrid", "Engineer"},
            {45.0, 75000.0, "Barcelona", "Designer"},
            {50.0, 80000.0, "Valencia", "Manager"}
        };
        Integer k = Integer.valueOf(3);
        
        // Funcions de distància especialitzades per KMedoids
        Function<Object[], Double>[] medoidsDistances = new Function[4];
        medoidsDistances[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.min(Math.abs(v1 - v2) / 50.0, 1.0); // edat normalitzada
        };
        medoidsDistances[1] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.min(Math.abs(v1 - v2) / 50000.0, 1.0); // salari normalitzat
        };
        medoidsDistances[2] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0; // ciutat
        };
        medoidsDistances[3] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0; // job
        };
        
        // Test amb imputació
        ClusteringResult resultAmbImputacio = kMedoidsModel.fit(data, k, medoidsDistances, true);
        assertNotNull(resultAmbImputacio);
        
        // Verificar que els resultats són vàlids
        assertEquals(k.intValue(), resultAmbImputacio.getNumClusters());
        assertEquals(data.length, resultAmbImputacio.getLabels().length);
        
        Set<Integer> medoidsAmb = new HashSet<>();
        for (int medoid : resultAmbImputacio.getRepresentativeIndices()) {
            assertTrue(medoid >= 0 && medoid < data.length);
            medoidsAmb.add(medoid);
        }
        assertEquals(k.intValue(), medoidsAmb.size());
    }
    
    @Test
    public void imputacioNullsKMedoidsTotsNulls() {
        // Cas extrem: una columna completament nul·la
        Object[][] data = {
            {1.0, null, "A"},
            {2.0, null, "B"},
            {3.0, null, "A"},
            {4.0, null, "B"},
            {5.0, null, "C"}
        };
        Integer k = Integer.valueOf(2);
        
        Function<Object[], Double>[] nullDistances = new Function[3];
        nullDistances[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 5.0;
        };
        nullDistances[1] = (Object[] vals) -> {
            // Segona columna sempre nul·la
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return 0.0; // Tots els valors són nulls, distància 0
        };
        nullDistances[2] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0;
        };

        // Hauria de funcionar fins i tot amb columna completament nul·la
        ClusteringResult result = kMedoidsModel.fit(data, k, nullDistances, true);
        assertNotNull(result);
    }

    @Test
    public void imputacioNullsKMedoidsNomesQualitatives() {
        // Test quan només hi ha columnes qualitatives (la imputació no hauria d'afectar)
        Object[][] data = {
            {"A", "X", "Alpha"},
            {null, "Y", "Beta"},
            {"B", null, "Alpha"},
            {"A", "X", null},
            {"C", "Z", "Gamma"},
            {"A", "Y", "Alpha"}
        };
        Integer k = Integer.valueOf(2);
        
        Function<Object[], Double>[] qualitativeDistances = new Function[3];
        for (int i = 0; i < 3; i++) {
            qualitativeDistances[i] = (Object[] vals) -> {
                if (vals[0] == null && vals[1] == null) return 0.0;
                if (vals[0] == null || vals[1] == null) return 1.0;
                return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0;
            };
        }

        ClusteringResult senseImputacio = kMedoidsModel.fit(data, k, qualitativeDistances, false);
        ClusteringResult ambImputacio = kMedoidsModel.fit(data, k, qualitativeDistances, true);
        
        // Els resultats haurien de ser idèntics (no hi ha columnes numèriques per imputar)
        assertNotNull(senseImputacio);
        assertNotNull(ambImputacio);
        assertEquals(k.intValue(), senseImputacio.getNumClusters());
        assertEquals(k.intValue(), ambImputacio.getNumClusters());
        
        // Com no hi ha columnes numèriques, la imputació no hauria de fer res
        // Els labels haurien de ser iguals
        assertArrayEquals(senseImputacio.getLabels(), ambImputacio.getLabels());
        assertArrayEquals(senseImputacio.getRepresentativeIndices(), ambImputacio.getRepresentativeIndices());
    }
}