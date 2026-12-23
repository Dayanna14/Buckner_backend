package pe.edu.upc.buckner_backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Ruta pública y liviana para que cron-job.org mantenga despierto el servidor de Render.
// No toca la base de datos (así Neon puede dormir) y no muestra ningún dato.
@RestController
@RequestMapping("/salud")
public class SaludController {

    @GetMapping
    public ResponseEntity<String> salud() {
        return ResponseEntity.ok("ok");
    }
}
