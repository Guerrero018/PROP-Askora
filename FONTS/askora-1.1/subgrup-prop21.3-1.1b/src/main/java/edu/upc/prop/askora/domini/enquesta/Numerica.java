package edu.upc.prop.askora.domini.enquesta;

import java.util.Objects;
import java.util.function.Function;

/**
 * Classe que controla els tipus de pregunta numèrica.
 *
 * @author Martí Piris Grau
 */
public class Numerica extends TipusPregunta {
    private Integer max;
    private Integer min;

    private final Function<Object[], Double> calcDistancia = (Object[] vals) -> {
        int val1 = (Objects.equals(vals[0].getClass().getSimpleName(), "Double")) ? Math.toIntExact(Math.round((double) vals[0])) : (int) vals[0];
        int val2 = (Objects.equals(vals[1].getClass().getSimpleName(), "Double")) ? Math.toIntExact(Math.round((double) vals[1])) : (int) vals[1];

        if (max.equals(min)) return 0.d;

        int dif = Math.abs(val1 - val2);

        return (double) dif / (max - min);
    };

    public Numerica() {
        super();
        max = null;
        min = null;
    }

    public Function<Object[], Double> getFuncioDistLocal() {
        return calcDistancia;
    }

    public int getTipusPregunta() { return 1; }

    public void actualitzaValors(Object val) {
        int num = (int) val;

        if (max == null || max < num)
            max = num;

        if (min == null || min > num)
            min = num;
    }
}
