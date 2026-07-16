package service;

import java.rmi.RemoteException;

/** Evita enviar excepciones de JDBC u otras dependencias internas por RMI. */
final class RemoteExceptionUtil {

    private RemoteExceptionUtil() {
    }

    static RemoteException remote(String message, Exception ex) {
        ex.printStackTrace();
        return new RemoteException(message + " Revise los logs del servidor RMI.");
    }
}
