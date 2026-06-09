package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertArrayEquals;

import edu.upc.prop.askora.domini.clustering.ClusteringResult;
import edu.upc.prop.askora.domini.clustering.L1Distance;
import edu.upc.prop.askora.domini.clustering.L2Distance;
import org.junit.*;
import java.util.function.Function;

public class ClusteringResultTest {
    private L2Distance euclideanDistance;
    private L1Distance l1Distance;
    private Function<Object[], Double>[] localDistances;
    private Object[][] testData;
    
    @Before
    @SuppressWarnings("unchecked")
    public void init() {
        euclideanDistance = new L2Distance();
        l1Distance = new L1Distance();
        
        // Funcions de distància locals per als tests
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
        
        // Dades de prova heterogènies
        testData = new Object[][] {
            {1.0, "A"},
            {2.0, "A"},
            {10.0, "B"},
            {11.0, "B"},
            {20.0, "C"},
            {21.0, "C"}
        };
    }
    
    @Test
    public void constructorBasic() {
        int[] labels = {0, 0, 1, 1, 2, 2};
        int k = 3;
        int iterations = 5;
        double score = 0.85;
        
        ClusteringResult result = new ClusteringResult(labels, k, iterations, score, null, null, testData);
        
        assertNotNull(result);
        assertEquals(k, result.getNumClusters());
        assertEquals(iterations, result.getIterations());
        assertEquals(score, result.getScore(), 0.0001);
        assertArrayEquals(labels, result.getLabels());
        assertNull(result.getCenters());
        assertNull(result.getRepresentativeIndices());
    }
    
    @Test
    public void constructorAmbCentres() {
        int[] labels = {0, 0, 1, 1};
        Object[][] centers = {{1.5, "A"}, {10.5, "B"}};
        int k = 2;
        
        ClusteringResult result = new ClusteringResult(labels, k, 3, 0.7, centers, null, testData);
        
        Object[][] retrievedCenters = result.getCenters();
        assertNotNull(retrievedCenters);
        assertEquals(2, retrievedCenters.length);
        assertEquals(1.5, (Double) retrievedCenters[0][0], 0.0001);
        assertEquals("A", retrievedCenters[0][1]);
        assertEquals(10.5, (Double) retrievedCenters[1][0], 0.0001);
        assertEquals("B", retrievedCenters[1][1]);
    }
    
    @Test
    public void constructorAmbRepresentatius() {
        int[] labels = {0, 0, 1, 1};
        int[] representativeIndices = {0, 2};
        int k = 2;
        
        ClusteringResult result = new ClusteringResult(labels, k, 4, 0.6, null, representativeIndices, testData);
        
        int[] retrievedIndices = result.getRepresentativeIndices();
        assertNotNull(retrievedIndices);
        assertArrayEquals(representativeIndices, retrievedIndices);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorLabelsNull() {
        new ClusteringResult(null, 2, 3, 0.5, null, null, testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorKNegatiu() {
        int[] labels = {0, 1};
        new ClusteringResult(labels, -1, 3, 0.5, null, null, testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorIteracionsNegatives() {
        int[] labels = {0, 1};
        new ClusteringResult(labels, 2, -1, 0.5, null, null, testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorEtiquetaForaDeRang() {
        int[] labels = {0, 1, 2}; // Etiqueta 2 quan k=2
        new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorEtiquetaNegativa() {
        int[] labels = {0, -1, 1};
        new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorCentresLongitudIncorrecta() {
        int[] labels = {0, 1};
        Object[][] centers = {{1.0}}; // Només 1 centre per a k=2
        new ClusteringResult(labels, 2, 3, 0.5, centers, null,testData);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void constructorRepresentatiusLongitudIncorrecta() {
        int[] labels = {0, 1};
        int[] representatives = {0}; // Només 1 representant per a k=2
        new ClusteringResult(labels, 2, 3, 0.5, null, representatives, testData);
    }
    
    @Test
    public void getClusterSizes() {
        int[] labels = {0, 0, 0, 1, 1, 2};
        ClusteringResult result = new ClusteringResult(labels, 3, 5, 0.8, null, null, testData);
        
        int[] sizes = result.getClusterSizes();
        
        assertArrayEquals(new int[]{3, 2, 1}, sizes);
    }
    
    @Test
    public void getClusterMembers() {
        int[] labels = {0, 1, 0, 1, 2};
        ClusteringResult result = new ClusteringResult(labels, 3, 5, 0.8, null, null, testData);
        
        int[] membersCluster0 = result.getClusterMembers(0);
        int[] membersCluster1 = result.getClusterMembers(1);
        int[] membersCluster2 = result.getClusterMembers(2);
        
        assertArrayEquals(new int[]{0, 2}, membersCluster0);
        assertArrayEquals(new int[]{1, 3}, membersCluster1);
        assertArrayEquals(new int[]{4}, membersCluster2);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getClusterMembersClusterIdInvalid() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        result.getClusterMembers(2); // ClusterId fora del rang [0, 1]
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getClusterMembersClusterIdNegatiu() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        result.getClusterMembers(-1);
    }
    
    @Test
    public void hasRepresentativesAmbCentres() {
        int[] labels = {0, 1};
        Object[][] centers = {{1.0}, {2.0}};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, centers, null, testData);
        
        assertTrue(result.hasRepresentatives());
    }
    
    @Test
    public void hasRepresentativesAmbIndexs() {
        int[] labels = {0, 1};
        int[] representatives = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, representatives, testData);
        
        assertTrue(result.hasRepresentatives());
    }
    
    @Test
    public void hasRepresentativesSenseRepresentants() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        
        assertFalse(result.hasRepresentatives());
    }
    
    @Test
    public void allClustersPopulatedTrue() {
        int[] labels = {0, 1, 2}; // Tots els clústers tenen almenys un element
        ClusteringResult result = new ClusteringResult(labels, 3, 5, 0.8, null, null, testData);
        
        assertTrue(result.allClustersPopulated());
    }
    
    @Test
    public void allClustersPopulatedFalse() {
        int[] labels = {0, 0, 1}; // El clúster 2 està buit
        ClusteringResult result = new ClusteringResult(labels, 3, 5, 0.8, null, null, testData);
        
        assertFalse(result.allClustersPopulated());
    }
    
    @Test
    public void getMedoidIndex() {
        int[] labels = {0, 1};
        int[] medoids = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, medoids, testData);
        
        assertEquals(0, result.getMedoidIndex(0));
        assertEquals(1, result.getMedoidIndex(1));
    }
    
    @Test
    public void getMedoidIndexSenseMedoids() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        
        assertEquals(-1, result.getMedoidIndex(0));
        assertEquals(-1, result.getMedoidIndex(1));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getMedoidIndexClusterIdInvalid() {
        int[] labels = {0, 1};
        int[] medoids = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, medoids, testData);
        result.getMedoidIndex(2); // ClusterId fora del rang
    }
    
    @Test
    public void getSilhouetteBasic() {
        int[] labels = {0, 0, 1, 1, 2, 2};
        ClusteringResult result = new ClusteringResult(labels, 3, 5, Double.NaN, null, null, testData);
        
        double silhouette = result.getSilhouette(testData, localDistances, euclideanDistance);
        
        // La puntuació silhouette ha d'estar entre -1 i 1
        assertTrue(silhouette >= -1.0 && silhouette <= 1.0);
    }
    
    @Test
    public void getSilhouetteClusteringPerfecte() {
        // Dades ben separades
        Object[][] perfectData = {
            {1.0, "A"}, {1.1, "A"}, // Clúster 0
            {10.0, "B"}, {10.1, "B"}, // Clúster 1
            {20.0, "C"}, {20.1, "C"}  // Clúster 2
        };
        int[] labels = {0, 0, 1, 1, 2, 2};
        ClusteringResult result = new ClusteringResult(labels, 3, 5, Double.NaN, null, null, testData);
        
        double silhouette = result.getSilhouette(perfectData, localDistances, euclideanDistance);
        
        // Clustering perfecte hauria de tenir una puntuació silhouette alta
        assertTrue(silhouette > 0.9);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getSilhouetteDadesNull() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        result.getSilhouette(null, localDistances, euclideanDistance);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getSilhouetteLocalDistancesNull() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        result.getSilhouette(testData, null, euclideanDistance);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void getSilhouetteGlobalDistanceNull() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, null, testData);
        result.getSilhouette(testData, localDistances, null);
    }
    
    @Test
    public void toStringBasic() {
        int[] labels = {0, 1, 0};
        ClusteringResult result = new ClusteringResult(labels, 2, 5, 0.75, null, null, testData);
        
        String stringRepr = result.toString();
        
        assertNotNull(stringRepr);
        assertTrue(stringRepr.contains("k=2"));
        assertTrue(stringRepr.contains("iterations=5"));
        assertTrue(stringRepr.contains("score=0,7500"));
        assertTrue(stringRepr.contains("clusterSizes=[2, 1]"));
        assertTrue(stringRepr.contains("allPopulated=true"));
    }
    
    @Test
    public void toStringAmbMedoids() {
        int[] labels = {0, 1};
        int[] medoids = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.8, null, medoids, testData);
        
        String stringRepr = result.toString();
        
        assertTrue(stringRepr.contains("medoids=[0, 1]"));
    }
    
    @Test
    public void toStringAmbCentres() {
        int[] labels = {0, 1};
        Object[][] centers = {{1.0}, {2.0}};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.7, centers, null, testData);
        
        String stringRepr = result.toString();
        
        assertTrue(stringRepr.contains("hasCenters=true"));
    }
    
    @Test
    public void toStringScoreNaN() {
        int[] labels = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, Double.NaN, null, null, testData);
        
        String stringRepr = result.toString();
        
        assertTrue(stringRepr.contains("score=N/A"));
    }
    
    @Test
    public void toStringLabelsMoltesEtiquetes() {
        // Test amb més de 20 etiquetes per veure si es trunca
        int[] labels = new int[25];
        for (int i = 0; i < 25; i++) {
            labels[i] = i % 3;
        }
        ClusteringResult result = new ClusteringResult(labels, 3, 10, 0.5, null, null, testData);
        
        String stringRepr = result.toString();
        
        assertTrue(stringRepr.contains("labels=[0,...,0] (25 total)"));
        assertFalse(stringRepr.contains("labels=[0, 1, 2")); // No hauria de mostrar totes les etiquetes
    }
    
    @Test
    public void toStringLabelsPocesEtiquetes() {
        int[] labels = {0, 1, 0, 1, 2};
        ClusteringResult result = new ClusteringResult(labels, 3, 3, 0.6, null, null, testData);
        
        String stringRepr = result.toString();
        
        assertTrue(stringRepr.contains("labels=[0, 1, 0, 1, 2]"));
    }
    
    @Test
    public void copiaDefensivaLabels() {
        int[] originalLabels = {0, 1, 0};
        ClusteringResult result = new ClusteringResult(originalLabels, 2, 3, 0.5, null, null, testData);
        
        // Modificar l'array original
        originalLabels[0] = 1;
        
        // Les etiquetes del resultat no haurien de canviar
        int[] retrievedLabels = result.getLabels();
        assertEquals(0, retrievedLabels[0]);
        
        // Modificar l'array retornat no hauria d'afectar el resultat intern
        retrievedLabels[1] = 0;
        int[] retrievedLabelsAgain = result.getLabels();
        assertEquals(1, retrievedLabelsAgain[1]);
    }
    
    @Test
    public void copiaDefensivaCentres() {
        int[] labels = {0, 1};
        Object[][] originalCenters = {{1.0, "A"}, {2.0, "B"}};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, originalCenters, null, testData);
        
        // Modificar l'array original
        originalCenters[0][0] = 999.0;
        
        // Els centres del resultat no haurien de canviar
        Object[][] retrievedCenters = result.getCenters();
        assertEquals(1.0, (Double) retrievedCenters[0][0], 0.0001);
        
        // Modificar l'array retornat no hauria d'afectar el resultat intern
        retrievedCenters[0][0] = 888.0;
        Object[][] retrievedCentersAgain = result.getCenters();
        assertEquals(1.0, (Double) retrievedCentersAgain[0][0], 0.0001);
    }
    
    @Test
    public void copiaDefensivaRepresentatius() {
        int[] labels = {0, 1};
        int[] originalRepresentatives = {0, 1};
        ClusteringResult result = new ClusteringResult(labels, 2, 3, 0.5, null, originalRepresentatives, testData);
        
        // Modificar l'array original
        originalRepresentatives[0] = 999;
        
        // Els representants del resultat no haurien de canviar
        int[] retrievedRepresentatives = result.getRepresentativeIndices();
        assertEquals(0, retrievedRepresentatives[0]);
        
        // Modificar l'array retornat no hauria d'afectar el resultat intern
        retrievedRepresentatives[1] = 888;
        int[] retrievedRepresentativesAgain = result.getRepresentativeIndices();
        assertEquals(1, retrievedRepresentativesAgain[1]);
    }
    
    @Test
    public void clusteringResultCompletAmbSilhouette() {
        // Test integrat que simula un clustering complet i correcte
        Object[][] data = {
            {1.0, "TypeA"}, {1.5, "TypeA"}, {2.0, "TypeA"}, // Grup 1
            {10.0, "TypeB"}, {10.5, "TypeB"}, {11.0, "TypeB"}, // Grup 2
            {20.0, "TypeC"}, {20.5, "TypeC"}, {21.0, "TypeC"}  // Grup 3
        };
        
        int[] labels = {0, 0, 0, 1, 1, 1, 2, 2, 2};
        Object[][] centers = {
            {1.5, "TypeA"},   // Centroide del clúster 0
            {10.5, "TypeB"},  // Centroide del clúster 1
            {20.5, "TypeC"}   // Centroide del clúster 2
        };
        int[] medoids = {1, 4, 7}; // Índexs dels medoids
        
        ClusteringResult result = new ClusteringResult(labels, 3, 10, Double.NaN, centers, medoids, testData);
        
        // Verificacions bàsiques
        assertEquals(3, result.getNumClusters());
        assertEquals(10, result.getIterations());
        assertTrue(result.hasRepresentatives());
        assertTrue(result.allClustersPopulated());
        
        // Verificar mides dels clústers
        int[] expectedSizes = {3, 3, 3};
        assertArrayEquals(expectedSizes, result.getClusterSizes());
        
        // Verificar medoids
        assertEquals(1, result.getMedoidIndex(0));
        assertEquals(4, result.getMedoidIndex(1));
        assertEquals(7, result.getMedoidIndex(2));
        
        // Calcular silhouette - hauria de ser alta per un clustering bo
        double silhouette = result.getSilhouette(data, localDistances, euclideanDistance);
        assertTrue(silhouette > 0.9);
        assertTrue(silhouette <= 1.0);
        
        // Verificar toString
        String stringRepr = result.toString();
        assertTrue(stringRepr.contains("k=3"));
        assertTrue(stringRepr.contains("clusterSizes=[3, 3, 3]"));
        assertTrue(stringRepr.contains("medoids=[1, 4, 7]"));
        assertTrue(stringRepr.contains("hasCenters=true"));
        assertTrue(stringRepr.contains("allPopulated=true"));
    }
}