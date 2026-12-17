package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.HistorialGastoDTO;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.entities.HistorialGasto;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/historial-gastos")
public class HistorialGastoController {
    private final IHistorialGastoService hgS;
    private final IGastoService gS;
    private final IUsersService uS;

    public HistorialGastoController(IHistorialGastoService hgS, IGastoService gS, IUsersService uS) {
        this.hgS = hgS;
        this.gS = gS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<HistorialGastoDTO> registrar(@Valid @RequestBody HistorialGastoDTO dto) {
        Gasto gasto = gS.listId(dto.getIdGasto())
                .orElseThrow(() -> new ResourceNotFoundException("El gasto con id " + dto.getIdGasto() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        HistorialGasto x = new HistorialGasto();
        x.setGasto(gasto);
        x.setAccion(dto.getAccion() == null ? null : dto.getAccion().toUpperCase());
        x.setDetalle(dto.getDetalle());
        x.setUsuario(usuario);
        x.setFecha(dto.getFecha());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        hgS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdHistorialGasto())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<HistorialGastoDTO>> listar() {
        return ResponseEntity.ok(hgS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistorialGastoDTO> buscarId(@PathVariable Long id) {
        HistorialGasto x = hgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El historial de gasto no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/gasto/{idGasto}")
    public ResponseEntity<List<HistorialGastoDTO>> listarPorGasto(@PathVariable Long idGasto) {
        return ResponseEntity.ok(hgS.listarPorGasto(idGasto).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<HistorialGastoDTO> actualizar(@Valid @RequestBody HistorialGastoDTO dto) {
        HistorialGasto existente = hgS.listId(dto.getIdHistorialGasto())
                .orElseThrow(() -> new ResourceNotFoundException("El historial de gasto con id " + dto.getIdHistorialGasto() + " no existe."));

        Gasto gasto = gS.listId(dto.getIdGasto())
                .orElseThrow(() -> new ResourceNotFoundException("El gasto con id " + dto.getIdGasto() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setGasto(gasto);
        existente.setAccion(dto.getAccion() == null ? null : dto.getAccion().toUpperCase());
        existente.setDetalle(dto.getDetalle());
        existente.setUsuario(usuario);
        existente.setFecha(dto.getFecha());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        hgS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        HistorialGasto x = hgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El historial de gasto no existe."));
        hgS.delete(x.getIdHistorialGasto());
        return ResponseEntity.noContent().build();
    }

    private HistorialGastoDTO mapToDTO(HistorialGasto x) {
        HistorialGastoDTO dto = new HistorialGastoDTO();
        dto.setIdHistorialGasto(x.getIdHistorialGasto());
        dto.setIdGasto(x.getGasto().getIdGasto());
        dto.setAccion(x.getAccion());
        dto.setDetalle(x.getDetalle());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setFecha(x.getFecha());
        return dto;
    }
}
