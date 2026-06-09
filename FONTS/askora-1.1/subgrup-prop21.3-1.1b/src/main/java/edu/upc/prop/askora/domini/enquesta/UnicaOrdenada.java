package edu.upc.prop.askora.domini.enquesta;

import java.util.Arrays;
import java.util.function.Function;

/**
 * Classe que controla els tipus de pregunta de selecció única i opcions ordenades.
 *
 * @author Martí Piris Grau
 */
public class UnicaOrdenada extends PreguntaAmbOpcions {
    public UnicaOrdenada(String[] opcions) {
        super(opcions);
    }

    private final Function<Object[], Double> calcDistancia = (Object[] vals) -> {
        String val1 = (String) vals[0];
        String val2 = (String) vals[1];

        if (val1.isEmpty()) val1 = opcions[opcions.length/2];
        if (val2.isEmpty()) val2 = opcions[opcions.length/2];

        int dif = Math.abs(Arrays.binarySearch(opcions, val1) - Arrays.binarySearch(opcions, val2));

        return (double) dif / (opcions.length - 1);
    };

    public Function<Object[], Double> getFuncioDistLocal() {
        return calcDistancia;
    }

 }
