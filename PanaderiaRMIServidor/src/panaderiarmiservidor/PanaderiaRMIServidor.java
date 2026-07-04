package panaderiarmiservidor;

import servidor.ServidorRMI;

/**
 * Clase principal del proyecto. Delega el arranque al servidor RMI real para
 * mantener separado el punto de entrada de la configuracion de servicios.
 */
public class PanaderiaRMIServidor {

    public static void main(String[] args) {
        try {
            new ServidorRMI().iniciar();
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar el servidor RMI: " + ex.getMessage());
            ex.printStackTrace(System.err);
        }
    }
}
