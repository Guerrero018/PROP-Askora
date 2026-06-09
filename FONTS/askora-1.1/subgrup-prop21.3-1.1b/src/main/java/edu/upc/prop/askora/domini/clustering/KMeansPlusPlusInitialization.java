package edu.upc.prop.askora.domini.clustering;

import java.util.Arrays;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Implementació de l'algoritme d'inicialització K-means++.
 * 
 * <p>Aquest algoritme selecciona centres inicials de manera intel·ligent per millorar la convergència i qualitat del clustering. La idea principal és:</p>
 * <ul>
 * <li>Seleccionar el primer centre aleatòriament</li>
 * <li>Per a cada centre subsegüent, seleccionar punts amb probabilitat proporcional al quadrat de la distància al centre més proper ja seleccionat</li>
 * </ul>
 * 
 * <p>Aquesta estratègia tendeix a escampar els centres inicials, evitant la concentració en una sola zona del dataset i millorant la qualitat del clustering final.</p>
 * 
 * @author Iu Franquesa Tarte
 */
public class KMeansPlusPlusInitialization extends Initialization {

    /**
     * Implementa l'algoritme K-means++ per seleccionar centres inicials.
     * 
     * @param n nombre total de punts en el dataset
     * @param k nombre de centres a seleccionar
     * @param distanceFunction funció que calcula la distància entre dos punts
     * @param random generador de nombres aleatoris
     * @return array amb els índexs dels centres inicials seleccionats
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    @Override
    public int[] initialize(int n, int k, BiFunction<Integer, Integer, Double> distanceFunction, Random random) {
        validateParameters(n, k, distanceFunction, random);

        int[] centers = new int[k];
        boolean[] chosen = new boolean[n];

        // Primer centre: selecció aleatòria
        centers[0] = random.nextInt(n);
        chosen[centers[0]] = true;

        // Inicialitzar distàncies mínimes de cada punt al centre més proper
        double[] minDistances = new double[n];
        Arrays.fill(minDistances, Double.POSITIVE_INFINITY);
        updateMinDistances(n, centers[0], distanceFunction, minDistances);

        // Seleccionar la resta de centres amb K-means++
        for (int centerIndex = 1; centerIndex < k; centerIndex++) {
            int selectedPoint = selectNextCenter(n, chosen, minDistances, random);
            
            centers[centerIndex] = selectedPoint;
            chosen[selectedPoint] = true;
            
            // Actualitzar distàncies mínimes amb el nou centre
            updateMinDistances(n, selectedPoint, distanceFunction, minDistances);
        }

        // Assegurar que tots els centres són únics
        return ensureUniqueIndices(centers, n, k, random);
    }

    /**
     * Actualitza les distàncies mínimes de tots els punts respecte a un nou centre.
     * 
     * @param n nombre total de punts
     * @param newCenter índex del nou centre afegit
     * @param distanceFunction funció de distància
     * @param minDistances array de distàncies mínimes a actualitzar
     */
    private void updateMinDistances(int n, int newCenter, BiFunction<Integer, Integer, Double> distanceFunction, double[] minDistances) {
        for (int i = 0; i < n; i++) {
            if (i == newCenter) {
                minDistances[i] = 0.0;
            } else {
                double distanceToNewCenter = distanceFunction.apply(i, newCenter);
                if (distanceToNewCenter < minDistances[i]) {
                    minDistances[i] = distanceToNewCenter;
                }
            }
        }
    }

    /**
     * Selecciona el següent centre utilitzant selecció proporcional al quadrat de la distància.
     * 
     * @param n nombre total de punts
     * @param chosen array que indica quins punts ja han estat seleccionats
     * @param minDistances distàncies mínimes de cada punt als centres ja seleccionats
     * @param random generador aleatori
     * @return índex del punt seleccionat com a nou centre
     */
    private int selectNextCenter(int n, boolean[] chosen, double[] minDistances, Random random) {
        // Calcular la suma total dels pesos (distància²)
        double totalWeight = 0.0;
        for (int i = 0; i < n; i++) {
            if (!chosen[i]) {
                double weight = minDistances[i] * minDistances[i];
                totalWeight += weight;
            }
        }

        // Cas especial: si tots els punts tenen distància 0 (punts idèntics)
        if (totalWeight == 0.0) {
            return selectRandomUnchosen(n, chosen, random);
        }

        // Selecció proporcional als pesos
        double randomValue = random.nextDouble() * totalWeight;
        double accumulator = 0.0;

        for (int i = 0; i < n; i++) {
            if (chosen[i]) {
                continue;
            }
            
            accumulator += minDistances[i] * minDistances[i];
            if (accumulator >= randomValue) {
                return i;
            }
        }

        // Fallback: seleccionar l'últim punt no escollit (no hauria de passar)
        return selectRandomUnchosen(n, chosen, random);
    }

    /**
     * Selecciona un punt aleatori entre els que encara no han estat escollits.
     * 
     * @param n nombre total de punts
     * @param chosen array que indica quins punts ja han estat seleccionats
     * @param random generador aleatori
     * @return índex d'un punt aleatori no escollit
     */
    private int selectRandomUnchosen(int n, boolean[] chosen, Random random) {
        int selectedPoint;
        do {
            selectedPoint = random.nextInt(n);
        } while (chosen[selectedPoint]);
        return selectedPoint;
    }
}