package edu.upc.prop.askora.domini.respostes;

import edu.upc.prop.askora.domini.enquesta.Enquesta;

/**
 * Interfície que defineix el comportament bàsic d’un conjunt de respostes associades a una enquesta.
 *
 * <p>Permet obtenir, afegir i gestionar les respostes d’un enquestat, així com consultar
 * la seva valoració global de l’enquesta.</p>
 *
 * <p>També proporciona accés directe a les respostes individuals i a la informació
 * identificativa de l’enquestat i de l’enquesta.</p>
 *
 * @author Izan Guerrero Sevilla
 */

public interface CjtResposta {
    //GETTERS
    /**
     * Retorna el nom d’usuari de l’enquestat que ha completat l’enquesta.
     * @return nom d’usuari de l’enquestat
     */
    String getUsernameEnquestat();

    /**
     * Retorna el títol de l’enquesta corresponent a aquest conjunt de respostes.
     * @return títol de l’enquesta
     */
    String getTitolEnquesta();

    /**
     * Obté l’objecte {@link Enquesta} associat a aquest conjunt.
     * @return instància d’Enquesta
     */
    Enquesta getEnquesta();

    /**
     * Indica si aquest conjunt de respostes està buit.
     * @return {@code true} si no hi ha respostes, {@code false} altrament
     */
    boolean esBuida();

    /**
     * Retorna la valoració global que l’enquestat ha donat a l’enquesta.
     * @return valoració entre 0 i 5
     */
    int getValoracio();

    /**
     * Retorna totes les respostes com un array d’objectes.
     * @return array d’objectes {@link Resposta}
     */
    Object[] getRespostes();

    /**
     * Obté una resposta pel seu índex dins del conjunt.
     * @param index posició de la resposta
     * @return objecte {@link Resposta} corresponent
     * @throws ExcIndexIncorrecte si l’índex no és vàlid
     */
    Resposta getResposta(int index);

    //SETTERS
    /**
     * Defineix la valoració global que l’enquestat dóna a l’enquesta.
     * @param valor valoració entre 0 i 5
     * @throws ExcValoracioInvalida si el valor està fora de rang
     */
    void setValoracioEnquesta(int valor);

    /**
     * Afegeix una nova resposta al conjunt.
     * @param r objecte {@link Resposta} a afegir
     * @throws ExcRespostaNull si la resposta és {@code null}
     */
    void afegirResposta(Object r);
}
