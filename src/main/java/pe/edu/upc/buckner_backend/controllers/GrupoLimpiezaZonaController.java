package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.GrupoLimpiezaZonaDTO;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaZonaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/grupos-limpieza-zonas")
public class GrupoLimpiezaZonaController {
    private final IGrupoLimpiezaZonaService glzS;
    private final IGrupoLimpiezaService glS;
    private final IZonaService zS;

    public GrupoLimpiezaZonaController(IGrupoLimpiezaZonaService glzS, IGrupoLimpiezaService glS, IZonaService zS) {
        this.glzS = glzS;
        this.glS = glS;
        this.zS = zS;
    }

    @PostMapping
    public ResponseEntity<GrupoLimpiezaZonaDTO> registrar(@Valid @RequestBody GrupoLimpiezaZonaDTO dto) {
        if (glzS.existe(dto.getIdGrupo(), dto.getIdZona())) {
            throw new BusinessException("La zona ya pertenece a ese grupo.");
        }

        GrupoLimpieza grupo = glS.listId(dto.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza con id " + dto.getIdGrupo() + " no existe."));

        Zona zona = zS.listId(dto.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZona() + " no existe."));

        GrupoLimpiezaZona x = new GrupoLimpiezaZona();
        x.setGrupo(grupo);
        x.setZona(zona);

        glzS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGrupoZona())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<GrupoLimpiezaZonaDTO>> listar() {
        return ResponseEntity.ok(glzS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrupoLimpiezaZonaDTO> buscarId(@PathVariable Long id) {
        GrupoLimpiezaZona x = glzS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La zona del grupo no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/grupo/{idGrupo}")
    public ResponseEntity<List<GrupoLimpiezaZonaDTO>> listarPorGrupo(@PathVariable Long idGrupo) {
        return ResponseEntity.ok(glzS.listarPorGrupo(idGrupo).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<GrupoLimpiezaZonaDTO> actualizar(@Valid @RequestBody GrupoLimpiezaZonaDTO dto) {
        GrupoLimpiezaZona existente = glzS.listId(dto.getIdGrupoZona())
                .orElseThrow(() -> new ResourceNotFoundException("La zona del grupo con id " + dto.getIdGrupoZona() + " no existe."));

        GrupoLimpieza grupo = glS.listId(dto.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza con id " + dto.getIdGrupo() + " no existe."));

        Zona zona = zS.listId(dto.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException("La zona con id " + dto.getIdZona() + " no existe."));

        existente.setGrupo(grupo);
        existente.setZona(zona);

        glzS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        GrupoLimpiezaZona x = glzS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La zona del grupo no existe."));
        glzS.delete(x.getIdGrupoZona());
        return ResponseEntity.noContent().build();
    }

    private GrupoLimpiezaZonaDTO mapToDTO(GrupoLimpiezaZona x) {
        GrupoLimpiezaZonaDTO dto = new GrupoLimpiezaZonaDTO();
        dto.setIdGrupoZona(x.getIdGrupoZona());
        dto.setIdGrupo(x.getGrupo().getIdGrupo());
        dto.setIdZona(x.getZona().getIdZona());
        return dto;
    }
}
