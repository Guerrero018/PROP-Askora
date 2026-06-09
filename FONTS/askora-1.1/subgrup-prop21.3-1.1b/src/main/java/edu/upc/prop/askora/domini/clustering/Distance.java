package edu.upc.prop.askora.domini.clustering;

/**
 * Interfície per a calcular la distància entre dos vectors de característiques.
 * <p>
 * Aquesta interfície defineix una única operació fonamental {@code d} que pren dos
 * vectors de doble precisió i retorna un valor que representa la distància entre
 * ells. Les implementacions específiques poden representar distàncies diferents
 * (per exemple, L1, L2, etc.).
 * <p>
 * Les implementacions han d'assumir que els vectors {@code a} i {@code b} tenen la
 * mateixa llargada i que els valors són finits. La distància retornada ha de ser
 * no negativa.
 * 
 * @author Iu Franquesa Tarte
 */
public interface Distance {
    /**
     * Calcula la distància entre dos vectors de característiques.
     *
     * @param a vector de característiques (no nul, mateixa dimensió que {@code b})
     * @param b vector de característiques (no nul, mateixa dimensió que {@code a})
     * @return valor numèric >= 0 que representa la distància entre {@code a} i {@code b}
     */
    double d(double[] a, double[] b);

    /**
     * Retorna el nom de la classe de la implementació de la distància.
     *
     * @return nom simple de la classe (sense paquet)
     */
    default String name() { return this.getClass().getSimpleName(); }
}