package edu.upc.prop.askora.domini.clustering;

import java.util.function.Function;

/**
 * Interfície base per a models de clustering amb dades heterogènies.
 * Defineix el contracte 'fit' i exposa utilitats comunes per a dades mixtes.
 * 
 * <p>Aquesta interfície serveix com a contracte comú per a tots els algoritmes
 * de clustering que treballen amb dades heterogènies, garantint una API 
 * consistent entre diferents implementacions.</p>
 * 
 * @author Iu Franquesa Tarte
 */
public interface ClusterModel {

    /**
     * Obté la mètrica de distància global utilitzada pel model.
     * 
     * @return la mètrica de distància configurada
     */
    Distance getDistance();

    /**
     * Obté l'estratègia d'inicialització utilitzada pel model.
     * 
     * @return l'estratègia d'inicialització configurada
     */
    Initialization getInitialization();

    /**
     * Entrena/ajusta el model sobre dades heterogènies amb k clústers (o Elbow Method).
     * 
     * <p>Aquest és el mètode principal que han d'implementar totes les
     * implementacions. Executa l'algoritme de clustering sobre les dades
     * heterogènies proporcionades i retorna un resultat estructurat.</p>
     * 
     * <p>Funcionalitat d'Elbow Method:</p>
     * <p>Si el paràmetre {@code k} és {@code null}, les implementacions han de
     * proporcionar selecció automàtica del nombre òptim de clústers mitjançant
     * l'algoritme Elbow Method. Aquest mètode analitza la qualitat del clustering
     * per diferents valors de K i selecciona automàticament la K òptima basant-se
     * en el punt de màxima curvatura (el "colze") de la corba de qualitat.</p>
     * 
     * @param data matriu de dades heterogènies (n x p) on cada fila és un conjunt de respostes
     * @param k nombre de clústers desitjats (si {@code null}, es determina automàticament)
     * @param localDistances vector de funcions de distància locals normalitzades per cada columna
     * @param imputeNullsForNumeric si és {@code true}, s'imputen els valors nuls en columnes
     *                              numèriques amb la mitjana; si és {@code false}, s'utilitza
     *                              distància màxima
     * @return resultat del clustering amb etiquetes i representants
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    ClusteringResult fit(Object[][] data, Integer k,
                         Function<Object[], Double>[] localDistances,
                         boolean imputeNullsForNumeric);
}