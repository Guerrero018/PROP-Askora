package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;

import edu.upc.prop.askora.domini.clustering.L1Distance;
import org.junit.*;

public class L1DistanceTest {
    private L1Distance l1Distance;
    private L1Distance l1DistanceNoNormalized;

    @Before
    public void init() {
        l1Distance = new L1Distance();
        l1DistanceNoNormalized = new L1Distance(false);
    }

    @Test
    public void distanciaVectorsIdentics() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {1.0, 2.0, 3.0};
        
        double result = l1Distance.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsIdenticsSenseNormalitzar() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {1.0, 2.0, 3.0};
        
        double result = l1DistanceNoNormalized.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsDiferentsNormalitzat() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 6.0, 8.0};
        
        double result = l1Distance.d(a, b);
        
        // |4-1| + |6-2| + |8-3| = 3 + 4 + 5 = 12
        // Normalitzat: 12/3 = 4.0
        assertEquals(4.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsDiferentsSenseNormalitzar() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 6.0, 8.0};
        
        double result = l1DistanceNoNormalized.d(a, b);
        
        // |4-1| + |6-2| + |8-3| = 3 + 4 + 5 = 12
        assertEquals(12.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsUnitaris() {
        double[] a = {1.0, 0.0};
        double[] b = {0.0, 1.0};
        
        double result = l1Distance.d(a, b);
        
        // |0-1| + |1-0| = 1 + 1 = 2
        // Normalitzat: 2/2 = 1.0
        assertEquals(1.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsNegatius() {
        double[] a = {-1.0, -2.0};
        double[] b = {1.0, 2.0};
        
        double result = l1Distance.d(a, b);
        
        // |1-(-1)| + |2-(-2)| = 2 + 4 = 6
        // Normalitzat: 6/2 = 3.0
        assertEquals(3.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorDecimals() {
        double[] a = {1.5, 2.7, 3.2};
        double[] b = {1.8, 2.1, 3.9};
        
        double result = l1Distance.d(a, b);
        
        // |1.8-1.5| + |2.1-2.7| + |3.9-3.2| = 0.3 + 0.6 + 0.7 = 1.6
        // Normalitzat: 1.6/3 ≈ 0.533
        assertEquals(0.533, result, 0.001);
    }

    @Test
    public void distanciaVectorGrans() {
        double[] a = {100.0, 200.0, 300.0};
        double[] b = {101.0, 202.0, 303.0};
        
        double result = l1Distance.d(a, b);
        
        // |101-100| + |202-200| + |303-300| = 1 + 2 + 3 = 6
        // Normalitzat: 6/3 = 2.0
        assertEquals(2.0, result, 0.0001);
    }

    @Test
    public void nomClasse() {
        String name = l1Distance.name();
        assertEquals("L1Distance", name);
    }

    @Test
    public void distanciaVectorUnaDimensio() {
        double[] a = {5.0};
        double[] b = {8.0};
        
        double result = l1Distance.d(a, b);
        
        // |8-5| = 3, normalitzat: 3/1 = 3.0
        assertEquals(3.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorUnaDimensioSenseNormalitzar() {
        double[] a = {5.0};
        double[] b = {8.0};
        
        double result = l1DistanceNoNormalized.d(a, b);
        
        // |8-5| = 3
        assertEquals(3.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorZeros() {
        double[] a = {0.0, 0.0, 0.0};
        double[] b = {0.0, 0.0, 0.0};
        
        double result = l1Distance.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorMoltDiferents() {
        double[] a = {-10.0, 20.0, -30.0};
        double[] b = {15.0, -5.0, 40.0};
        
        double result = l1Distance.d(a, b);
        
        // |15-(-10)| + |-5-20| + |40-(-30)| = 25 + 25 + 70 = 120
        // Normalitzat: 120/3 = 40.0
        assertEquals(40.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorMoltDiferentsSenseNormalitzar() {
        double[] a = {-10.0, 20.0, -30.0};
        double[] b = {15.0, -5.0, 40.0};
        
        double result = l1DistanceNoNormalized.d(a, b);
        
        // |15-(-10)| + |-5-20| + |40-(-30)| = 25 + 25 + 70 = 120
        assertEquals(120.0, result, 0.0001);
    }
}