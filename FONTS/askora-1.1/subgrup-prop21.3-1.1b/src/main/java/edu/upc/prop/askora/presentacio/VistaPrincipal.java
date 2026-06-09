package edu.upc.prop.askora.presentacio;

import edu.upc.prop.askora.presentacio.panels.Panel;

import javax.swing.*;

/**
 * Classe que renderitza la finestra principal de la capa de presentació.
 * <p>S'encarrega de canviar de pantalla mitjançant {@code JPanel}s</p>
 *
 * @author Martí Piris Grau
 */
public class VistaPrincipal extends JFrame {
    /**
     * Constructora de la classe. Crea una finestra buida amb títol {@code Askora} i el logo com a icona.
     * <p>Es configura perquè en fer clic sobre la creu el programa acabi correctament</p>
     */
    public VistaPrincipal() {
        setTitle("Askora");
        setIconImage(new ImageIcon("assets/logosmall.png").getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    /**
     * Mètode que canvia el contingut de la finestra en canviar de pantalla.
     * Es canvia el tamany de la finestra per adaptar-se al nou contingut i es centra de nou en el monitor.
     * @param p Panell amb el nou contingut en el qual canviar. Ve donat sempre per {@link ControladorPresentacio}
     */
    public void CanviaPanel(Panel p) {
        setContentPane(p.getContentPane());
        pack();
        setLocationRelativeTo(null);
    }
}
