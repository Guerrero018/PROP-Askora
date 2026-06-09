package edu.upc.prop.askora.domini.enquesta;

import java.util.function.Function;

/**
 * Classe que controla els tipus de pregunta de selecció única i opcions no ordenades.
 *
 * @author Martí Piris Grau
 */
public class UnicaNoOrdenada extends PreguntaAmbOpcions {
    public UnicaNoOrdenada(String[] opcions) { super(opcions); }

    private final Function<Object[], Double> calcDistancia = (Object[] vals) -> {
        String val1 = (String) vals[0];
        String val2 = (String) vals[1];

        return val1.equals(val2) ? 0.0 : 1.0;
    };

    public Function<Object[], Double> getFuncioDistLocal() {
        return calcDistancia;
    }

 }
