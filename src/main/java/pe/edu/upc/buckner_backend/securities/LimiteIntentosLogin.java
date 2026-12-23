package pe.edu.upc.buckner_backend.securities;

import org.springframework.stereotype.Component;
import pe.edu.upc.buckner_backend.exceptions.DemasiadosIntentosException;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Frena a quien prueba contraseñas: después de 5 intentos fallidos con el mismo usuario
// (o 20 desde la misma conexión) hay que esperar 15 minutos. Se guarda en memoria:
// si el servidor se reinicia, el contador vuelve a cero.
@Component
public class LimiteIntentosLogin {
    private static final int MAX_POR_USUARIO = 5;
    private static final int MAX_POR_IP = 20;
    private static final Duration ESPERA = Duration.ofMinutes(15);

    private static class Registro {
        int fallos;
        Instant desde = Instant.now();
    }

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();

    public void revisar(String usuario, String ip) {
        if (bloqueado("u:" + clave(usuario), MAX_POR_USUARIO) || bloqueado("ip:" + ip, MAX_POR_IP)) {
            throw new DemasiadosIntentosException("Demasiados intentos fallidos. Espera 15 minutos e inténtalo de nuevo.");
        }
    }

    public void fallo(String usuario, String ip) {
        sumar("u:" + clave(usuario));
        sumar("ip:" + ip);
    }

    public void exito(String usuario) {
        registros.remove("u:" + clave(usuario));
    }

    private boolean bloqueado(String k, int max) {
        Registro r = registros.get(k);
        if (r == null) {
            return false;
        }
        if (Instant.now().isAfter(r.desde.plus(ESPERA))) {
            registros.remove(k);
            return false;
        }
        return r.fallos >= max;
    }

    private void sumar(String k) {
        registros.compute(k, (key, r) -> {
            if (r == null || Instant.now().isAfter(r.desde.plus(ESPERA))) {
                r = new Registro();
            }
            r.fallos++;
            return r;
        });
        // Limpieza simple para que el mapa no crezca sin fin
        if (registros.size() > 5000) {
            registros.entrySet().removeIf(e -> Instant.now().isAfter(e.getValue().desde.plus(ESPERA)));
        }
    }

    private String clave(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase();
    }
}
