package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ExcepcionTurnoDTO;
import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IExcepcionTurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/excepciones-turno")
public class ExcepcionTurnoController {
    private final IPeriodoDelegadaService pdS;
    private final IExcepcionTurnoService etS;
    private final ITurnoService tS;
    private final IUsersService uS;

    public ExcepcionTurnoController(IExcepcionTurnoService etS, ITurnoService tS, IUsersService uS, IPeriodoDelegadaService pdS) {
        this.pdS = pdS;
        this.etS = etS;
        this.tS = tS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<ExcepcionTurnoDTO> registrar(@Valid @RequestBody ExcepcionTurnoDTO dto) {
        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException("El turno con id " + dto.getIdTurno() + " no existe."));

        Users sustituta = null;
        if (dto.getIdSustituta() != null) {
            sustituta = uS.listId(dto.getIdSustituta())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdSustituta() + " no existe."));
        }

        Users autorizadoPor = null;
        if (dto.getIdAutorizadoPor() != null) {
            autorizadoPor = uS.listId(dto.getIdAutorizadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAutorizadoPor() + " no existe."));
        }

        ExcepcionTurno x = new ExcepcionTurno();
        x.setTurno(turno);
        x.setSustituta(sustituta);
        x.setMotivo(dto.getMotivo());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setAutorizadoPor(autorizadoPor);
        x.setFechaRegistro(dto.getFechaRegistro());
        if (x.getEstado() == null) {
            x.setEstado("PENDIENTE");
        }
        if (x.getFechaRegistro() == null) {
            x.setFechaRegistro(LocalDateTime.now());
        }

        validarDelegadaEnPeriodo(autorizadoPor);
        etS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdExcepcion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ExcepcionTurnoDTO>> listar() {
        return ResponseEntity.ok(etS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ExcepcionTurnoDTO> buscarId(@PathVariable Long id) {
        ExcepcionTurno x = etS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/turno/{idTurno}")
    public ResponseEntity<List<ExcepcionTurnoDTO>> listarPorTurno(@PathVariable Long idTurno) {
        return ResponseEntity.ok(etS.listarPorTurno(idTurno).stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ExcepcionTurnoDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(etS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<ExcepcionTurnoDTO> actualizar(@Valid @RequestBody ExcepcionTurnoDTO dto) {
        ExcepcionTurno existente = etS.listId(dto.getIdExcepcion())
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno con id " + dto.getIdExcepcion() + " no existe."));

        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException("El turno con id " + dto.getIdTurno() + " no existe."));

        Users sustituta = null;
        if (dto.getIdSustituta() != null) {
            sustituta = uS.listId(dto.getIdSustituta())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdSustituta() + " no existe."));
        }

        Users autorizadoPor = null;
        if (dto.getIdAutorizadoPor() != null) {
            autorizadoPor = uS.listId(dto.getIdAutorizadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAutorizadoPor() + " no existe."));
        }

        existente.setTurno(turno);
        existente.setSustituta(sustituta);
        existente.setMotivo(dto.getMotivo());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setAutorizadoPor(autorizadoPor);
        existente.setFechaRegistro(dto.getFechaRegistro());
        if (existente.getEstado() == null) {
            existente.setEstado("PENDIENTE");
        }
        if (existente.getFechaRegistro() == null) {
            existente.setFechaRegistro(LocalDateTime.now());
        }

        validarDelegadaEnPeriodo(autorizadoPor);
        etS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ExcepcionTurno x = etS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno no existe."));
        etS.delete(x.getIdExcepcion());
        return ResponseEntity.noContent().build();
    }

    private ExcepcionTurnoDTO mapToDTO(ExcepcionTurno x) {
        ExcepcionTurnoDTO dto = new ExcepcionTurnoDTO();
        dto.setIdExcepcion(x.getIdExcepcion());
        dto.setIdTurno(x.getTurno().getIdTurno());
        if (x.getSustituta() != null) {
            dto.setIdSustituta(x.getSustituta().getId());
            dto.setApodoSustituta(x.getSustituta().getApodo());
        }
        dto.setMotivo(x.getMotivo());
        dto.setEstado(x.getEstado());
        if (x.getAutorizadoPor() != null) {
            dto.setIdAutorizadoPor(x.getAutorizadoPor().getId());
            dto.setApodoAutorizadoPor(x.getAutorizadoPor().getApodo());
        }
        dto.setFechaRegistro(x.getFechaRegistro());
        return dto;
    }

    // Si quien aprueba es DELEGADA (y no ADMIN), debe tener un período ACTIVA que incluya hoy
    private void validarDelegadaEnPeriodo(Users u) {
        if (u == null) {
            return;
        }
        List<String> roles = u.getRoles().stream().map(r -> r.getRol().toUpperCase()).toList();
        if (roles.contains("ADMIN") || !roles.contains("DELEGADA")) {
            return;
        }
        java.time.LocalDate hoy = java.time.LocalDate.now();
        boolean vigente = pdS.listarPorUsuario(u.getId()).stream().anyMatch(p ->
                "ACTIVA".equals(p.getEstado()) && !hoy.isBefore(p.getFechaInicio()) && !hoy.isAfter(p.getFechaFin()));
        if (!vigente) {
            throw new BusinessException(u.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
    }
}
