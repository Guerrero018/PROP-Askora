package edu.upc.prop.askora.domini.respostes;

/**
 * Representa una resposta textual lliure.
 * <p>
 * La resposta conté un únic valor de tipus String.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */
public class RespostaTextValue extends Resposta {
    private String valor;

    //CONSTRUCTORA
    /**
     * Crea una resposta textual amb el valor indicat.
     *
     * @param valor Text de la resposta
     */
    public RespostaTextValue(String valor) {
        this.valor = valor;
    }

    //GETTERS
    /**
     * Retorna el valor textual de la resposta.
     *
     * @return Text de la resposta
     */
    @Override
    public Object getValor() {
        return valor;
    }

    //SETTERS
    /**
     * Estableix un nou valor textual per a la resposta.
     *
     * @param valor Nou text de la resposta
     */
    public void setValor(Object valor) {
        this.valor = (String) valor;
    }
}
