package edu.upc.prop.askora.domini.clustering;

import java.util.Random;
import java.util.function.BiFunction;

/**
 * Implementació d'inicialització aleatòria simple per a algoritmes de clustering.
 * 
 * <p>Aquesta estratègia selecciona centres inicials de forma completament aleatòria sense cap consideració sobre la distribució dels punts o les distàncies entre ells.</p>
 * 
 * <p>Tot i que és la implementació més simple, pot ser útil en casos on:</p>
 * <ul>
 * <li>Es vol rapidesa màxima d'inicialització</li>
 * <li>Es realitzen múltiples execucions amb diferents llavors aleatòries</li>
 * <li>El dataset té una distribució molt uniforme</li>
 * <li>Com a baseline per comparar amb altres estratègies</li>
 * </ul>
 * 
 * @author Iu Franquesa Tarte
 */
public class RandomInitialization extends Initialization {

    /**
     * Selecciona centres inicials de forma completament aleatòria.
     * 
     * @param n nombre total de punts en el dataset
     * @param k nombre de centres a seleccionar
     * @param distanceFunction funció de distància (no utilitzada en aquesta implementació)
     * @param random generador de nombres aleatoris
     * @return array amb els índexs dels centres inicials seleccionats aleatòriament
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    @Override
    public int[] initialize(int n, int k, BiFunction<Integer, Integer, Double> distanceFunction, Random random) {
        validateParameters(n, k, distanceFunction, random);

        int[] centers = new int[k];
        boolean[] used = new boolean[n];

        // Seleccionar k punts aleatoris únics
        for (int i = 0; i < k; i++) {
            int candidate;
            do {
                candidate = random.nextInt(n);
            } while (used[candidate]);
            
            centers[i] = candidate;
            used[candidate] = true;
        }

        return centers;
    }
}