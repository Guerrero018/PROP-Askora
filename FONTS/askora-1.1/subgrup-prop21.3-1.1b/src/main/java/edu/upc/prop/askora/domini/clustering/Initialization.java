package edu.upc.prop.askora.domini.clustering;

import java.util.Random;
import java.util.function.BiFunction;

/**
 * Superclase abstracta per a algoritmes d'inicialització de clustering.
 * 
 * <p>Aquesta classe defineix la interfície comuna per a diferents estratègies d'inicialització que poden ser utilitzades per algoritmes de clustering com K-means, K-medoids, etc.</p>
 * <p>Les implementacions concretes han de proporcionar la lògica específica per seleccionar els punts/centroides inicials segons la seva estratègia.</p>
 * 
 * @author Iu Franquesa Tarte
 */
public abstract class Initialization {

    /**
     * Selecciona els índexs dels punts inicials per a l'algoritme de clustering.
     * 
     * @param n nombre total de punts en el dataset
     * @param k nombre de clústers/centres a inicialitzar
     * @param distanceFunction funció de distància entre dos punts (índex i, índex j) -> distància
     * @param random generador de nombres aleatoris per a reproducibilitat
     * @return array amb els índexs dels punts seleccionats com a centres inicials
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    public abstract int[] initialize(int n, int k, BiFunction<Integer, Integer, Double> distanceFunction, Random random);

    /**
     * Validació comuna dels paràmetres d'entrada.
     * 
     * @param n nombre de punts
     * @param k nombre de clústers
     * @param distanceFunction funció de distància
     * @param random generador aleatori
     * @throws IllegalArgumentException si algun paràmetre no és vàlid
     */
    protected void validateParameters(int n, int k, BiFunction<Integer, Integer, Double> distanceFunction, Random random) {
        if (n <= 0) throw new IllegalArgumentException("El nombre de punts (n) ha de ser positiu");
        if (k <= 0) throw new IllegalArgumentException("El nombre de clústers (k) ha de ser positiu");
        if (k > n) throw new IllegalArgumentException("El nombre de clústers (k) no pot ser superior al nombre de punts (n)");
        if (distanceFunction == null) throw new IllegalArgumentException("La funció de distància no pot ser null");
        if (random == null) throw new IllegalArgumentException("El generador aleatori no pot ser null");
    }

    /**
     * Assegura que tots els índexs retornats siguin únics.
     * 
     * @param indices array d'índexs que pot contenir duplicats
     * @param n nombre total de punts disponibles
     * @param k nombre d'índexs únics necessaris
     * @param random generador aleatori per a seleccionar nous índexs si cal
     * @return array amb exactament k índexs únics
     */
    protected int[] ensureUniqueIndices(int[] indices, int n, int k, Random random) {
        // Eliminar duplicats mantenint l'ordre
        int[] uniqueIndices = new int[k];
        boolean[] used = new boolean[n];
        int uniqueCount = 0;

        // Primer, afegir els índexs únics existents
        for (int index : indices) {
            if (!used[index] && uniqueCount < k) {
                uniqueIndices[uniqueCount++] = index;
                used[index] = true;
            }
        }

        // Si necessitem més índexs únics, afegir-los aleatòriament
        while (uniqueCount < k) {
            int candidate = random.nextInt(n);
            if (!used[candidate]) {
                uniqueIndices[uniqueCount++] = candidate;
                used[candidate] = true;
            }
        }

        return uniqueIndices;
    }
}