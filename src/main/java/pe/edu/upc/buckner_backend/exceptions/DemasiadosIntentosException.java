package pe.edu.upc.buckner_backend.exceptions;

// Se lanza cuando alguien falla el inicio de sesión demasiadas veces seguidas (respuesta 429)
public class DemasiadosIntentosException extends RuntimeException {
    public DemasiadosIntentosException(String message) {
        super(message);
    }
}
