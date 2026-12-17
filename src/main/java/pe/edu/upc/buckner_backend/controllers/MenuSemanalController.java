package pe.edu.upc.buckner_backend.controllers;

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
@RequestMapping("/api/menus-semanales")
public class MenuSemanalController {
    private final IMenuSemanalService msS;
    private final IUsersService uS;

    public MenuSemanalController(IMenuSemanalService msS, IUsersService uS) {
        this.msS = msS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<MenuSemanalDTO> registrar(@Valid @RequestBody MenuSemanalDTO dto) {
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        Users aprobadoPor = null;
        if (dto.getIdAprobadoPor() != null) {
            aprobadoPor = uS.listId(dto.getIdAprobadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAprobadoPor() + " no existe."));
        }

        MenuSemanal x = new MenuSemanal();
        x.setFechaInicio(dto.getFechaInicio());
        x.setFechaFin(dto.getFechaFin());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setVersion(dto.getVersion());
        x.setGeneradoPor(generadoPor);
        x.setAprobadoPor(aprobadoPor);
        x.setFechaAprobacion(dto.getFechaAprobacion());
        x.setFechaPublicacion(dto.getFechaPublicacion());
        if (x.getEstado() == null) {
            x.setEstado("BORRADOR");
        }
        if (x.getVersion() == null) {
            x.setVersion(1);
        }

        msS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdMenuSemanal())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<MenuSemanalDTO>> listar() {
        return ResponseEntity.ok(msS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuSemanalDTO> buscarId(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<MenuSemanalDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(msS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<MenuSemanalDTO> actualizar(@Valid @RequestBody MenuSemanalDTO dto) {
        MenuSemanal existente = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        Users aprobadoPor = null;
        if (dto.getIdAprobadoPor() != null) {
            aprobadoPor = uS.listId(dto.getIdAprobadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAprobadoPor() + " no existe."));
        }

        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setVersion(dto.getVersion());
        existente.setGeneradoPor(generadoPor);
        existente.setAprobadoPor(aprobadoPor);
        existente.setFechaAprobacion(dto.getFechaAprobacion());
        existente.setFechaPublicacion(dto.getFechaPublicacion());
        if (existente.getEstado() == null) {
            existente.setEstado("BORRADOR");
        }
        if (existente.getVersion() == null) {
            existente.setVersion(1);
        }

        msS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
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
        if (x.getAprobadoPor() != null) {
            dto.setIdAprobadoPor(x.getAprobadoPor().getId());
            dto.setApodoAprobadoPor(x.getAprobadoPor().getApodo());
        }
        dto.setFechaAprobacion(x.getFechaAprobacion());
        dto.setFechaPublicacion(x.getFechaPublicacion());
        return dto;
    }
}
