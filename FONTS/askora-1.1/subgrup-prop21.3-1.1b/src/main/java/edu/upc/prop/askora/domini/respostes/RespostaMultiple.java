package edu.upc.prop.askora.domini.respostes;

import java.util.*;

/**
 * Representa una resposta múltiple amb un conjunt d'opcions seleccionables.
 * <p>
 * La resposta emmagatzema diversos valors de tipus String dins d'un vector.
 * </p>
 *
 * @author Izan Guerrero Sevilla
 */

public class RespostaMultiple extends Resposta {
    private Vector<String> valors;

    //CONSTRUCTORA
    /**
    * Crea una resposta múltiple buida (sense cap selecció).
    *
    * <p>La col·lecció interna s’inicialitza com un {@link java.util.Vector} buit.</p>
    */
    public RespostaMultiple() {
        this.valors = new Vector<>();
    }

    /**
     * Crea una resposta múltiple a partir d’una col·lecció de cadenes.
     *
     * <p>Es fa una còpia defensiva de la col·lecció rebuda. Si {@code valors} és {@code null},
     * la resposta es crea buida.</p>
     *
     * @param valors col·lecció de valors seleccionats (pot ser {@code null}).
     */
    public RespostaMultiple(Collection<String> valors) {
        this.valors = (valors == null) ? new Vector<>() : new Vector<>(valors);
    }

    /**
     * Crea una resposta múltiple a partir d’un {@link java.util.Vector} de cadenes.
     *
     * <p>Es fa una còpia defensiva del vector rebut. Si {@code valors} és {@code null},
     * la resposta es crea buida.</p>
     *
     * @param valors vector de valors seleccionats (pot ser {@code null}).
     */
    public RespostaMultiple(Vector<String> valors) {
        this.valors = (valors == null) ? new Vector<>() : new Vector<>(valors);
    }

    /**
     * Crea una resposta múltiple amb un conjunt arbitrari de cadenes (varargs).
     *
     * <p>Si {@code values} és {@code null}, la resposta es crea buida. En cas contrari,
     * s’afegeixen totes les cadenes proporcionades.</p>
     *
     * @param values valors seleccionats (pot ser {@code null}).
     */
    public RespostaMultiple(String... values) {
        this.valors = new Vector<>();
        if (values != null) Collections.addAll(this.valors, values);
    }

    //GETTERS
    /**
     * Retorna el conjunt de valors de la resposta múltiple.
     *
     * @return Vector amb els valors seleccionats
     */
    @Override
    public Object getValor() {
        return valors;
    }

    //SETTERS
    /**
     * Assigna el valor de la resposta múltiple admetent diversos formats d’entrada.
     *
     * <p>Conversió i normalització:
     * <ul>
     *   <li>{@code null} ⟶ es buida la col·lecció interna.</li>
     *   <li>{@code Vector&lt;String&gt;} ⟶ còpia defensiva.</li>
     *   <li>{@code Collection&lt;String&gt;} ⟶ còpia defensiva.</li>
     *   <li>{@code Object[]} ⟶ cada element es converteix a text amb
     *       {@link java.util.Objects#toString(Object, String) Objects.toString(o, "")} i s’afegeix.</li>
     *   <li>Qualsevol altre objecte ⟶ es tracta com una única selecció amb {@code valor.toString()}.</li>
     * </ul>
     *
     * <p><strong>Notes:</strong>
     * <ul>
     *   <li>No s’admeten arrays primitius (p. ex. {@code int[]}); només {@code Object[]}.</li>
     *   <li>Per a col·leccions, s’assumeix que els elements ja són {@code String}; no es fa
     *       conversió element a element (l’ús d’altres tipus és responsabilitat del cridador).</li>
     *   <li>Es fan còpies defensives per evitar efectes col·laterals externs.</li>
     * </ul>
     *
     * @param valor valor a assignar; pot ser {@code null}, {@code Vector&lt;String&gt;},
     *              {@code Collection&lt;String&gt;}, {@code Object[]} o un objecte únic.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void setValor(Object valor) {
        if (valor == null) {
            this.valors = new Vector<>();
            return;
        }
        if (valor instanceof Vector) {
            this.valors = new Vector<>((Vector<String>) valor);
            return;
        }
        if (valor instanceof Collection) {
            this.valors = new Vector<>((Collection<String>) valor);
            return;
        }
        if (valor.getClass().isArray()) {
            Object[] arr = (Object[]) valor;
            Vector<String> nou = new Vector<>();
            for (Object o : arr) nou.add(Objects.toString(o, ""));
            this.valors = nou;
            return;
        }
        // Si arriba un sol element “lliure”, el tractem com una única selecció
        this.valors = new Vector<>();
        this.valors.add(valor.toString());
    }
}
