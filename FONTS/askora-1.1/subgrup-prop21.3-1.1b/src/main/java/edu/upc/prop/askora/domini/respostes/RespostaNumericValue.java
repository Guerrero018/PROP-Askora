package edu.upc.prop.askora.domini.respostes;

/**
 * Representa una resposta numèrica.
 * <p>
 * Emmagatzema un valor enter i permet recuperar-lo o modificar-lo.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */
public class RespostaNumericValue extends Resposta {
    private int valor;

    //CONSTRUCTORA
    /**
     * Crea una resposta numèrica amb el valor indicat.
     *
     * @param valor Enter de la resposta
     */
    public RespostaNumericValue(int valor) {
        this.valor = valor;
    }

    //GETTERS
    /**
     * Retorna el valor numèric de la resposta.
     *
     * @return Enter de la resposta
     */
    @Override
    public Object getValor() {
        return valor;
    }

    //SETTERS
    /**
     * Estableix un nou valor numèric per a la resposta.
     *
     * @param valor Nou enter de la resposta
     */
    public void setValor(Object valor) {
        this.valor = (int) valor;
    }
}
