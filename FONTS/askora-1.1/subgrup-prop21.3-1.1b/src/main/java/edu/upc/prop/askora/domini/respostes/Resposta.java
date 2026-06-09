package edu.upc.prop.askora.domini.respostes;

/**
 * Classe abstracta que representa una resposta genèrica.
 * <p>
 * Aquesta classe defineix la classe comuna per a tots els tipus de respostes,
 * establint els mètodes bàsics per obtenir i modificar el valor de la resposta.
 * </p>
 * <p>
 * Les subclasses concretes han de definir el tipus de dada específica que contenen.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */
public abstract class Resposta {
    //GETTERS
    /**
     * Retorna el valor de la resposta.
     * <p>
     * El tipus de l'objecte retornat depèn de la subclass concreta.
     * </p>
     *
     * @return Valor de la resposta
     */
    public abstract Object getValor();

    //SETTERS
    /**
     * Estableix el valor de la resposta.
     * <p>
     * El tipus de l'objecte rebut ha de ser compatible amb el de la subclass concreta.
     * </p>
     *
     * @param valor Nou valor de la resposta
     */
    public abstract void setValor(Object valor);
}
