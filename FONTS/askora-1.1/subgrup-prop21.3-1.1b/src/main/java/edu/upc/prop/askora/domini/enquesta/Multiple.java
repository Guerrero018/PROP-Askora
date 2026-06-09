package edu.upc.prop.askora.domini.enquesta;

import java.util.*;
import java.util.function.Function;

/**
 * Classe que controla els tipus de pregunta de selecció múltiple.
 *
 * @author Martí Piris Grau
 */
public class Multiple extends PreguntaAmbOpcions {
    public Multiple(String[] opcions) {
        super(opcions);
    }

    @SuppressWarnings("unchecked")
    private final Function<Object[], Double> calcDistancia = (Object[] vals) -> {
        List<String> val1 = (List<String>) vals[0];
        List<String> val2 = (List<String>) vals[1];

        if (val1.isEmpty() && val2.isEmpty()) return 0.d;

        Set<String> unio = new HashSet<>(val1);
        unio.addAll(val2);
        int n_unio = unio.size();

        int n_interseccio = 0;
        for (String elem : val1) {
            if (val2.contains(elem)) ++n_interseccio;
        }

        return 1 - ((double) n_interseccio / n_unio);
    };

    public int getTipusPregunta() { return 3; }

    public Function<Object[], Double> getFuncioDistLocal() {
        return calcDistancia;
    }

 }
