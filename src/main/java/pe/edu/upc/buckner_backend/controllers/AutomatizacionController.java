package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.automatizaciones.AutomatizacionesRedBeca;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

// Ejecuta a mano las tareas automáticas (por ejemplo, cuando Render estuvo dormido).
// Usa las mismas reglas que las tareas programadas y no duplica registros.
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/automatizaciones")
public class AutomatizacionController {
    private final AutomatizacionesRedBeca auto;

    public AutomatizacionController(AutomatizacionesRedBeca auto) {
        this.auto = auto;
    }

    // Aceptación automática de entregas, inicio/fin de delegadas y publicación de menús aprobados
    @PostMapping("/diarias")
    public ResponseEntity<List<String>> diarias() {
        return ResponseEntity.ok(auto.ejecutarDiarias());
    }

    // Ejemplo: POST /api/automatizaciones/rotacion-limpieza?mes=2027-01
    @PostMapping("/rotacion-limpieza")
    public ResponseEntity<List<String>> rotacionLimpieza(@RequestParam String mes) {
        YearMonth ym;
        try {
            ym = YearMonth.parse(mes);
        } catch (DateTimeParseException ex) {
            throw new BusinessException("El mes debe tener el formato AAAA-MM.");
        }
        return ResponseEntity.ok(auto.generarRotacionLimpieza(ym));
    }

    // Ejemplo: POST /api/automatizaciones/rotacion-semanal?tipo=BASURA&semana=2026-12-21
    @PostMapping("/rotacion-semanal")
    public ResponseEntity<List<String>> rotacionSemanal(@RequestParam String tipo, @RequestParam LocalDate semana) {
        if ("COCINA".equalsIgnoreCase(tipo)) {
            return ResponseEntity.ok(auto.generarTurnosCocina(semana));
        }
        if (!"BASURA".equalsIgnoreCase(tipo) && !"COMPRAS".equalsIgnoreCase(tipo)) {
            throw new BusinessException("El tipo debe ser BASURA, COMPRAS o COCINA.");
        }
        return ResponseEntity.ok(auto.generarRotacionSemanal(tipo, semana));
    }
}
