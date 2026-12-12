//Excepción que captura errores y envía mensajes controlados según cada caso.
package cl.duoc.modalidades.dao;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String message) {
        super(message);
    }
}

