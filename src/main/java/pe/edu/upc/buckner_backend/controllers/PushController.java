package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.EstadoPushDTO;
import pe.edu.upc.buckner_backend.dtos.SuscripcionPushDTO;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPushService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Avisos al celular: cada usuaria activa los suyos en su propio equipo
@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/push")
public class PushController {
    private final IPushService pS;
    private final IUsersService uS;
    private final UsuariaActual usuariaActual;

    public PushController(IPushService pS, IUsersService uS, UsuariaActual usuariaActual) {
        this.pS = pS;
        this.uS = uS;
        this.usuariaActual = usuariaActual;
    }

    private Users yo() {
        return usuariaActual.obtener().orElseThrow(() -> new ResourceNotFoundException("No se encontró tu usuaria."));
    }

    @GetMapping("/clave")
    public ResponseEntity<Map<String, String>> clave() {
        return ResponseEntity.ok(Map.of("publica", pS.clavePublica()));
    }

    @PostMapping("/suscripcion")
    public ResponseEntity<Void> suscribir(@Valid @RequestBody SuscripcionPushDTO dto) {
        pS.suscribir(yo(), dto.getEndpoint(), dto.getP256dh(), dto.getAuth());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/baja")
    public ResponseEntity<Void> darDeBaja(@Valid @RequestBody SuscripcionPushDTO dto) {
        pS.darDeBaja(yo(), dto.getEndpoint());
        return ResponseEntity.noContent().build();
    }

    // Para que compruebe que sí suena en su celular
    @PostMapping("/prueba")
    public ResponseEntity<Void> prueba() {
        pS.enviar(yo(), "¡Listo! Así te avisará RedBeca", "Tus turnos y los avisos de la casa van a sonar en este celular.", "/inicio", "prueba");
        return ResponseEntity.noContent().build();
    }

    // Quién ya los activó y quién no (para que la delegada o la administración las ayuden)
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/estado")
    public ResponseEntity<List<EstadoPushDTO>> estado() {
        Map<Long, Long> equipos = pS.list().stream()
                .collect(Collectors.groupingBy(s -> s.getUsuario().getId(), Collectors.counting()));
        List<EstadoPushDTO> lista = uS.listarBeneficiariasActivas().stream().map(u -> {
            EstadoPushDTO dto = new EstadoPushDTO();
            dto.setIdUsuario(u.getId());
            dto.setApodoUsuario(u.getApodo());
            dto.setEquipos(equipos.getOrDefault(u.getId(), 0L).intValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(lista);
    }
}
