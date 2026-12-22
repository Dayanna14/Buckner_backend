package pe.edu.upc.buckner_backend.controllers;

import java.time.YearMonth;
import pe.edu.upc.buckner_backend.automatizaciones.GeneradorGruposLimpieza;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.GrupoLimpiezaDTO;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/grupos-limpieza")
public class GrupoLimpiezaController {
    private final ModelMapper modelMapper;
    private final IGrupoLimpiezaService glS;
    private final GeneradorGruposLimpieza generador;

    public GrupoLimpiezaController(IGrupoLimpiezaService glS, ModelMapper modelMapper, GeneradorGruposLimpieza generador) {
        this.generador = generador;
        this.modelMapper = modelMapper;
        this.glS = glS;
    }

    @PostMapping
    public ResponseEntity<GrupoLimpiezaDTO> registrar(@Valid @RequestBody GrupoLimpiezaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        GrupoLimpieza x = modelMapper.map(dto, GrupoLimpieza.class);
        x.setIdGrupo(null); // el front envía id 0 al registrar

        glS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGrupo())
                .toUri();

        GrupoLimpiezaDTO responseDTO = modelMapper.map(x, GrupoLimpiezaDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<GrupoLimpiezaDTO>> listar() {
        List<GrupoLimpiezaDTO> lista = glS.list()
                .stream()
                .map(grupoLimpieza -> modelMapper.map(grupoLimpieza, GrupoLimpiezaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<GrupoLimpiezaDTO> buscarId(@PathVariable Long id) {
        GrupoLimpieza x = glS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe."));
        GrupoLimpiezaDTO responseDTO = modelMapper.map(x, GrupoLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/vigentes")
    public ResponseEntity<List<GrupoLimpiezaDTO>> listarVigentes() {
        List<GrupoLimpiezaDTO> lista = glS.listarVigentes()
                .stream()
                .map(grupoLimpieza -> modelMapper.map(grupoLimpieza, GrupoLimpiezaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<GrupoLimpiezaDTO> actualizar(@Valid @RequestBody GrupoLimpiezaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        GrupoLimpieza existente = glS.listId(dto.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza con id " + dto.getIdGrupo() + " no existe."));

        existente.setNombre(dto.getNombre());
        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEsfuerzoTotal(dto.getEsfuerzoTotal());

        glS.update(existente);
        GrupoLimpiezaDTO responseDTO = modelMapper.map(existente, GrupoLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        GrupoLimpieza x = glS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe."));
        glS.delete(x.getIdGrupo());
        return ResponseEntity.noContent().build();
    }

    // HU-022 y HU-023: agrupa o separa las zonas según las beneficiarias habilitadas del mes (yyyy-MM).
    // confirmar = false devuelve solo la propuesta; confirmar = true la registra
    @PostMapping("/generar")
    public ResponseEntity<List<GrupoLimpiezaDTO>> generar(@RequestParam String mes,
                                                         @RequestParam(defaultValue = "false") boolean confirmar) {
        if (!mes.matches("\\d{4}-\\d{2}")) {
            throw new BusinessException("El mes debe tener el formato yyyy-MM, por ejemplo 2027-01.");
        }
        List<GrupoLimpiezaDTO> lista = generador.generar(YearMonth.parse(mes), confirmar)
                .stream()
                .map(grupoLimpieza -> modelMapper.map(grupoLimpieza, GrupoLimpiezaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
