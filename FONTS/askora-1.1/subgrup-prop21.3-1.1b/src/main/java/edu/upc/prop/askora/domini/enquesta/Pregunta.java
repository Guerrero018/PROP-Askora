package edu.upc.prop.askora.domini.enquesta;

import java.util.function.Function;

/**
 * Classe que guarda la informació de cada pregunta d'una {@link Enquesta}. Cadascuna té associada un tipus, un enunciat, una descripció i si és obligatòria o no.
 *
 * @author Martí Piris Grau
 */
public class Pregunta {
    private String enunciat;
    private String descripcio;
    private boolean obligatoria;
    private TipusPregunta tp;

    /**
     * Constructora d'una nova pregunta.
     * @param enunciat Enunciat de la pregunta. No pot ser buit.
     * @param descripcio Descripció de la pregunta.
     * @param obligatoria Si la pregunta és obligatòria o no.
     * @param tipus El tipus de la pregunta. Ha de ser un tipus vàlid.
     * @param opcions Les opcions per al tipus de pregunta.
     * @throws IllegalArgumentException si el nou enunciat és buit.
     * @throws ExcTipusPreguntaNoExisteix si el tipus de pregunta indicat no és vàlid.
     * @throws ExcPreguntaNoTeOpcions si opcions no és buit i el tipus de pregunta no té opcions.
     * @throws ExcPoquesOpcions si opcions té menys de dues opcions i el tipus de pregunta té opcions.
     */
    public Pregunta(String enunciat, String descripcio, boolean obligatoria, String tipus, String[] opcions) {
        setEnunciat(enunciat);
        this.descripcio = descripcio;
        this.obligatoria = obligatoria;
        setTipus(tipus, opcions);
    }

    /**
     * Retorna la funció de càlcul de distancies per al tipus de pregunta corresponent.
     * @return Funció de càlcul de distancies. Si necessita valors addicionals es passen integrats dins la funció.
     */
    public Function<Object[], Double> getFuncioDistLocal() {
        return tp.getFuncioDistLocal();
    }

    /**
     * Retorna l'enunciat de la pregunta.
     * @return L'enunciat de la pregunta.
     */
    public String getEnunciat() {
        return enunciat;
    }

    /**
     * Retorna la descripció de la pregunta.
     * @return La descripció de la pregunta.
     */
    public String getDescripcio() {
        return descripcio;
    }

    /**
     * Retorna si la pregunta és obligatòria o no.
     * <p> true = obligatòria, false = no obligatòria.
     * @return El valor que indica si la pregunta és obligatòria o no.
     */
    public boolean esObligatoria() {
        return obligatoria;
    }

    /**
     * Retorna les opcions de la pregunta.
     * @return Les opcions de la pregunta. Si és una pregunta sense opcions retorna un array buit.
     */
    public String[] getOpcions() {
        return tp.getOpcions();
    }

    /**
     * Retorna el tipus de pregunta en forma numèrica.
     * @return El codi numèric del tipus de pregunta.
     * @see EnquestaImpl#getTipusPreguntes()
     */
    public int getTipusPregunta() { return tp.getTipusPregunta(); }

    /**
     * Actualitza l'enunciat de la pregunta.
     * @param enunciat El nou valor de l'enunciat. No pot ser buit'.
     * @throws IllegalArgumentException si el nou enunciat és buit.
     */
    public void setEnunciat(String enunciat) {
        if (enunciat.isEmpty()) throw new IllegalArgumentException("L'enunciat d'una pregunta no pot ser buit.");
        this.enunciat = enunciat;
    }

    /**
     * Actualitza la descripció de la pregunta.
     * @param descripcio El nou valor de la descripció.
     */
    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    /**
     * Actualitza si la pregunta és obligatoria o no.
     * @param oblig El nou valor que indica si la pregunta és obligatoria o no.
     * <p>true = obligaròria, false = no obligatòria.
     */
    public void setObligatoria(boolean oblig) {
        this.obligatoria = oblig;
    }

    /**
     * Actualitza les opcions del tipus de pregunta.
     * @param opcions El nou conjunt d'opcions. Ha de ser buit en un tipus de pregunta sense opcions i tenir-ne dos o mes en tipus amb opcions.
     * @throws ExcPreguntaNoTeOpcions si opcions no és buit i el tipus de pregunta no té opcions.
     * @throws ExcPoquesOpcions si opcions té menys de dues opcions i el tipus de pregunta té opcions.
     */
    public void setOpcions(String[] opcions) {
        tp.setOpcions(opcions);
    }

    /**
     * Canvia el tipus de pregunta. Si el tipus té opcions també s'afegeixen les opcions indicades.
     * @param tipus El nou tipus de pregunta. Ha de ser un dels noms vàlids.
     * @param opcions El nou conjunt d'opcions. Ha de ser buit en un tipus de pregunta sense opcions i tenir-ne dos o mes en tipus amb opcions.
     * @throws ExcTipusPreguntaNoExisteix si el tipus de pregunta indicat no és vàlid.
     * @throws ExcPreguntaNoTeOpcions si opcions no és buit i el tipus de pregunta no té opcions.
     * @throws ExcPoquesOpcions si opcions té menys de dues opcions i el tipus de pregunta té opcions.
     */
    public void setTipus(String tipus, String[] opcions) {
        switch (tipus) {
            case "Numerica":
                tp = new Numerica();
                break;
            case "Multiple":
                tp = new Multiple(opcions);
                break;
            case "UnicaOrdenada":
                tp = new UnicaOrdenada(opcions);
                break;
            case "UnicaNoOrdenada":
                tp = new UnicaNoOrdenada(opcions);
                break;
            case "Lliure":
                tp = new Lliure();
                break;
            default:
                throw new ExcTipusPreguntaNoExisteix(tipus);
        }
    }

    /**
     * Actualitza els valors que un tipus de pregunta pugui necessitar per calcular les distancies quan s'afegeix una resposta a l'enquesta.
     * <p>Per exemple, {@link Numerica} necessita el mínim i el màxim de les seves respostes, per tant, es crida aquest mètode per assegurar que aquests valors estan actualitzats dins {@link TipusPregunta}.</p>
     * @param val El nou valor de la resposta. Ha de ser de tipus vàlid per al tipus de pregunta.
     */
    public void actualitzaValors(Object val) {
        tp.actualitzaValors(val);
    }

    /**
     * Retorna el nom del tipus concret de la pregunta segons la seva implementació.
     * <p>Equivalent a {@code tp.getClass().getSimpleName()} i útil per a UI/exportació
     * (p. ex., {@code "Multiple"}, {@code "Numerica"}, {@code "Lliure"}, etc.).</p>
     *
     * @return nom simple de la classe concreta del tipus de pregunta.
     */
    public String getTipusNom() { return tp.getClass().getSimpleName(); }

    /**
     * Indica si la pregunta disposa d’opcions predefinides.
     * <p>Retorna {@code true} quan el tipus implementa {@link PreguntaAmbOpcions}
     * (per exemple, preguntes d’elecció única o múltiple) i {@code false} en la resta.</p>
     *
     * @return {@code true} si la pregunta té opcions; {@code false} altrament.
     */
    public boolean teOpcions() { return (tp instanceof PreguntaAmbOpcions); }

    /**
     * Indica si la pregunta és de selecció múltiple.
     *
     * <p>Retorna {@code true} quan el tipus concret és {@link Multiple}.</p>
     * @return {@code true} si és múltiple; {@code false} en cas contrari.
     */
    public boolean esMultiple() { return (tp instanceof Multiple); }

    /**
     * Indica si la pregunta és de selecció única ordenada.
     *
     * <p>Retorna {@code true} quan el tipus concret és {@link UnicaOrdenada}.</p>
     * @return {@code true} si és una pregunta de selecció única ordenada; {@code false} altrament.
     */
    public boolean esUnicaOrdenada() { return (tp instanceof UnicaOrdenada); }

    /**
     * Indica si la pregunta és numèrica.
     *
     * <p>Retorna {@code true} quan el tipus concret és {@link Numerica}.</p>
     * @return {@code true} si és numèrica; {@code false} altrament.
     */
    public boolean esNumerica() { return (tp instanceof Numerica); }

    /**
     * Indica si la pregunta és oberta (resposta lliure en text).
     *
     * <p>Retorna {@code true} quan el tipus concret és {@link Lliure}.</p>
     * @return {@code true} si és oberta; {@code false} altrament.
     */
    public boolean esOberta() { return (tp instanceof Lliure); }

}
