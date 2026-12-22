package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.ICompatibilidadZonaService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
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
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/grupos-limpieza-zonas")
public class GrupoLimpiezaZonaController {
    private final ModelMapper modelMapper;
    private final ICompatibilidadZonaService czS;
    private final IGrupoLimpiezaZonaService glzS;
    private final IGrupoLimpiezaService glS;
    private final IZonaService zS;

    public GrupoLimpiezaZonaController(IGrupoLimpiezaZonaService glzS, IGrupoLimpiezaService glS, IZonaService zS, ICompatibilidadZonaService czS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.czS = czS;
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

        GrupoLimpiezaZona x = modelMapper.map(dto, GrupoLimpiezaZona.class);
        x.setIdGrupoZona(null); // el front envía id 0 al registrar
        x.setGrupo(grupo);
        x.setZona(zona);

        // Una zona no agrupable va sola, y dos zonas marcadas como no permitidas no van en el mismo grupo
        if (glzS.grupoTieneOtrasZonas(grupo.getIdGrupo(), null)) {
            if (Boolean.FALSE.equals(zona.getAgrupable())) {
                throw new BusinessException("La zona " + zona.getNombre() + " no se puede agrupar con otras zonas.");
            }
            List<String> noAgrupables = glzS.zonasNoAgrupables(grupo.getIdGrupo(), null);
            if (!noAgrupables.isEmpty()) {
                throw new BusinessException("El grupo ya tiene la zona " + noAgrupables.get(0) + ", que no se puede agrupar.");
            }
            List<String> incompatibles = glzS.zonasIncompatibles(grupo.getIdGrupo(), zona.getIdZona(), null);
            if (!incompatibles.isEmpty()) {
                throw new BusinessException("Las zonas " + zona.getNombre() + " y " + incompatibles.get(0) + " no son compatibles.");
            }
        }
        glzS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGrupoZona())
                .toUri();

        return ResponseEntity.created(location).body(modelMapper.map(x, GrupoLimpiezaZonaDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<GrupoLimpiezaZonaDTO>> listar() {
        return ResponseEntity.ok(glzS.list().stream().map(grupoLimpiezaZona -> modelMapper.map(grupoLimpiezaZona, GrupoLimpiezaZonaDTO.class)).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<GrupoLimpiezaZonaDTO> buscarId(@PathVariable Long id) {
        GrupoLimpiezaZona x = glzS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La zona del grupo no existe."));
        return ResponseEntity.ok(modelMapper.map(x, GrupoLimpiezaZonaDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/grupo/{idGrupo}")
    public ResponseEntity<List<GrupoLimpiezaZonaDTO>> listarPorGrupo(@PathVariable Long idGrupo) {
        return ResponseEntity.ok(glzS.listarPorGrupo(idGrupo).stream().map(grupoLimpiezaZona -> modelMapper.map(grupoLimpiezaZona, GrupoLimpiezaZonaDTO.class)).toList());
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

        // Una zona no agrupable va sola, y dos zonas marcadas como no permitidas no van en el mismo grupo
        if (glzS.grupoTieneOtrasZonas(grupo.getIdGrupo(), existente.getIdGrupoZona())) {
            if (Boolean.FALSE.equals(zona.getAgrupable())) {
                throw new BusinessException("La zona " + zona.getNombre() + " no se puede agrupar con otras zonas.");
            }
            List<String> noAgrupables = glzS.zonasNoAgrupables(grupo.getIdGrupo(), existente.getIdGrupoZona());
            if (!noAgrupables.isEmpty()) {
                throw new BusinessException("El grupo ya tiene la zona " + noAgrupables.get(0) + ", que no se puede agrupar.");
            }
            List<String> incompatibles = glzS.zonasIncompatibles(grupo.getIdGrupo(), zona.getIdZona(), existente.getIdGrupoZona());
            if (!incompatibles.isEmpty()) {
                throw new BusinessException("Las zonas " + zona.getNombre() + " y " + incompatibles.get(0) + " no son compatibles.");
            }
        }
        glzS.update(existente);
        return ResponseEntity.ok(modelMapper.map(existente, GrupoLimpiezaZonaDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        GrupoLimpiezaZona x = glzS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La zona del grupo no existe."));
        glzS.delete(x.getIdGrupoZona());
        return ResponseEntity.noContent().build();
    }


}
