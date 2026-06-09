package edu.upc.prop.askora.domini.enquesta;

import java.util.function.Function;

/**
 * Classe que controla els tipus de pregunta d'escritura lliure.
 *
 * @author Martí Piris Grau
 */
public class Lliure extends TipusPregunta{
    public Lliure() {
        super();
    }

    private final Function<Object[], Double> calcDistancia = (Object[] vals) -> {
        String s1 = vals[0].toString();
        String s2 = vals[1].toString();

        if (s1.isEmpty() ^ s2.isEmpty()) return 1.d;
        else if (s1.isEmpty()) return 0.d;

        int[][] distancies = new int[s1.length()+1][s2.length()+1];
        int cost;

        for (int i=0; i <= s1.length(); ++i) {
            for (int j=0; j <= s2.length(); ++j) {
                if (i == 0) distancies[i][j] = j;
                else if (j == 0) distancies[i][j] = i;
                else {
                    cost = (s1.charAt(i-1) == s2.charAt(j-1)) ? 0 : 1;
                    distancies[i][j] = Math.min(
                            distancies[i-1][j-1] + cost,
                            Math.min(
                                    distancies[i-1][j] + 1,
                                    distancies[i][j-1] + 1
                            )
                    );
                }
            }
        }

        int distLevenshtein = distancies[s1.length()][s2.length()];

        int dif = Math.abs(s1.length() - s2.length());

        return (double) (distLevenshtein - dif) / (Math.max(s1.length(), s2.length()) - dif);
    };

    public Function<Object[], Double> getFuncioDistLocal() {
        return calcDistancia;
    }

    public int getTipusPregunta() { return 4; }
}
