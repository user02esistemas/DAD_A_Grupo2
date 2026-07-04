package panaderiaapirest;

import http.ApiServer;

/**
 * Punto de entrada de la API REST. La API actua como puente HTTP/JSON hacia
 * los servicios RMI y es el unico backend que deben consumir web y movil.
 */
public class PanaderiaAPIREST {

    public static void main(String[] args) {
        try {
            new ApiServer().start();
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar PanaderiaAPIREST: " + ex.getMessage());
            ex.printStackTrace(System.err);
        }
    }
}
