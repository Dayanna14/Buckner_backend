package pe.edu.upc.buckner_backend.automatizaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Render (plan gratuito) apaga el servidor cuando no hay uso: al despertar se ponen al día las tareas diarias.
// Está aparte para que, si una tarea falla, se deshaga completa y el servidor igual arranque.
@Component
public class InicioRedBeca {

    private static final Logger log = LoggerFactory.getLogger(InicioRedBeca.class);

    private final AutomatizacionesRedBeca auto;

    // Permite apagar la ejecución al iniciar (por ejemplo, en pruebas)
    @Value("${redbeca.automatizaciones.al-iniciar:true}")
    private boolean alIniciarActivo;

    public InicioRedBeca(AutomatizacionesRedBeca auto) {
        this.auto = auto;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void alIniciar() {
        if (!alIniciarActivo) {
            return;
        }
        try {
            auto.ejecutarDiarias();
        } catch (Exception ex) {
            log.warn("No se pudieron ejecutar las tareas diarias al iniciar: {}", ex.getMessage());
        }
    }
}
