package edu.upc.prop.askora.domini.enquesta;

import java.util.Vector;

/**
 * Classe que emmagatzema una sèrie de plantilles a partir de les quals l'usuari pot crear una enquesta.
 * <p>
 * Les plantilles disposen d'un títol per identificar-les i una sèrie de preguntes. Cada plantilla cobreix una àrea sovint enquestada diferent, com pot ser política o satisfacció d'un producte.
 * <p>
 * El controlador instancia les quatre plantilles i les utilitza per fer-ne una còpia i que l'usuari la pugui modificar com vulgui.
 *
 * @author Martí Piris Grau
 */
public class PlantillaEnquesta {
    private final String titol;
    private final Vector<Pregunta> preguntes;

    /**
     * Creadora de una plantilla d'enquesta. Retorna una plantilla diferent segons l'índex.
     * @param index Índex de la plantilla a escollir. S'ha de complir que {@code 0 <= index <= 4}. Els índexs corresponen a les següents plantilles:
     *              <ul>
     *                  <li>0 -> Enquesta política</li>
     *                  <li>1 -> Enquesta de satisfacció de producte</li>
     *                  <li>2 -> Enquesta hàbits esportius</li>
     *                  <li>3 -> Enquesta de videojocs</li>
     *              </ul>
     * @throws ExcIndexNoValid Si l'índex no és vàlid.
     */
    public PlantillaEnquesta(int index) {
        preguntes = new Vector<>();

        switch (index) {
            case 0:
                this.titol = "Enquesta politica";
                preguntes.add(new Pregunta(
                        "A quin partit vas votar en les anteriors eleccions generals?",
                        "Deixa la pregunta en blanc si no vas votar o vas votar per un partit que no apareix aqui.",
                        false,
                        "UnicaNoOrdenada",
                        new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"}));
                preguntes.add(new Pregunta(
                        "A quin partit consideraries votar en les pròximes eleccions generals si es donessin avui?",
                        "Deixa la pregunta en blanc si no votaries o votaries per un partit que no apareix aqui.",
                        false,
                        "Multiple",
                        new String[]{"PP", "PSOE", "Sumar", "Vox", "Junts", "ERC"}));
                preguntes.add(new Pregunta(
                        "Quina és la teva opinió sobre l'actual govern?",
                        "Opinió sobre l'actual govern de Pedro Sánchez",
                        true,
                        "UnicaOrdenada",
                        new String[]{"Molt negativa", "Negativa", "Indiferent", "Positiva", "Molt positiva"}));
                preguntes.add(new Pregunta(
                        "Quin és el problema del nostre pais que més et preocupa?",
                        "Respon breument sobre el problema que més impacta la teva forma de votar.",
                        true,
                        "Lliure",
                        new String[]{}));
                break;
            case 1:
                this.titol = "Enquesta de satisfaccio de producte";
                preguntes.add(new Pregunta(
                        "Com de satisfet/a estàs amb el producte?",
                        "Indica el grau de satisfacció després d'utilitzar el nostre producte",
                        true,
                        "UnicaOrdenada",
                        new String[]{"Molt poc satisfet", "Poc satisfet", "Indiferent", "Mitjanamet satisfet", "Molt satisfet"}));
                preguntes.add(new Pregunta(
                        "Funciona com esperaves? Quines millores creus que es podrien fer?",
                        "Descriu les formes en les que el producte podria millorar",
                        false,
                        "Lliure",
                        new String[]{}));
                preguntes.add(new Pregunta(
                        "Quin tipus de producte vas obtenir?",
                        "Si has obtingut els dos, selecciona el primer tipus que vas obtenir",
                        true,
                        "UnicaNoOrdenada",
                        new String[]{"Versió estàndard", "Versió premium"}));
                preguntes.add(new Pregunta(
                        "Indica el número de cops al mes que utilitzes el producte.",
                        "Deixa la resposta en blanc si fa menys d'un mes que tens el producte.",
                        false,
                        "Numerica",
                        new String[]{}));
                break;
            case 2:
                this.titol = "Enquesta d'habits esportius";
                preguntes.add(new Pregunta(
                        "Quantes hores a la setmana fas activitat esportiva?",
                        "Activitat esportiva s'entén com activitat física que es requereixi més esforç que caminar",
                        true,
                        "Numerica",
                        new String[]{}));
                preguntes.add(new Pregunta(
                        "A quins d'aquests esports hi jugues o jugaves amb freqüència?",
                        "Deixa en blanc si no recordes jugar a cap d'aquests esports",
                        false,
                        "Multiple",
                        new String[]{"Futbol", "Bàsquet", "Tenis", "Voleibol", "Bàdminton", "Ping pong"}));
                preguntes.add(new Pregunta(
                        "Creus que els teus hàbits son molt saludables o poc saludables?",
                        "Indica la teva percepció sobre els teus hàbits esportius actuals",
                        false,
                        "UnicaOrdenada",
                        new String[]{"Gens saludables", "Poc saludables", "Mitjanament saludables", "Molt saludables"}));
                preguntes.add(new Pregunta(
                        "Quan fa des de l'últim cop que vas anar a una revisió mèdica?",
                        "Deixa la resposta en blanc si no recordes quan va ser",
                        false,
                        "UnicaNoOrdenada",
                        new String[]{"Menys d'una setmana", "Un mes", "Tres mesos", "Sis mesos", "Un any o més"}));
                break;
            case 3:
                this.titol = "Enquesta de videojocs";
                preguntes.add(new Pregunta(
                        "Quantes hores a la setmana jugues a videojocs?",
                        "Fes una estimació segons les vegades que jugues cada setmana",
                        true,
                        "Numerica",
                        new String[]{}));
                preguntes.add(new Pregunta(
                        "A quins dels jocs amb més ventes de la història has jugat?",
                        "Qualsevol versió del joc és vàlida",
                        false,
                        "Multiple",
                        new String[]{"Minecraft", "GTA V", "Wii Sports", "Red Dead Redemption 2", "Mario Kart 8"}));
                preguntes.add(new Pregunta(
                        "Quina és la teva plataforma de preferència per jugar a videojocs?",
                        "Indica la marca en la que juguis o hagis juguat més, no la que tenguis actualment",
                        true,
                        "UnicaNoOrdenada",
                        new String[]{"PC", "Playstation", "Xbox", "Nintendo", "Mòvil"}));
                preguntes.add(new Pregunta(
                        "Quin és el videojoc que has juguat més recentment?",
                        "Deixa la resposta en blanc si no recordes quin és",
                        false,
                        "Lliure",
                        new String[]{}));
                break;
            default:
                throw new ExcIndexNoValid(index);
        }
    }

    /**
     * Retorna el títol de la plantilla.
     * @return El títol de la plantilla.
     */
    public String getTitol() {
        return titol;
    }

    /**
     * Retorna les preguntes de la plantilla.
     * @return Les preguntes de la plantilla.
     */
    public Vector<Pregunta> getPreguntes() {
        return preguntes;
    }

    /**
     * Retorna el número de plantilles disponibles.
     * @return El número de plantilles disponibles.
     */
    public static int size() {
        return 4;
    }
}
