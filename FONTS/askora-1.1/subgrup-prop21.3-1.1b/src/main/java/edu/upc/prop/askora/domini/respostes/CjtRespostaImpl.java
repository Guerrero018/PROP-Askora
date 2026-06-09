package edu.upc.prop.askora.domini.respostes;

import edu.upc.prop.askora.domini.enquesta.Enquesta;

import java.util.*;

/**
 * Implementació de la interfície {@link CjtResposta}.
 *
 * <p>Conté totes les respostes d’un usuari concret per a una enquesta determinada.
 * Gestiona l’afegit de noves respostes, el càlcul de la valoració global i
 * permet consultar les respostes individualment.</p>
 *
 * <p>Es garanteix que totes les respostes pertanyen a la mateixa enquesta
 * i al mateix enquestat.</p>
 *
 * @see CjtResposta
 *
 * @author Izan Guerrero Sevilla
 */
public class CjtRespostaImpl implements CjtResposta {
    private Enquesta enquesta;
    private String usernameEnquestat;
    private String titolEnquesta;
    private Vector<Resposta> respostes;
    int valoracioEnquesta;

    //CONSTRUCTORA
    /**
     * Crea un nou conjunt de respostes per a una enquesta i un enquestat.
     *
     * @param enquesta enquesta a la qual pertanyen les respostes
     * @param usernameEnquestat usuari que ha respost
     * @param titolResposta títol de l’enquesta
     */
    public CjtRespostaImpl(Enquesta enquesta, String usernameEnquestat, String titolResposta) {
        this.enquesta = enquesta;
        this.usernameEnquestat = usernameEnquestat;
        this.titolEnquesta = titolResposta;
        this.respostes = new Vector<>();
        this.valoracioEnquesta = 0;
    }

    //GETTERS
    /** {@inheritDoc} */
    @Override
    public String getUsernameEnquestat() {
        return usernameEnquestat;
    }

    /** {@inheritDoc} */
    @Override
    public String getTitolEnquesta() {
        return titolEnquesta;
    }

    /** {@inheritDoc} */
    @Override
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /** {@inheritDoc} */
    @Override
    public boolean esBuida() {
        return respostes.isEmpty();
    }

    /** {@inheritDoc} */
    @Override
    public int getValoracio() {
        return valoracioEnquesta;
    }

    /** {@inheritDoc} */
    @Override
    public Object[] getRespostes(){
        Object[] valors = new Object[respostes.size()];

        for (int i = 0; i < respostes.size(); i++) {
            valors[i] = valorPla(respostes.get(i));
        }

        return valors;
    }

    /** {@inheritDoc} */
    @Override
    public Resposta getResposta(int index) {
        if (index < 0 || index >= respostes.size()) throw new ExcIndexIncorrecte();
        return respostes.get(index);
    }

    //SETTERS
    /** {@inheritDoc} */
    @Override
    public void setValoracioEnquesta(int valor) {
        if (valor < 0 || valor > 5)
            throw new ExcValoracioInvalida();
        this.valoracioEnquesta = valor;
    }

    /** {@inheritDoc} */
    @SuppressWarnings("unchecked")
    @Override
    public void afegirResposta(Object r) {
        switch (r) {
            case Integer i -> respostes.add(new RespostaNumericValue(i));
            case String s -> respostes.add(new RespostaTextValue(s));
            case Vector<?> vector -> respostes.add(new RespostaMultiple((Vector<String>) vector));
            case Resposta resposta -> respostes.add(resposta);
            default ->
                    throw new IllegalArgumentException("Tipus de dada no suportat per a la resposta: " + r.getClass().getSimpleName());
        }
    }

    /**
     * Converteix un objecte de resposta (o un valor intermig) al valor "pla"
     * que farà servir la resta del sistema.
     *
     * <ul>
     *   <li>Les respostes numèriques amb valor -1 es consideren "no contestades" i es
     *   converteixen a {@code null}.</li>
     *   <li>Les respostes múltiples es retornen com a {@link java.util.List} per
     *   facilitar l'exportació a JSON/CSV.</li>
     *   <li>La resta de respostes es retornen tal qual.</li>
     * </ul>
     */
    private static Object valorPla(Object cell) {
        if (cell == null) return null;

        if (cell instanceof Resposta resposta) {
            Object v = resposta.getValor();

            // Múltiples: Vector<String> -> List<String>
            if (v instanceof Vector<?> vector) {
                return new ArrayList<>(vector);
            }

            // Numèrica -1 -> null (no contestada)
            if (v instanceof Number && ((Number) v).intValue() == -1) {
                return null;
            }

            return v;
        }

        // Camí defensiu per si algun cop s'hi passa el valor pla directament.
        if (cell instanceof Vector<?> vector) {
            return new ArrayList<>(vector);
        }
        if (cell instanceof Number && ((Number) cell).intValue() == -1) {
            return null;
        }

        return cell;
    }


}
