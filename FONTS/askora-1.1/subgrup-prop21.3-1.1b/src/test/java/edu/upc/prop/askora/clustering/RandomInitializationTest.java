package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertArrayEquals;

import edu.upc.prop.askora.domini.clustering.RandomInitialization;
import org.junit.*;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RandomInitializationTest {
    private RandomInitialization randomInit;
    private BiFunction<Integer, Integer, Double> distanceFunction;

    @Before
    public void init() {
        randomInit = new RandomInitialization();
        // Funció de distància simple per als tests
        distanceFunction = (i, j) -> Math.abs(i - j) * 1.0;
    }

    @Test
    public void inicialitzacioBasica() {
        Random random = new Random(42);
        int n = 10, k = 3;
        
        int[] centers = randomInit.initialize(n, k, distanceFunction, random);
        
        assertEquals(k, centers.length);
    }

    @Test
    public void centresUnics() {
        Random random = new Random(42);
        int n = 100, k = 50;
        
        int[] centers = randomInit.initialize(n, k, distanceFunction, random);
        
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
        
        int[] centers = randomInit.initialize(n, k, distanceFunction, random);
        
        for (int center : centers) {
            assertTrue(center >= 0 && center < n);
        }
    }

    @Test
    public void reproduibilitat() {
        Random random1 = new Random(123);
        Random random2 = new Random(123);
        int n = 10, k = 3;
        
        int[] centers1 = randomInit.initialize(n, k, distanceFunction, random1);
        int[] centers2 = randomInit.initialize(n, k, distanceFunction, random2);
        
        assertArrayEquals(centers1, centers2);
    }

    @Test
    public void casLimitKEqualN() {
        Random random = new Random(42);
        int n = 5, k = 5;
        
        int[] centers = randomInit.initialize(n, k, distanceFunction, random);
        
        assertEquals(k, centers.length);
        Set<Integer> centerSet = new HashSet<>();
        for (int center : centers) {
            centerSet.add(center);
        }
        assertEquals(5, centerSet.size());
    }

    @Test
    public void casLimitKUn() {
        Random random = new Random(42);
        int n = 10, k = 1;
        
        int[] centers = randomInit.initialize(n, k, distanceFunction, random);
        
        assertEquals(1, centers.length);
        assertTrue(centers[0] >= 0 && centers[0] < n);
    }

    @Test
    public void diferentsSeedsGenerenResultatsDiferents() {
        Random random1 = new Random(123);
        Random random2 = new Random(456);
        int n = 20, k = 5;
        
        int[] centers1 = randomInit.initialize(n, k, distanceFunction, random1);
        int[] centers2 = randomInit.initialize(n, k, distanceFunction, random2);
        
        // És molt probable que siguin diferents amb seeds diferents, pero no és garantit
        boolean sonDiferents = !Arrays.equals(centers1, centers2);
        assertTrue(sonDiferents);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorNZero() {
        Random random = new Random(42);
        randomInit.initialize(0, 3, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorNNegatiu() {
        Random random = new Random(42);
        randomInit.initialize(-5, 3, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKZero() {
        Random random = new Random(42);
        randomInit.initialize(10, 0, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKNegatiu() {
        Random random = new Random(42);
        randomInit.initialize(10, -2, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorKMajorQueN() {
        Random random = new Random(42);
        randomInit.initialize(5, 8, distanceFunction, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorDistanceFunctionNull() {
        Random random = new Random(42);
        randomInit.initialize(10, 3, null, random);
    }

    @Test(expected = IllegalArgumentException.class)
    public void errorRandomNull() {
        randomInit.initialize(10, 3, distanceFunction, null);
    }

    @Test
    public void centresObtingutsDistribucioUniforme() {
        Random random = new Random(42);
        int n = 100, k = 10;
        int numExecutions = 50;
        int[] comptadorSeleccions = new int[n];
        
        // Executar múltiples vegades per veure distribució
        for (int exec = 0; exec < numExecutions; exec++) {
            Random randomExec = new Random(42 + exec);
            int[] centers = randomInit.initialize(n, k, distanceFunction, randomExec);
            for (int center : centers) {
                comptadorSeleccions[center]++;
            }
        }
        
        // Verificar que almenys alguns punts han estat seleccionats
        int puntsSeleccionats = 0;
        for (int count : comptadorSeleccions) {
            if (count > 0) puntsSeleccionats++;
        }
        
        assertTrue(puntsSeleccionats >= k);
    }
}