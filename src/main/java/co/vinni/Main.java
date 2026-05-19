package co.vinni;

import co.vinni.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación.
 * SwingUtilities.invokeLater garantiza que la UI se crea
 * en el hilo de eventos de Swing (buena práctica).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
