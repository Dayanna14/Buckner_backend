package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.MenuSemanalDTO;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/menus-semanales")
public class MenuSemanalController {
    private final IRestriccionAlimentariaService raS;
    private final IPlatoMenuService pmS;
    private final IMenuSemanalService msS;
    private final IUsersService uS;

    public MenuSemanalController(IMenuSemanalService msS, IUsersService uS, IPlatoMenuService pmS, IRestriccionAlimentariaService raS) {
        this.raS = raS;
        this.pmS = pmS;
        this.msS = msS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<MenuSemanalDTO> registrar(@Valid @RequestBody MenuSemanalDTO dto) {
        if ("APROBADO".equalsIgnoreCase(dto.getEstado()) || "PUBLICADO".equalsIgnoreCase(dto.getEstado())) {
            throw new BusinessException("Un menú nuevo no puede crearse como APROBADO o PUBLICADO.");
        }
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        MenuSemanal x = new MenuSemanal();
        x.setFechaInicio(dto.getFechaInicio());
        x.setFechaFin(dto.getFechaFin());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setVersion(dto.getVersion());
        x.setGeneradoPor(generadoPor);
        x.setFechaPublicacion(dto.getFechaPublicacion());
        x.setPublicadoAutomatico(dto.getPublicadoAutomatico());
        if (x.getEstado() == null) {
            x.setEstado("BORRADOR");
        }
        if (x.getVersion() == null) {
            x.setVersion(1);
        }
        if (x.getPublicadoAutomatico() == null) {
            x.setPublicadoAutomatico(false);
        }

        validarCruceDeMenus(x.getFechaInicio(), x.getFechaFin(), null);
        msS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdMenuSemanal())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<MenuSemanalDTO>> listar() {
        return ResponseEntity.ok(msS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<MenuSemanalDTO> buscarId(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<MenuSemanalDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(msS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<MenuSemanalDTO> actualizar(@Valid @RequestBody MenuSemanalDTO dto) {
        MenuSemanal existente = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        // Un menú APROBADO solo puede pasar a PUBLICADO; uno PUBLICADO ya no se edita.
        // Para corregirlo, se registra una aprobación DEVUELTO en /api/aprobaciones-menu.
        if ("PUBLICADO".equals(existente.getEstado())
                || ("APROBADO".equals(existente.getEstado()) && !"PUBLICADO".equalsIgnoreCase(dto.getEstado()))) {
            throw new BusinessException("El menú está " + existente.getEstado() + " y no se puede modificar sin autorización. "
                    + "Pide que lo devuelvan (aprobación con estado DEVUELTO).");
        }
        if ("APROBADO".equalsIgnoreCase(dto.getEstado()) && !"APROBADO".equals(existente.getEstado())) {
            throw new BusinessException("Para aprobar el menú registra la aprobación en /api/aprobaciones-menu.");
        }

        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setVersion(dto.getVersion());
        existente.setGeneradoPor(generadoPor);
        existente.setFechaPublicacion(dto.getFechaPublicacion());
        existente.setPublicadoAutomatico(dto.getPublicadoAutomatico());
        if (existente.getEstado() == null) {
            existente.setEstado("BORRADOR");
        }
        if (existente.getVersion() == null) {
            existente.setVersion(1);
        }
        if (existente.getPublicadoAutomatico() == null) {
            existente.setPublicadoAutomatico(false);
        }

        validarCruceDeMenus(existente.getFechaInicio(), existente.getFechaFin(), existente.getIdMenuSemanal());
        if ("PUBLICADO".equals(existente.getEstado()) && pmS.listarPorMenu(existente.getIdMenuSemanal()).isEmpty()) {
            throw new BusinessException("No se puede publicar un menú sin platos asignados.");
        }
        if ("PUBLICADO".equals(existente.getEstado()) && raS.contarPendientesPorMenu(existente.getIdMenuSemanal()) > 0) {
            throw new BusinessException("No se puede publicar: hay restricciones alimentarias sin alternativa registrada.");
        }
        msS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
        if ("APROBADO".equals(x.getEstado()) || "PUBLICADO".equals(x.getEstado())) {
            throw new BusinessException("No se puede eliminar un menú " + x.getEstado() + ".");
        }
        msS.delete(x.getIdMenuSemanal());
        return ResponseEntity.noContent().build();
    }

    private MenuSemanalDTO mapToDTO(MenuSemanal x) {
        MenuSemanalDTO dto = new MenuSemanalDTO();
        dto.setIdMenuSemanal(x.getIdMenuSemanal());
        dto.setFechaInicio(x.getFechaInicio());
        dto.setFechaFin(x.getFechaFin());
        dto.setEstado(x.getEstado());
        dto.setVersion(x.getVersion());
        dto.setIdGeneradoPor(x.getGeneradoPor().getId());
        dto.setApodoGeneradoPor(x.getGeneradoPor().getApodo());
        dto.setFechaPublicacion(x.getFechaPublicacion());
        dto.setPublicadoAutomatico(x.getPublicadoAutomatico());
        return dto;
    }

    // No puede haber dos menús semanales con fechas que se crucen
    private void validarCruceDeMenus(java.time.LocalDate inicio, java.time.LocalDate fin, Long idExcluido) {
        boolean cruce = msS.list().stream().anyMatch(m ->
                !m.getIdMenuSemanal().equals(idExcluido)
                        && !m.getFechaInicio().isAfter(fin) && !m.getFechaFin().isBefore(inicio));
        if (cruce) {
            throw new BusinessException("Ya existe un menú semanal que se cruza con las fechas " + inicio + " al " + fin + ".");
        }
    }
}
