package edu.upc.prop.askora.domini.enquesta;

/**
 * Classe que controla els tipus de pregunta que tenen opcions.
 *
 * @author Martí Piris Grau
 */
public abstract class PreguntaAmbOpcions extends TipusPregunta {
    protected String[] opcions;

    /**
     * Constructora per a una pregunta amb opcions. Comprova que hi hagi almenys dues opcions.
     * @param opcions Conjunt d'opcions per a la pregunta. N'hi ha d'haver almenys dues.
     * @throws ExcPoquesOpcions si s'indiquen menys de dues opcions.
     */
    public PreguntaAmbOpcions(String[] opcions) {
        super();

        setOpcions(opcions);
    }

    /**
     * Retorna les opcions de la pregunta.
     * @return Les opcions de la pregunta. Té almenys dues opcions.
     */
    public String[] getOpcions() {
        return opcions;
    }

    /**
     * Actualitza les opcions del tipus de pregunta.
     * @param opcions El nou conjunt d'opcions. Ha de dos o mes en tipus amb opcions.
     * @throws ExcPoquesOpcions si opcions té menys de dues opcions i el tipus de pregunta té opcions.
     */
    public void setOpcions(String[] opcions) {
        this.opcions = opcions;

        if (opcions.length < 2)
            throw new ExcPoquesOpcions();
    }

    /**
     * Retorna el codi del tipus de pregunta.
     * @return El codi del tipus de pregunta.
     */
    public int getTipusPregunta() { return 2; }
}
