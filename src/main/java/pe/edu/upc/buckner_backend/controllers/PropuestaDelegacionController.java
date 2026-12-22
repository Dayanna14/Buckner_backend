package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.DecisionPropuestaDTO;
import pe.edu.upc.buckner_backend.dtos.ElegibleDelegadaDTO;
import pe.edu.upc.buckner_backend.dtos.PropuestaDelegacionDTO;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPropuestaDelegacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

// HU-009, HU-010 y HU-011: elegibles, sorteo de candidata y decisión del equipo técnico.
// El sorteo NO asigna el rol DELEGADA (RN-15): eso ocurre al registrar el período en /api/periodos-delegada.
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/propuestas-delegacion")
public class PropuestaDelegacionController {
    private final ModelMapper modelMapper;
    private final IPropuestaDelegacionService pdS;
    private final IUsersService uS;
    private final UsuariaActual usuariaActual;
    private final SecureRandom azar = new SecureRandom();

    public PropuestaDelegacionController(IPropuestaDelegacionService pdS, IUsersService uS, UsuariaActual usuariaActual, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.pdS = pdS;
        this.uS = uS;
        this.usuariaActual = usuariaActual;
    }

    @GetMapping
    public ResponseEntity<List<PropuestaDelegacionDTO>> listar() {
        List<PropuestaDelegacionDTO> lista = pdS.list()
                .stream()
                .map(propuestaDelegacion -> modelMapper.map(propuestaDelegacion, PropuestaDelegacionDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropuestaDelegacionDTO> buscarId(@PathVariable Long id) {
        PropuestaDelegacion p = pdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la propuesta con el id: " + id));
        PropuestaDelegacionDTO responseDTO = modelMapper.map(p, PropuestaDelegacionDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PropuestaDelegacionDTO>> listarPorEstado(@PathVariable String estado) {
        List<PropuestaDelegacionDTO> lista = pdS.listarPorEstado(estado)
                .stream()
                .map(propuestaDelegacion -> modelMapper.map(propuestaDelegacion, PropuestaDelegacionDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    // HU-009: beneficiarias elegibles; "prioritaria" = todavía no ejerció en la ronda actual
    @GetMapping("/elegibles")
    public ResponseEntity<List<ElegibleDelegadaDTO>> listarElegibles() {
        List<ElegibleDelegadaDTO> lista = pdS.listarElegibles()
                .stream()
                .map(item -> {
                    ElegibleDelegadaDTO dto = new ElegibleDelegadaDTO();
                    dto.setIdUsuario(((Number) item[0]).longValue());
                    dto.setApodo((String) item[1]);
                    dto.setVecesDelegada(((Number) item[2]).intValue());
                    dto.setPrioritaria((Boolean) item[3]);
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    // HU-010: sorteo entre las elegibles, priorizando a quienes menos veces fueron delegadas
    @PostMapping("/sorteo")
    public ResponseEntity<PropuestaDelegacionDTO> sortear(@RequestParam(required = false) String observacion) {
        if (pdS.existeEstado("PENDIENTE")) {
            throw new BusinessException("Ya hay una propuesta PENDIENTE. Apruébala o recházala antes de sortear otra.");
        }
        // Solo entran al sorteo las prioritarias (las que menos veces fueron delegadas)
        List<Object[]> candidatas = pdS.listarElegibles()
                .stream()
                .filter(item -> Boolean.TRUE.equals(item[3]))
                .toList();
        if (candidatas.isEmpty()) {
            throw new BusinessException("No hay beneficiarias elegibles para delegada en este momento.");
        }
        Object[] elegida = candidatas.get(azar.nextInt(candidatas.size()));

        Users candidata = uS.listId(((Number) elegida[0]).longValue())
                .orElseThrow(() -> new ResourceNotFoundException("La candidata no existe."));
        Users admin = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la administradora que pide el sorteo."));

        PropuestaDelegacion p = new PropuestaDelegacion();
        p.setCandidata(candidata);
        p.setFechaPropuesta(LocalDateTime.now());
        p.setEstado("PENDIENTE");
        p.setRegistradoPor(admin);
        p.setObservacion(observacion);
        pdS.insert(p);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/propuestas-delegacion/{id}")
                .buildAndExpand(p.getIdPropuesta())
                .toUri();

        PropuestaDelegacionDTO responseDTO = modelMapper.map(p, PropuestaDelegacionDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    // HU-011: el equipo técnico aprueba o rechaza la candidata
    @PutMapping
    public ResponseEntity<PropuestaDelegacionDTO> decidir(@Valid @RequestBody DecisionPropuestaDTO dto) {
        PropuestaDelegacion p = pdS.listId(dto.getIdPropuesta())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la propuesta con el id: " + dto.getIdPropuesta()));

        String estado = dto.getEstado().toUpperCase();
        if (!estado.equals("APROBADA") && !estado.equals("RECHAZADA")) {
            throw new BusinessException("La decisión debe ser APROBADA o RECHAZADA.");
        }
        if (!"PENDIENTE".equals(p.getEstado())) {
            throw new BusinessException("La propuesta ya fue " + p.getEstado() + " y no se puede volver a decidir.");
        }
        if (estado.equals("RECHAZADA") && (dto.getObservacion() == null || dto.getObservacion().isBlank())) {
            throw new BusinessException("Para rechazar una candidata escribe el motivo en la observación.");
        }

        p.setEstado(estado);
        p.setDecididoPor(dto.getDecididoPor());
        p.setFechaDecision(LocalDateTime.now());
        if (dto.getObservacion() != null) {
            p.setObservacion(dto.getObservacion());
        }
        pdS.update(p);

        PropuestaDelegacionDTO responseDTO = modelMapper.map(p, PropuestaDelegacionDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Solo se puede anular una propuesta que todavía no tiene decisión
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PropuestaDelegacion p = pdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la propuesta con el id: " + id));
        if (!"PENDIENTE".equals(p.getEstado())) {
            throw new BusinessException("Una propuesta " + p.getEstado() + " es parte del historial y no se elimina.");
        }
        pdS.delete(p.getIdPropuesta());
        return ResponseEntity.noContent().build();
    }

}
