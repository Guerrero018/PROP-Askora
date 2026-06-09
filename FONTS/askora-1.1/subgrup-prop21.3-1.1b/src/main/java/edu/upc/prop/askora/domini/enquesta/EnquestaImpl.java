package edu.upc.prop.askora.domini.enquesta;

import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.domini.respostes.CjtResposta;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import java.util.function.Function;

/**
 * Implementació de la classe enquesta.
 *
 * <p>La documentació dels mètodes que altres mòduls es troba a {@link Enquesta}.
 * Aquesta classe només conté la seva implementació i la documentació dels mètodes propis.
 * </p>
 *
 * @see Enquesta
 *
 * @author Martí Piris Grau
 */
public class EnquestaImpl implements Enquesta {
    private String titol;
    private String descripcio;
    private LocalDate dataCreacio;
    private final Enquestador creador;
    private final Vector<Pregunta> preguntes;
    private final Vector<CjtResposta> respostes;

    // CONSTRUCTORA
    /**
     * Constructora d'Enquesta. Inicialitza els paràmetres i els conjunts de preguntes i respostes.
     * Assigna la data de creació al moment en què es crea.
     * @param titol Titol de l'enquesta. No pot ser buit
     * @param creador Enquestador que crea l'enquesta
     * @param descripcio Descripció de l'enquesta
     * @throws IllegalArgumentException si el títol és buit
     */
    public EnquestaImpl(String titol, Enquestador creador, String descripcio) {
        this.setTitol(titol);
        this.descripcio = descripcio;
        this.creador = creador;
        this.dataCreacio = LocalDate.now();

        this.preguntes = new Vector<>();
        this.respostes = new Vector<>();
    }

    // GETTERS
    public String getTitol() {
        return titol;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public Enquestador getCreador() { return creador; }

    public LocalDate getDataCreacio() {
        return dataCreacio;
    }

    public float getValoracio() {
        if (respostes.isEmpty())
            throw new ExcEnquestaNoTeRespostes(titol);

        float valoracio = 0;
        for (CjtResposta resposta : respostes) {
            valoracio += resposta.getValoracio();
        }

        return (float) Math.round((valoracio/respostes.size())*10f)/10f;
    }

    public Object[][] getMatriuRespostes() {
        Object[][] matriu = new Object[respostes.size()][preguntes.size()];

        for (int i = 0; i < respostes.size(); ++i) {
            matriu[i] = respostes.get(i).getRespostes();
        }
        return matriu;
    }

    @SuppressWarnings("unchecked")
    public Function<Object[], Double>[] getFuncionsDistLocal() {
        Function<Object[], Double>[] funcions = new Function[preguntes.size()];

        for (int i=0; i<preguntes.size(); ++i) {
            funcions[i] = preguntes.get(i).getFuncioDistLocal();
        }

        return funcions;
    }

    public int[] getTipusPreguntes() {
        int[] tipus = new int[preguntes.size()];

        int i = 0;
        for (Pregunta p : preguntes) {
            tipus[i] = p.getTipusPregunta();
            ++i;
        }
        return tipus;
    }

    // SETTERS
    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public void setTitol(String titol) {
        if (!titol.isEmpty())
            this.titol = titol;
        else
            throw new IllegalArgumentException("El títol d'una enquesta no pot ser buit.");
    }

    public void afegirResposta(CjtResposta cjt) {
        respostes.add(cjt);

        Object[] rr = cjt.getRespostes();

        for (int i = 0; i < rr.length; ++i) {
            preguntes.get(i).actualitzaValors(rr[i]);
        }
    }

    // PREGUNTES
    public void afegirPregunta(String enunciat, String descripcio, boolean obligatoria, String tipus, String[] opcions) {
        preguntes.add(new Pregunta(enunciat, descripcio, obligatoria, tipus, opcions));
    }

    public String getEnunciatPregunta(int index) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        return preguntes.get(index).getEnunciat();
    }

    public String getDescripcioPregunta(int index) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        return preguntes.get(index).getDescripcio();
    }

    public boolean esPreguntaObligatoria(int index) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        return preguntes.get(index).esObligatoria();
    }

    public String[] getOpcionsPregunta(int index) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        return preguntes.get(index).getOpcions();
    }

    public void setEnunciatPregunta(int index, String enunciat) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.get(index).setEnunciat(enunciat);
    }

    public void setDescripcioPregunta(int index, String descripcio) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.get(index).setDescripcio(descripcio);
    }

    public void setPreguntaObligatoria(int index, boolean oblig) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.get(index).setObligatoria(oblig);
    }

    public void setOpcionsPregunta(int index, String[] opcions) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.get(index).setOpcions(opcions);
    }

    public void setTipusPregunta(int index, String tipus, String[] opcions) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.get(index).setTipus(tipus, opcions);
    }

    public void setDataCreacio(java.time.LocalDate data) {
        this.dataCreacio = data;
    }

    public void eliminarPregunta(int index) {
        if (indexInvalid(index))
            throw new ExcIndexNoValid(index);

        preguntes.remove(index);
    }

    // HELPERS
    /**
     * Indica si un índex de pregunta és invàlid (fora dels límits).
     *
     * @param index índex de la pregunta.
     * @return {@code true} si {@code index < 0} o {@code index >= getNumPreguntes()}, altrament {@code false}.
     */
    private boolean indexInvalid(int index) {
        return index < 0 || index >= preguntes.size();
    }

    public int getNumPreguntes() {return preguntes.size();}

    public int getNumRespostes() {
        return respostes.size();
    }

    public boolean teRespostes() {
        return getNumRespostes() > 0;
    }

    public boolean preguntaTeOpcions(int index){ return preguntes.get(index).teOpcions(); }

    public boolean preguntaEsMultiple(int index){ return preguntes.get(index).esMultiple(); }

    public boolean preguntaEsUnicaOrdenada(int index){ return preguntes.get(index).esUnicaOrdenada(); }

    public boolean preguntaEsNumerica(int index){ return preguntes.get(index).esNumerica(); }

    public boolean preguntaEsOberta(int index){ return preguntes.get(index).esOberta(); }

    public String preguntaTipusNom(int index){ return preguntes.get(index).getTipusNom(); }

    public List<CjtResposta> getCjtRespostes(){
        return Collections.unmodifiableList(respostes);
    }
}
