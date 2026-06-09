package edu.upc.prop.askora.domini.enquesta;

import java.util.function.Function;

/**
 * Classe abstracta del tipus de pregunta. Conjuntament amb la classe {@link Pregunta}, aquesta classe i les seves subclasses formen un patró Estratègia.
 *
 * @author Martí Piris Grau
 */
public abstract class TipusPregunta {
    /**
     * Constructora comuna de {@link TipusPregunta}.
     */
    public TipusPregunta() {}

    /**
     * Retorna la funció de càlcul de distancies. Si necessita valors addicionals es passen integrats dins la funció
     * @return Funció de càlcul de distancies.
     */
    public abstract Function<Object[], Double> getFuncioDistLocal();

    /**
     * Retorna les opcions de la pregunta. Aquesta funció es sobreescriu si hi ha opcions que retornar.
     * @return Per defecte, es retorna un string buit.
     */
    public String[] getOpcions() {
        return new String[]{};
    }

    /**
     * Retorna el codi del tipus de pregunta.
     * @return El codi del tipus de pregunta.
     */
    public abstract int getTipusPregunta();

    /**
     * Actualitza les opcions del tipus de pregunta.
     * @param opcions El nou conjunt d'opcions. Ha de ser buit en un tipus de pregunta sense opcions i tenir-ne dos o mes en tipus amb opcions.
     * @throws ExcPreguntaNoTeOpcions si opcions no és buit i el tipus de pregunta no té opcions.
     * @throws ExcPoquesOpcions si opcions té menys de dues opcions i el tipus de pregunta té opcions.
     */
    public void setOpcions(String[] opcions) {
        throw new ExcPreguntaNoTeOpcions();
    }

    /**
     * Actualitza els valors que un tipus de pregunta pugui necessitar per calcular les distancies quan s'afegeix una resposta a l'enquesta.
     * <p>Per defecte no fa res, però es sobreescriu si es necessita actualitzar algun valor.</p>
     * @param val El nou valor de la resposta. Ha de ser de tipus vàlid per al tipus de pregunta.
     */
    public void actualitzaValors(Object val) {}
}
