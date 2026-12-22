package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.VersionRecetaDTO;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.entities.VersionReceta;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IVersionRecetaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/versiones-receta")
public class VersionRecetaController {
    private final ModelMapper modelMapper;
    private final IPlatoMenuService pmS;
    private final IVersionRecetaService vrS;
    private final IPlatoService pS;

    public VersionRecetaController(IVersionRecetaService vrS, IPlatoService pS, IPlatoMenuService pmS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.pmS = pmS;
        this.vrS = vrS;
        this.pS = pS;
    }

    @PostMapping
    public ResponseEntity<VersionRecetaDTO> registrar(@Valid @RequestBody VersionRecetaDTO dto) {
        Plato plato = pS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("El plato con id " + dto.getIdPlato() + " no existe."));

        if (vrS.existeVersion(dto.getIdPlato(), dto.getVersion(), null)) {
            throw new BusinessException("El plato ya tiene una versión " + dto.getVersion() + ".");
        }

        VersionReceta x = modelMapper.map(dto, VersionReceta.class);
        x.setIdVersion(null); // el front envía id 0 al registrar
        x.setPlato(plato);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        if (x.getEstado() == null) {
            x.setEstado("VIGENTE");
        }

        vrS.insert(x);
        if ("VIGENTE".equals(x.getEstado())) {
            vrS.reemplazarVigentes(plato.getIdPlato(), x.getIdVersion());
        }

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdVersion())
                .toUri();

        VersionRecetaDTO responseDTO = modelMapper.map(x, VersionRecetaDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<VersionRecetaDTO>> listar() {
        List<VersionRecetaDTO> lista = vrS.list()
                .stream()
                .map(versionReceta -> modelMapper.map(versionReceta, VersionRecetaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<VersionRecetaDTO> buscarId(@PathVariable Long id) {
        VersionReceta x = vrS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La versión de receta no existe."));
        VersionRecetaDTO responseDTO = modelMapper.map(x, VersionRecetaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/plato/{idPlato}")
    public ResponseEntity<List<VersionRecetaDTO>> listarPorPlato(@PathVariable Long idPlato) {
        List<VersionRecetaDTO> lista = vrS.listarPorPlato(idPlato)
                .stream()
                .map(versionReceta -> modelMapper.map(versionReceta, VersionRecetaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<VersionRecetaDTO> actualizar(@Valid @RequestBody VersionRecetaDTO dto) {
        VersionReceta existente = vrS.listId(dto.getIdVersion())
                .orElseThrow(() -> new ResourceNotFoundException("La versión de receta con id " + dto.getIdVersion() + " no existe."));

        if ("REEMPLAZADA".equals(existente.getEstado())) {
            throw new BusinessException("Una versión REEMPLAZADA es histórica y no se puede modificar.");
        }

        Plato plato = pS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("El plato con id " + dto.getIdPlato() + " no existe."));

        existente.setPlato(plato);
        existente.setVersion(dto.getVersion());
        existente.setFechaInicio(dto.getFechaInicio());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        if (existente.getEstado() == null) {
            existente.setEstado("VIGENTE");
        }

        if (vrS.existeVersion(plato.getIdPlato(), existente.getVersion(), existente.getIdVersion())) {
            throw new BusinessException("El plato ya tiene una versión " + existente.getVersion() + ".");
        }
        if (pmS.versionUsadaEnMenus(existente.getIdVersion())) {
            throw new BusinessException("La versión " + existente.getVersion() + " ya se usó en menús y no se puede modificar. Crea una nueva versión.");
        }
        vrS.update(existente);
        if ("VIGENTE".equals(existente.getEstado())) {
            vrS.reemplazarVigentes(plato.getIdPlato(), existente.getIdVersion());
        }
        VersionRecetaDTO responseDTO = modelMapper.map(existente, VersionRecetaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        VersionReceta x = vrS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La versión de receta no existe."));
        if ("REEMPLAZADA".equals(x.getEstado())) {
            throw new BusinessException("Una versión REEMPLAZADA es histórica y no se puede eliminar.");
        }
        if (pmS.versionUsadaEnMenus(x.getIdVersion())) {
            throw new BusinessException("La versión " + x.getVersion() + " ya se usó en menús y no se puede eliminar.");
        }
        vrS.delete(x.getIdVersion());
        return ResponseEntity.noContent().build();
    }
}
