package edu.upc.prop.askora.domini.enquesta;

import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.domini.respostes.CjtResposta;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Interfície per a les enquestes, preguntes i els seus tipus.
 *
 * <p>Gestiona la creació, edició i eliminació d'enquestes i de les seves preguntes.
 * En el moment de fer un clustering es comunica amb {@link CjtResposta} per agrupar
 * totes les respostes de l'enquesta en una matriu.</p>
 *
 * <p>Per tal d'assistir en el clustering també pot retornar un array de funcions per calcular les distàncies
 * locals de cada resposta.</p>
 *
 * @author Martí Piris Grau
 */

public interface Enquesta {
    // Getters

    /**
     * Getter del títol de l'enquesta
     * @return títol
     */
    String getTitol();

    /**
     * Getter de la descripció de l'enquesta
     * @return descripció
     */
    String getDescripcio();

    /**
     * Getter de l'enquestador que ha creat l'enquesta
     * @return creador
     */
    Enquestador getCreador();

    /**
     * Getter de la data de creació de l'enquesta.
     * @return dataCreació
     */
    LocalDate getDataCreacio();

    /**
     * Getter de la valoració de l'enquesta.
     * @return Puntuació mitjana de totes les respostes de l'enquesta
     * @throws ExcEnquestaNoTeRespostes si l'enquesta no té respostes
     */
    float getValoracio();

    /**
     * Construeix i retorna una matriu amb totes les respostes enregistrades.
     *
     * <p>Forma de la matriu: {@code [numRespostes][numPreguntes]}.
     * Cada columna correspon a una pregunta de l'enquesta i cada fila correspon a un conjunt de respostes.
     * La cel·la [0][2] és la resposta a la tercera pregunta en la primera resposta enregistrada al sistema.
     * Les posicions sense resposta queden com {@code null}.</p>
     *
     * @return matriu de respostes de mida {@code [getNumRespostes()][getNumPreguntes()]}.
     */
    Object[][] getMatriuRespostes();

    /**
     * Recompila les funcions de càlcul de distància local en un array per al clustering.
     * Cada element correspon a una pregunta i conté la funció que retorna la distància local.
     * @return Array de funcions per calcular les distàncies locals de dues respostes.
     */
    Function<Object[], Double>[] getFuncionsDistLocal();

    /**
     * Crea un array amb tants elements com preguntes tengui l'enquesta.
     * El seu valor depèn del tipus de pregunta d'aquesta forma:
     * <ul>
     *     <li>1 -> Numèrica</li>
     *     <li>2 -> Única</li>
     *     <li>3 -> Múltiple</li>
     *     <li>4 -> Lliure</li>
     * </ul>
     * @return Array amb el tipus de cada pregunta codificat en un número.
     */
    int[] getTipusPreguntes();

    // Setters
    /**
     * Setter per a canviar el títol de l'enquesta
     * @param titol Títol de l'enquesta
     * @throws IllegalArgumentException si el títol és buit.
     */
    void setTitol(String titol);

    /**
     * Setter per a canviar la descripció de l'enquesta
     * @param descripcio Descripció de l'enquesta
     */
    void setDescripcio(String descripcio);

    /**
     * Afegeix un conjunt de respostes a l’enquesta i actualitza les estadístiques/valors
     * derivats de cada pregunta.
     *
     * <p>Procés:
     * <ol>
     *   <li>Afegeix {@code cjt} a la llista interna de respostes.</li>
     *   <li>Itera sobre el vector {@code cjt.getRespostes()} i, per a cada posició {@code i},
     *   obté el valor i invoca {@code preguntes.get(i).actualitzaValors(cell)} per propagar l’efecte en la pregunta corresponent.</li>
     * </ol>
     *
     * <p><strong>Precondicions:</strong>
     * el vector de respostes ha d’estar alineat amb el nombre de preguntes (mateixa mida o menor).
     * Si conté més elements dels que hi ha a {@code preguntes}, es produirà un
     * {@link IndexOutOfBoundsException}.</p>
     *
     * @param cjt conjunt de respostes a afegir (no {@code null}).
     * @throws NullPointerException si {@code cjt} o {@code cjt.getRespostes()} és {@code null}.
     * @throws IndexOutOfBoundsException si la quantitat de respostes excedeix {@code getNumPreguntes()}.
     */
    void afegirResposta(CjtResposta cjt);

    // Operacions preguntes
    /**
     * Operació per crear una nova pregunta. S'afegeix al final de la seqüència de preguntes.
     * @param enunciat Enunciat de la pregunta. No pot ser buit
     * @param descripcio Descripció de la pregunta
     * @param obligatoria Fals si la resposta a aquesta pregunta pot ser buida, Vertader si no ho pot ser
     * @param tipus El tipus de pregunta, que pot ser un dels següents tipus:
     *              <ul>
     *              <li>Numerica</li>
     *              <li>Multiple</li>
     *              <li>UnicaOrdenada</li>
     *              <li>UnicaNoOrdenada</li>
     *              <li>Lliure</li>
     *              </ul>
     * @param opcions Array d'opcions per als tipus de preguntes que presenten opcions.
     *                Ha de tenir almenys dos elements si és de tipus Multiple, UnicaOrdenada, o UnicaNoOrdenada
     * @throws IllegalArgumentException si l'enunciat és buit
     * @throws ExcTipusPreguntaNoExisteix si el tipus no és vàlid
     * @throws ExcPoquesOpcions si el tipus és Multiple, UnicaOrdenada o UnicaNoOrdenada i opcions té menys de 2 elements
     */
    void afegirPregunta(String enunciat, String descripcio, boolean obligatoria, String tipus, String[] opcions);

    /**
     * Getter de l'enunciat d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @return L'enunciat de la pregunta amb l'índex indicat
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    String getEnunciatPregunta(int index);

    /**
     * Getter de la descripció d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @return La descripció de la pregunta amb l'índex indicat
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    String getDescripcioPregunta(int index);

    /**
     * Consulta si una pregunta és obligatoria contestar-la o no.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @return Vertader si és obligatori contestar la pregunta, Fals altrament
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    boolean esPreguntaObligatoria(int index);

    /**
     * Getter de les opcions d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @return Si la pregunta té opcions, array d'almenys 2 opcions de la pregunta amb l'índex indicat.
     * Si no, array buit.
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    String[] getOpcionsPregunta(int index);

    /**
     * Retorna la llista immutables de conjunts de respostes associats a l’enquesta.
     *
     * <p><strong>Nota:</strong> es retorna una vista no modificable (unmodifiable). Per afegir
     * noves respostes, utilitzeu {@link #afegirResposta(CjtResposta)}.</p>
     *
     * @return llista no modificable de {@code CjtResposta}.
     */
    List<CjtResposta> getCjtRespostes();

    /**
     * Setter per a l'enunciat d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @param enunciat El nou enunciat de la pregunta. No pot ser buit
     * @throws ExcIndexNoValid si l'índex està fora de rang
     * @throws IllegalArgumentException si l'enunciat és buit
     */
    void setEnunciatPregunta(int index, String enunciat);

    /**
     * Setter per a la descripció d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @param descripcio La nova descripció de la pregunta.
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    void setDescripcioPregunta(int index, String descripcio);

    /**
     * Setter per a la obligatorietat d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @param oblig La obligatorietat d'una pregunta. Vertader si és obligatoria, Fals altrament
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    void setPreguntaObligatoria(int index, boolean oblig);

    /**
     * Setter per a les opcions d'una pregunta.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @param opcions Array amb les noves opcions. Ha de tenir almenys 2 elements
     * @throws ExcIndexNoValid si l'índex està fora de rang
     * @throws ExcPoquesOpcions si l'array té menys de 2 elements
     * @throws ExcPreguntaNoTeOpcions si la pregunta no té opcions
     */
    void setOpcionsPregunta(int index, String[] opcions);

    /**
     * Setter per canviar el tipus d'una pregunta. No fa res si la pregunta ja és d'aquell tipus.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @param tipus El tipus de pregunta, que pot ser un dels següents tipus:
     *      <ul>
     *      <li>Numerica</li>
     *      <li>Multiple</li>
     *      <li>UnicaOrdenada</li>
     *      <li>UnicaNoOrdenada</li>
     *      <li>Lliure</li>
     *      </ul>
     * @param opcions Array amb les noves opcions.
     *                  Ha de tenir almenys 2 elements si és un tipus de pregunta amb opcions.
     * @throws ExcIndexNoValid si l'índex està fora de rang
     * @throws ExcTipusPreguntaNoExisteix si el tipus no és vàlid
     * @throws ExcPoquesOpcions si el tipus és Multiple, UnicaOrdenada o UnicaNoOrdenada i opcions té menys de 2 elements
     */
    void setTipusPregunta(int index, String tipus, String[] opcions);

    /**
     * Setter per a la data de creació de l'enquesta. S'utilitza per casos particulars en què
     * la data no es carrega correctament des de memòria.
     *
     * @param data Nova data de creació (hauria de ser la data que es guarda en memòria)
     */
    void setDataCreacio(java.time.LocalDate data);

    /**
     * Elimina la pregunta indicada i tota la informació que guarda.
     * @param index L'índex de la pregunta. Ha de ser entre 0 i n-1, n sent el número de preguntes
     * @throws ExcIndexNoValid si l'índex està fora de rang
     */
    void eliminarPregunta(int index);

    // HELPERS

    /**
     * Retorna el nombre de preguntes de l’enquesta.
     * @return nombre de preguntes.
     */
    int getNumPreguntes();

    /**
     * Retorna el nombre de conjunts de respostes enregistrats.
     * @return nombre de respostes.
     */
    int getNumRespostes();

    /**
     * Indica si l’enquesta disposa d’almenys un conjunt de respostes.
     * @return {@code true} si {@code getNumRespostes() > 0}, altrament {@code false}.
     */
    boolean teRespostes();

    /**
     * Indica si la pregunta en la posició {@code index} és d'un tipus que tengui opcions.
     *
     * @param index índex de la pregunta.
     * @return {@code true} si la pregunta té opcions; {@code false} altrament.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    boolean preguntaTeOpcions(int index);

    /**
     * Indica si la pregunta en la posició {@code index} és de resposta múltiple.
     *
     * @param index índex de la pregunta.
     * @return {@code true} si és múltiple; {@code false} en cas contrari.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    boolean preguntaEsMultiple(int index);

    /**
     * Indica si la pregunta en la posició {@code index} és de resposta Unica Ordenada.
     *
     * @param index índex de la pregunta.
     * @return {@code true} si és Unica Ordenada; {@code false} en cas contrari.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    boolean preguntaEsUnicaOrdenada(int index);

    /**
     * Indica si la pregunta en la posició {@code index} és numèrica.
     *
     * @param index índex de la pregunta.
     * @return {@code true} si és numèrica; {@code false} altrament.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    boolean preguntaEsNumerica(int index);

    /**
     * Indica si la pregunta en la posició {@code index} admet resposta oberta (text).
     *
     * @param index índex de la pregunta.
     * @return {@code true} si és oberta; {@code false} altrament.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    boolean preguntaEsOberta(int index);

    /**
     * Retorna el nom del tipus de la pregunta en la posició {@code index} (p. ex.:
     * {@code "Multiple"}, {@code "Numerica"}, {@code "Oberta"}, etc.).
     *
     * @param index índex de la pregunta.
     * @return nom del tipus de pregunta.
     * @throws IndexOutOfBoundsException si {@code index} és fora de rang.
     */
    String preguntaTipusNom(int index);
}
