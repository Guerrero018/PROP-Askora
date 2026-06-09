package edu.upc.prop.askora.clustering;

import static org.junit.Assert.*;

import edu.upc.prop.askora.domini.clustering.*;
import org.junit.*;
import java.util.function.Function;
import java.util.*;


public class KMeansModelTest {
    private KMeansModel kMeansModel;
    private L2Distance euclideanDistance;
    private L1Distance l1Distance;
    private RandomInitialization randomInit;
    private KMeansPlusPlusInitialization kMeansPlusPlus;
    private Function<Object[], Double>[] localDistances;
    private int[] columnTypes;

    @Before
    @SuppressWarnings("unchecked")
    public void init() {
        columnTypes = new int[]{1, 2};

        euclideanDistance = new L2Distance();
        l1Distance = new L1Distance();
        randomInit = new RandomInitialization();
        kMeansPlusPlus = new KMeansPlusPlusInitialization();

        kMeansModel = new KMeansModel(columnTypes, euclideanDistance, randomInit);

        // Funcions de distància locals senzilles per als tests
        localDistances = new Function[2];
        localDistances[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.min(Math.abs(v1 - v2) / 10.0, 1.0);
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
        KMeansModel model = new KMeansModel(columnTypes, euclideanDistance, randomInit);
        assertEquals(euclideanDistance, model.getDistance());
        assertEquals(randomInit, model.getInitialization());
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);

        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
        assertEquals(data.length, result.getLabels().length);
        assertNotNull(result.getCenters());
        assertEquals(k.intValue(), result.getCenters().length);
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        for (int label : result.getLabels()) {
            assertTrue(label >= 0 && label < k.intValue());
        }
    }

    @Test
    public void centroidesNoNulls() {
        Object[][] data = {
                {1.0, "A"},
                {2.0, "A"},
                {3.0, "A"},
                {8.0, "B"},
                {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        Object[][] centers = result.getCenters();

        assertEquals(k.intValue(), centers.length);
        for (Object[] centroide : centers) {
            assertNotNull(centroide);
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        assertEquals(1, result.getNumClusters());
        for (int label : result.getLabels()) assertEquals(0, label);
    }

    @Test
    public void casLimitKEqualN() {
        Object[][] data = {
                {1.0, "A"},
                {2.0, "B"},
                {3.0, "C"}
        };
        Integer k = Integer.valueOf(3);

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        assertEquals(3, result.getNumClusters());
        assertEquals(3, result.getCenters().length);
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

        KMeansModel model1 = new KMeansModel(columnTypes, euclideanDistance, randomInit);
        KMeansModel model2 = new KMeansModel(columnTypes, l1Distance, randomInit);

        ClusteringResult r1 = model1.fit(data, k, localDistances, false);
        ClusteringResult r2 = model2.fit(data, k, localDistances, false);

        assertEquals(k.intValue(), r1.getNumClusters());
        assertEquals(k.intValue(), r2.getNumClusters());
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

        KMeansModel m1 = new KMeansModel(columnTypes, euclideanDistance, randomInit);
        KMeansModel m2 = new KMeansModel(columnTypes, euclideanDistance, kMeansPlusPlus);

        ClusteringResult r1 = m1.fit(data, k, localDistances, false);
        ClusteringResult r2 = m2.fit(data, k, localDistances, false);

        assertEquals(k.intValue(), r1.getNumClusters());
        assertEquals(k.intValue(), r2.getNumClusters());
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());

        int[] labels = result.getLabels();
        for (int i = 1; i < labels.length; i++) assertEquals(labels[0], labels[i]);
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

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        assertTrue(result.getIterations() > 0);
    }

    @Test
    public void resultatsEsperatsDataSimple() {
        // Cas simple amb dos grups separats
        Object[][] data = {
                {1.0, "A"},
                {2.0, "A"},
                {8.0, "B"},
                {9.0, "B"}
        };
        Integer k = Integer.valueOf(2);

        ClusteringResult result = kMeansModel.fit(data, k, localDistances, false);
        int[] labels = result.getLabels();

        // Els dos primers punts al mateix cluster
        assertEquals(labels[0], labels[1]);
        // Els dos últims al mateix cluster
        assertEquals(labels[2], labels[3]);
        // Els dos grups diferents
        assertTrue(labels[0] != labels[2]);
    }

    @Test
    public void resultatsEsperatsDataLineal() {
        // Punts en línia 1..6, esperem dos grups
        Object[][] data = {
                {1.0, "X"}, {2.0, "X"}, {3.0, "X"}, {4.0, "X"}, {5.0, "X"}, {6.0, "X"}
        };
        Function<Object[], Double>[] dist = new Function[2];
        dist[0] = (Object[] vals) -> Math.abs(((Number) vals[0]).doubleValue() - ((Number) vals[1]).doubleValue()) / 5.0;
        dist[1] = (Object[] vals) -> 0.0;
        ClusteringResult r = kMeansModel.fit(data, Integer.valueOf(2), dist, false);

        int[] labels = r.getLabels();

        // Possibles assignacions vàlides
        boolean correcteA = Arrays.equals(labels, new int[]{0, 0, 0, 1, 1, 1});
        boolean correcteB = Arrays.equals(labels, new int[]{1, 1, 1, 0, 0, 0});
        assertTrue("Els labels haurien de formar dos grups consecutius", correcteA || correcteB);
    }

    @Test
    public void resultatsEsperatsDadesCaotiques() {
        Object[][] data = {
                {100.0, "A"}, {100.0, "A"}, {100.0, "A"}, {null, "NULL"}, {null, "NULL"},
                {-999.0, "LOW"}, {9999.0, "HIGH"}, {0.0, "ZERO"},
                {50.0, "SIM"}, {50.001, "SIM"}, {49.999, "SIM"},
                {1.0, "SEQ"}, {2.0, "SEQ"}, {3.0, "SEQ"}, {4.0, "SEQ"}, {5.0, "SEQ"},
                {null, null}, {null, null}, {Double.NaN, "BAD"}, {Double.POSITIVE_INFINITY, "INF"}
        };
        Function<Object[], Double>[] chaotic = new Function[2];
        chaotic[0] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 5.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            if (Double.isNaN(v1) || Double.isNaN(v2)) return 10.0;
            if (Double.isInfinite(v1) || Double.isInfinite(v2)) return 15.0;
            return Math.min(Math.log(1 + Math.abs(v1 - v2)), 20.0);
        };
        chaotic[1] = (Object[] vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 3.0;
            String s1 = vals[0].toString();
            String s2 = vals[1].toString();
            if (s1.equals(s2)) return 0.0;
            return (double) Math.min(Math.abs(s1.length() - s2.length()), 2);
        };

        Integer k = Integer.valueOf(5);
        ClusteringResult r = kMeansModel.fit(data, k, chaotic, false);

        assertNotNull(r);
        assertEquals(k.intValue(), r.getNumClusters());
        assertTrue(r.getIterations() > 0);
        for (int label : r.getLabels()) assertTrue(label >= 0 && label < k.intValue());
    }


    @Test(expected = IllegalArgumentException.class)
    public void errorDataNull() {
        kMeansModel.fit(null, Integer.valueOf(2), localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorDataBuida() {
        Object[][] data = {};
        kMeansModel.fit(data, Integer.valueOf(2), localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKZero() {
        Object[][] data = {{1.0, "A"}};
        kMeansModel.fit(data, Integer.valueOf(0), localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKNegatiu() {
        Object[][] data = {{1.0, "A"}};
        kMeansModel.fit(data, Integer.valueOf(-1), localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKMajorQueN() {
        Object[][] data = {{1.0, "A"}};
        kMeansModel.fit(data, Integer.valueOf(2), localDistances, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorLocalDistancesNull() {
        Object[][] data = {{1.0, "A"}};
        kMeansModel.fit(data, Integer.valueOf(1), null, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorLocalDistancesLongitudIncorrecta() {
        Object[][] data = {{1.0, "A"}};
        Function<Object[], Double>[] wrong = new Function[1];
        wrong[0] = (vals) -> 0.0;
        kMeansModel.fit(data, Integer.valueOf(1), wrong, false);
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

        ClusteringResult r1 = kMeansModel.fit(data, k, localDistances, false);
        ClusteringResult r2 = kMeansModel.fit(data, k, localDistances, false);

        assertArrayEquals(r1.getLabels(), r2.getLabels());
    }

    @Test
    public void fitAutomaticKElbowMethod() {
        // Test amb data clara amb 3 grups per verificar que elbow method funciona
        Object[][] data = {
                {1.0, "A"}, {1.1, "A"}, {1.2, "A"}, // grup 1
                {5.0, "B"}, {5.1, "B"}, {5.2, "B"}, // grup 2  
                {10.0, "C"}, {10.1, "C"}, {10.2, "C"} // grup 3
        };
        
        // Passar k=null per activar elbow method
        ClusteringResult result = kMeansModel.fit(data, null, localDistances, false);
        
        assertNotNull(result);
        // Verificar que la selecció de K es raonable. Per aquest dataset hauría d'estar entre 2 i 4
        assertTrue(result.getNumClusters() >= 2 && result.getNumClusters() <= 4);
        assertEquals(data.length, result.getLabels().length);
        assertNotNull(result.getCenters());
        assertEquals(result.getNumClusters(), result.getCenters().length);
    }

    @Test
    public void imputacioNullsBasic() {
        // Dades amb valors null en columnes numèriques
        Object[][] data = {
                {1.0, "A"},   // sense nulls
                {null, "A"},  // null en columna numèrica
                {3.0, "B"},   // sense nulls
                {null, "B"}   // null en columna numèrica  
        };
        Integer k = Integer.valueOf(2);

        // Test amb imputació activada
        ClusteringResult resultAmbImputacio = kMeansModel.fit(data, k, localDistances, true);
        assertNotNull(resultAmbImputacio);
        assertEquals(k.intValue(), resultAmbImputacio.getNumClusters());
    }
    
    @Test
    public void imputacioNullsColumnesDeteccioAutomatica() {
        // Dataset més complex amb múltiples columnes numèriques i categòriques
        Object[][] data = {
                {25.0, 50000.0, "Barcelona", "Engineer"},
                {null, 55000.0, "Madrid", "Engineer"},     // null en edat
                {30.0, null, "Sevilla", "Designer"},        // null en salari
                {35.0, 60000.0, "Barcelona", null},         // null en categoria (no numèrica)
                {null, null, "Valencia", "Manager"},        // nulls múltiples
                {40.0, 70000.0, "Madrid", "Engineer"}
        };
        Integer k = Integer.valueOf(3);

        // Creem columntypes per a aquesta enquesta
        int[] columnTypes4 = new int[]{1, 1, 2, 2};

        // Model específic per aquest test
        KMeansModel model4 = new KMeansModel(columnTypes4, euclideanDistance, randomInit);

        // Funcions de distància especialitzades (mantenim les del test original)
        Function<Object[], Double>[] imputeDistances = new Function[4];
        imputeDistances[0] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.min(Math.abs(v1 - v2) / 50.0, 1.0); // edat normalitzada
        };
        imputeDistances[1] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.min(Math.abs(v1 - v2) / 100000.0, 1.0); // salari normalitzat
        };
        imputeDistances[2] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0;
        };
        imputeDistances[3] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0;
        };

        // Test amb imputació
        ClusteringResult resultAmbImputacio = model4.fit(data, k, imputeDistances, true);
        assertNotNull(resultAmbImputacio);
    }
    
    @Test
    public void imputacioNullsTotsValorsNulls() {
        // Cas extrem: una columna completament nul·la
        Object[][] data = {
                {1.0, null, "A"},
                {2.0, null, "B"},
                {3.0, null, "A"},
                {4.0, null, "B"}
        };
        Integer k = Integer.valueOf(2);

        int[] columnTypes3 = new int[]{1, 2, 2};

        // Model específic amb aquesta enquesta
        KMeansModel model3 = new KMeansModel(columnTypes3, euclideanDistance, randomInit);

        // Distàncies locals (les del test original)
        Function<Object[], Double>[] nullDistances = new Function[3];
        nullDistances[0] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            double v1 = ((Number) vals[0]).doubleValue();
            double v2 = ((Number) vals[1]).doubleValue();
            return Math.abs(v1 - v2) / 5.0;
        };
        nullDistances[1] = (vals) -> {
            // Segona columna sempre nul·la
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return 0.0;
        };
        nullDistances[2] = (vals) -> {
            if (vals[0] == null && vals[1] == null) return 0.0;
            if (vals[0] == null || vals[1] == null) return 1.0;
            return vals[0].toString().equals(vals[1].toString()) ? 0.0 : 1.0;
        };

        // Executem el model amb imputació
        ClusteringResult result = model3.fit(data, k, nullDistances, true);
        assertNotNull(result);
        assertEquals(k.intValue(), result.getNumClusters());
    }

    @Test
    public void imputacioNullsNomesColumnesQualitatives() {
        // Test quan només hi ha columnes qualitatives (la imputació no hauria d'afectar)
        Object[][] data = {
                {"A", "X", "Alpha"},
                {null, "Y", "Beta"},
                {"B", null, "Alpha"},
                {"A", "X", null}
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

        int[] columnTypesQualitatives = new int[]{2, 2, 2};

        // Crear model específic per aquest test
        KMeansModel modelQualitatiu = new KMeansModel(columnTypesQualitatives, euclideanDistance, randomInit);

        ClusteringResult senseImputacio = modelQualitatiu.fit(data, k, qualitativeDistances, false);
        ClusteringResult ambImputacio   = modelQualitatiu.fit(data, k, qualitativeDistances, true);

        // Els resultats haurien de ser idèntics (no hi ha columnes numèriques per imputar)
        assertNotNull(senseImputacio);
        assertNotNull(ambImputacio);
        assertEquals(k.intValue(), senseImputacio.getNumClusters());
        assertEquals(k.intValue(), ambImputacio.getNumClusters());
        
        // Com no hi ha columnes numèriques, la imputació no hauria de fer res
        assertArrayEquals(senseImputacio.getLabels(), ambImputacio.getLabels());
        assertArrayEquals(senseImputacio.getCenters(), ambImputacio.getCenters());
    }
}
