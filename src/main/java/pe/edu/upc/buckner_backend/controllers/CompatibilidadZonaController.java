package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.CompatibilidadZonaDTO;
import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICompatibilidadZonaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/compatibilidades-zona")
public class CompatibilidadZonaController {
    private final ICompatibilidadZonaService czS;
    private final IZonaService zS;

    public CompatibilidadZonaController(ICompatibilidadZonaService czS, IZonaService zS) {
        this.czS = czS;
        this.zS = zS;
    }

    @PostMapping
    public ResponseEntity<CompatibilidadZonaDTO> registrar(@Valid @RequestBody CompatibilidadZonaDTO dto) {
        if (dto.getIdZonaOrigen().equals(dto.getIdZonaDestino())) {
            throw new BusinessException("Una zona no puede compararse consigo misma.");
        }

        Zona zonaOrigen = zS.listId(dto.getIdZonaOrigen())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZonaOrigen() + " no existe."));

        Zona zonaDestino = zS.listId(dto.getIdZonaDestino())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZonaDestino() + " no existe."));

        CompatibilidadZona x = new CompatibilidadZona();
        x.setZonaOrigen(zonaOrigen);
        x.setZonaDestino(zonaDestino);
        x.setPermitida(dto.getPermitida());

        czS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdCompatibilidad())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<CompatibilidadZonaDTO>> listar() {
        return ResponseEntity.ok(czS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<CompatibilidadZonaDTO> buscarId(@PathVariable Long id) {
        CompatibilidadZona x = czS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La compatibilidad de zonas no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/zona/{idZona}")
    public ResponseEntity<List<CompatibilidadZonaDTO>> listarPorZona(@PathVariable Long idZona) {
        return ResponseEntity.ok(czS.listarPorZona(idZona).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<CompatibilidadZonaDTO> actualizar(@Valid @RequestBody CompatibilidadZonaDTO dto) {
        CompatibilidadZona existente = czS.listId(dto.getIdCompatibilidad())
                .orElseThrow(() -> new ResourceNotFoundException("La compatibilidad de zonas con id " + dto.getIdCompatibilidad() + " no existe."));

        if (dto.getIdZonaOrigen().equals(dto.getIdZonaDestino())) {
            throw new BusinessException("Una zona no puede compararse consigo misma.");
        }

        Zona zonaOrigen = zS.listId(dto.getIdZonaOrigen())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZonaOrigen() + " no existe."));

        Zona zonaDestino = zS.listId(dto.getIdZonaDestino())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZonaDestino() + " no existe."));

        existente.setZonaOrigen(zonaOrigen);
        existente.setZonaDestino(zonaDestino);
        existente.setPermitida(dto.getPermitida());

        czS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CompatibilidadZona x = czS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La compatibilidad de zonas no existe."));
        czS.delete(x.getIdCompatibilidad());
        return ResponseEntity.noContent().build();
    }

    private CompatibilidadZonaDTO mapToDTO(CompatibilidadZona x) {
        CompatibilidadZonaDTO dto = new CompatibilidadZonaDTO();
        dto.setIdCompatibilidad(x.getIdCompatibilidad());
        dto.setIdZonaOrigen(x.getZonaOrigen().getIdZona());
        dto.setIdZonaDestino(x.getZonaDestino().getIdZona());
        dto.setPermitida(x.getPermitida());
        return dto;
    }
}
