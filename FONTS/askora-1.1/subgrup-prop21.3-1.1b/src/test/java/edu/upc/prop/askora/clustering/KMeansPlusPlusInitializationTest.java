package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertArrayEquals;

import edu.upc.prop.askora.domini.clustering.KMeansPlusPlusInitialization;
import org.junit.*;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class KMeansPlusPlusInitializationTest {
    private KMeansPlusPlusInitialization kMeansPlusPlus;
    private BiFunction<Integer, Integer, Double> distanceFunction;

    @Before
    public void init() {
        kMeansPlusPlus = new KMeansPlusPlusInitialization();
        // Funció de distància simple per als tests
        distanceFunction = (i, j) -> Math.abs(i - j) * 1.0;
    }

    @Test
    public void inicialitzacioBasica() {
        Random random = new Random(42);
        int n = 10, k = 3;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
        
        assertEquals(k, centers.length);
    }

    @Test
    public void centresUnics() {
        Random random = new Random(42);
        int n = 20, k = 5;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
        
        Set<Integer> uniqueCenters = new HashSet<>();
        for (int center : centers) {
            uniqueCenters.add(center);
        }
        
        assertEquals(k, uniqueCenters.size());
    }

    @Test
    public void indicesEnRang() {
        Random random = new Random(42);
        int n = 15, k = 4;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
        
        for (int center : centers) {
            assertTrue(center >= 0 && center < n);
        }
    }

    @Test
    public void reproduibilitat() {
        Random random1 = new Random(123);
        Random random2 = new Random(123);
        int n = 10, k = 3;
        
        int[] centers1 = kMeansPlusPlus.initialize(n, k, distanceFunction, random1);
        int[] centers2 = kMeansPlusPlus.initialize(n, k, distanceFunction, random2);
        
        assertArrayEquals(centers1, centers2);
    }

    @Test
    public void casLimitKUn() {
        Random random = new Random(42);
        int n = 10, k = 1;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
        
        assertEquals(1, centers.length);
        assertTrue(centers[0] >= 0 && centers[0] < n);
    }

    @Test
    public void casLimitKEqualN() {
        Random random = new Random(42);
        int n = 5, k = 5;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
        
        assertEquals(k, centers.length);
        Set<Integer> centerSet = new HashSet<>();
        for (int center : centers) {
            centerSet.add(center);
        }
        assertEquals(5, centerSet.size());
    }

    @Test
    public void distanciaZeroEntreTotsPunts() {
        // Cas on tots els punts són idèntics (distància 0)
        BiFunction<Integer, Integer, Double> zeroDistance = (i, j) -> 0.0;
        Random random = new Random(42);
        int n = 8, k = 3;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, zeroDistance, random);
        
        assertEquals(k, centers.length);
        // Ha de retornar centres únics malgrat la distància zero
        Set<Integer> uniqueCenters = new HashSet<>();
        for (int center : centers) {
            uniqueCenters.add(center);
        }
        assertEquals(k, uniqueCenters.size());
    }

    @Test
    public void distanciaConstantNoZero() {
        // Cas on tots els punts tenen la mateixa distància entre ells
        BiFunction<Integer, Integer, Double> constantDistance = (i, j) -> i.equals(j) ? 0.0 : 5.0;
        Random random = new Random(42);
        int n = 6, k = 3;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, constantDistance, random);
        
        assertEquals(k, centers.length);
        Set<Integer> uniqueCenters = new HashSet<>();
        for (int center : centers) {
            uniqueCenters.add(center);
        }
        assertEquals(k, uniqueCenters.size());
    }

    @Test
    public void distanciaEuclidiana() {
        // Simulem punts en una línia amb distància euclidiana
        BiFunction<Integer, Integer, Double> euclideanDistance = (i, j) -> Math.sqrt(Math.pow(i - j, 2));
        Random random = new Random(42);
        int n = 10, k = 3;
        
        int[] centers = kMeansPlusPlus.initialize(n, k, euclideanDistance, random);
        
        assertEquals(k, centers.length);
        // Verificar que els centres estan distribuïts (no tots consecutius)
        Arrays.sort(centers);
        boolean benDistribuits = true;
        for (int i = 1; i < centers.length; i++) {
            if (centers[i] - centers[i-1] < 1) {
                benDistribuits = false;
                break;
            }
        }
        assertTrue(benDistribuits);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorNZero() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(0, 3, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorNNegatiu() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(-5, 3, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKZero() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(10, 0, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKNegatiu() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(10, -2, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKMajorQueN() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(5, 8, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorDistanceFunctionNull() {
        Random random = new Random(42);
        kMeansPlusPlus.initialize(10, 3, null, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorRandomNull() {
        kMeansPlusPlus.initialize(10, 3, distanceFunction, null);
    }

    @Test
    public void consistenciaAmbDiferentsTamanys() {
        Random random = new Random(42);
        
        // Test amb diferents mides de dataset
        int[] ns = {5, 10, 50, 100};
        int k = 3;
        
        for (int n : ns) {
            if (k <= n) {
                int[] centers = kMeansPlusPlus.initialize(n, k, distanceFunction, random);
                assertEquals(k, centers.length);
                
                // Verificar unicitat
                Set<Integer> uniqueCenters = new HashSet<>();
                for (int center : centers) {
                    uniqueCenters.add(center);
                }
                assertEquals(k, uniqueCenters.size());
            }
        }
    }
}