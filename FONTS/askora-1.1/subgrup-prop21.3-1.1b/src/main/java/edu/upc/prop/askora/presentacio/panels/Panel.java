package edu.upc.prop.askora.presentacio.panels;

import javax.swing.*;

/**
 * Interfície Panel per forçar que totes les pantalles del programa tenguin un getter del panel de continguts per poder canviar a aquesta pantalla
 *
 * @author Martí Piris Grau
 */
public interface Panel {
    JPanel getContentPane();
}
