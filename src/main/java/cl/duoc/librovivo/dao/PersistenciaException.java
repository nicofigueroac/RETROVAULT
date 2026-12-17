package cl.duoc.librovivo.dao;

/**
 * Error de almacenamiento o regla de persistencia.
 * Su mensaje se muestra en el área de mensajes de la ventana.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public String getMensajeParaVentana() {
        if (getCause() != null && getCause().getMessage() != null && !getCause().getMessage().isBlank()) {
            return getMessage() + " (" + getCause().getMessage() + ")";
        }
        return getMessage();
    }
}