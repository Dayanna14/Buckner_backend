package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AprobacionMenuDTO;
import pe.edu.upc.buckner_backend.entities.AprobacionMenu;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionMenuService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/aprobaciones-menu")
public class AprobacionMenuController {
    private final IPlatoMenuService pmS;
    private final IRestriccionAlimentariaService raS;
    private final IPeriodoDelegadaService pdS;
    private final IAprobacionMenuService amS;
    private final IMenuSemanalService msS;
    private final IUsersService uS;

    public AprobacionMenuController(IAprobacionMenuService amS, IMenuSemanalService msS, IUsersService uS, IPeriodoDelegadaService pdS, IRestriccionAlimentariaService raS, IPlatoMenuService pmS) {
        this.pmS = pmS;
        this.raS = raS;
        this.pdS = pdS;
        this.amS = amS;
        this.msS = msS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AprobacionMenuDTO> registrar(@Valid @RequestBody AprobacionMenuDTO dto) {
        MenuSemanal menuSemanal = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        AprobacionMenu x = new AprobacionMenu();
        x.setMenuSemanal(menuSemanal);
        x.setRegistradoPor(registradoPor);
        x.setFecha(dto.getFecha());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setObservacion(dto.getObservacion());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        if (!"APROBADO".equals(x.getEstado()) && !"DEVUELTO".equals(x.getEstado())) {
            throw new BusinessException("El estado de la aprobación debe ser APROBADO o DEVUELTO.");
        }
        if ("PUBLICADO".equals(menuSemanal.getEstado())) {
            throw new BusinessException("El menú ya está PUBLICADO.");
        }
        if ("APROBADO".equals(x.getEstado()) && pmS.listarPorMenu(menuSemanal.getIdMenuSemanal()).isEmpty()) {
            throw new BusinessException("No se puede aprobar un menú sin platos asignados.");
        }
        if ("APROBADO".equals(x.getEstado()) && raS.contarPendientesPorMenu(menuSemanal.getIdMenuSemanal()) > 0) {
            throw new BusinessException("No se puede aprobar: hay restricciones alimentarias sin alternativa registrada.");
        }

        validarDelegadaEnPeriodo(registradoPor);
        amS.insert(x);

        // APROBADO deja el menú aprobado; DEVUELTO lo regresa a BORRADOR para corregirlo
        menuSemanal.setEstado("APROBADO".equals(x.getEstado()) ? "APROBADO" : "BORRADOR");
        msS.update(menuSemanal);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdAprobacion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AprobacionMenuDTO>> listar() {
        return ResponseEntity.ok(amS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<AprobacionMenuDTO> buscarId(@PathVariable Long id) {
        AprobacionMenu x = amS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/menu/{idMenuSemanal}")
    public ResponseEntity<List<AprobacionMenuDTO>> listarPorMenu(@PathVariable Long idMenuSemanal) {
        return ResponseEntity.ok(amS.listarPorMenu(idMenuSemanal).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<AprobacionMenuDTO> actualizar(@Valid @RequestBody AprobacionMenuDTO dto) {
        AprobacionMenu existente = amS.listId(dto.getIdAprobacion())
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú con id " + dto.getIdAprobacion() + " no existe."));

        MenuSemanal menuSemanal = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        existente.setMenuSemanal(menuSemanal);
        existente.setRegistradoPor(registradoPor);
        existente.setFecha(dto.getFecha());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        validarDelegadaEnPeriodo(registradoPor);
        amS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AprobacionMenu x = amS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú no existe."));
        amS.delete(x.getIdAprobacion());
        return ResponseEntity.noContent().build();
    }

    private AprobacionMenuDTO mapToDTO(AprobacionMenu x) {
        AprobacionMenuDTO dto = new AprobacionMenuDTO();
        dto.setIdAprobacion(x.getIdAprobacion());
        dto.setIdMenuSemanal(x.getMenuSemanal().getIdMenuSemanal());
        dto.setIdRegistradoPor(x.getRegistradoPor().getId());
        dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        dto.setFecha(x.getFecha());
        dto.setEstado(x.getEstado());
        dto.setObservacion(x.getObservacion());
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
