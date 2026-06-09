package edu.upc.prop.askora.clustering;

import static org.junit.Assert.assertEquals;

import edu.upc.prop.askora.domini.clustering.L2Distance;
import org.junit.*;

public class L2DistanceTest {
    private L2Distance euclideanDistance;
    private L2Distance euclideanDistanceNotNormalized;

    @Before
    public void init() {
        euclideanDistance = new L2Distance();
        euclideanDistanceNotNormalized = new L2Distance(false);
    }

    @Test
    public void distanciaVectorsIdentics() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {1.0, 2.0, 3.0};
        
        double result = euclideanDistance.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsIdenticsNotNormalized() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {1.0, 2.0, 3.0};
        
        double result = euclideanDistanceNotNormalized.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorsDiferents() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 6.0, 8.0};
        
        double result = euclideanDistance.d(a, b);
        
        // sqrt((4-1)^2 + (6-2)^2 + (8-3)^2) = sqrt(9 + 16 + 25) = sqrt(50) ≈ 7.071
        // Normalized by dimensions: 7.071 / 3 ≈ 2.357
        assertEquals(2.357, result, 0.001);
    }

    @Test
    public void distanciaVectorsDiferentsNotNormalized() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 6.0, 8.0};
        
        double result = euclideanDistanceNotNormalized.d(a, b);
        
        // sqrt((4-1)^2 + (6-2)^2 + (8-3)^2) = sqrt(9 + 16 + 25) = sqrt(50) ≈ 7.071
        assertEquals(7.071, result, 0.001);
    }

    @Test
    public void distanciaVectorsUnitaris() {
        double[] a = {1.0, 0.0};
        double[] b = {0.0, 1.0};
        
        double result = euclideanDistance.d(a, b);
        
        // sqrt((1-0)^2 + (0-1)^2) = sqrt(1 + 1) = sqrt(2) ≈ 1.414
        // Normalized by dimensions: 1.414 / 2 ≈ 0.707
        assertEquals(0.707, result, 0.001);
    }

    @Test
    public void distanciaVectorsNegatius() {
        double[] a = {-1.0, -2.0};
        double[] b = {1.0, 2.0};
        
        double result = euclideanDistance.d(a, b);
        
        // sqrt((1-(-1))^2 + (2-(-2))^2) = sqrt(4 + 16) = sqrt(20) ≈ 4.472
        // Normalized by dimensions: 4.472 / 2 ≈ 2.236
        assertEquals(2.236, result, 0.001);
    }

    @Test
    public void distanciaVectorDecimals() {
        double[] a = {1.5, 2.7, 3.2};
        double[] b = {1.8, 2.1, 3.9};
        
        double result = euclideanDistance.d(a, b);
        
        // sqrt((1.8-1.5)^2 + (2.1-2.7)^2 + (3.9-3.2)^2) = sqrt(0.09 + 0.36 + 0.49) = sqrt(0.94) ≈ 0.970
        // Normalized by dimensions: 0.970 / 3 ≈ 0.323
        assertEquals(0.323, result, 0.001);
    }

    @Test
    public void distanciaVectorGrans() {
        double[] a = {100.0, 200.0, 300.0};
        double[] b = {101.0, 202.0, 303.0};
        
        double result = euclideanDistance.d(a, b);
        
        // sqrt(1^2 + 2^2 + 3^2) = sqrt(1 + 4 + 9) = sqrt(14) ≈ 3.742
        // Normalized by dimensions: 3.742 / 3 ≈ 1.247
        assertEquals(1.247, result, 0.001);
    }

    @Test
    public void nomClasse() {
        String name = euclideanDistance.name();
        assertEquals("L2Distance", name);
    }

    @Test
    public void distanciaVectorUnaDimensio() {
        double[] a = {5.0};
        double[] b = {8.0};
        
        double result = euclideanDistance.d(a, b);
        
        // Normalized by dimensions: 3.0 / 1 = 3.0
        assertEquals(3.0, result, 0.0001);
    }

    @Test
    public void distanciaVectorZeros() {
        double[] a = {0.0, 0.0, 0.0};
        double[] b = {0.0, 0.0, 0.0};
        
        double result = euclideanDistance.d(a, b);
        
        assertEquals(0.0, result, 0.0001);
    }
}