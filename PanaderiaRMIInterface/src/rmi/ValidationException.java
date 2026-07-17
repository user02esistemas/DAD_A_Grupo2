package rmi;

import java.rmi.RemoteException;

/** Error de negocio seguro para exponer al cliente sin detalles internos. */
public class ValidationException extends RemoteException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
