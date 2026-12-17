package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ContarDTO;
import pe.edu.upc.buckner_backend.dtos.EntregaLimpiezaDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/entregas-limpieza")
public class EntregaLimpiezaController {
    private final IEntregaLimpiezaService eS;
    private final ITurnoService tS;
    private final IUsersService uS;
    private final ModelMapper modelMapper;

    public EntregaLimpiezaController(IEntregaLimpiezaService eS, ITurnoService tS, IUsersService uS, ModelMapper modelMapper) {
        this.eS = eS;
        this.tS = tS;
        this.uS = uS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<EntregaLimpiezaDTO> registrar(@Valid @RequestBody EntregaLimpiezaDTO dto) {
        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + dto.getIdTurno()
                ));

        Users revisora = null;
        if (dto.getIdRevisora() != null) {
            revisora = uS.listId(dto.getIdRevisora())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La revisora no existe con el id: " + dto.getIdRevisora()
                    ));
        }

        EntregaLimpieza entrega = new EntregaLimpieza();
        entrega.setUrlEvidencia(dto.getUrlEvidencia());
        entrega.setComentarioUsuaria(dto.getComentarioUsuaria());
        entrega.setFechaEntrega(dto.getFechaEntrega() != null ? dto.getFechaEntrega() : LocalDateTime.now());
        entrega.setEstadoRevision(dto.getEstadoRevision() != null ? dto.getEstadoRevision() : "PENDIENTE");
        entrega.setObservacionRevision(dto.getObservacionRevision());
        entrega.setFechaRevision(dto.getFechaRevision());
        entrega.setTurno(turno);
        entrega.setRevisora(revisora);
        entrega.setFechaLimiteRevision(dto.getFechaLimiteRevision());
        entrega.setFechaLimiteCorreccion(dto.getFechaLimiteCorreccion());
        entrega.setTipoAceptacion(dto.getTipoAceptacion() != null ? dto.getTipoAceptacion().toUpperCase() : null);
        entrega.setMotivoExcepcion(dto.getMotivoExcepcion());

        eS.insert(entrega);

        EntregaLimpiezaDTO responseDTO = convertirADTO(entrega);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entrega.getIdEntrega())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<EntregaLimpiezaDTO>> listar() {
        List<EntregaLimpiezaDTO> lista = eS.list()
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntregaLimpiezaDTO> buscarId(@PathVariable Long id) {
        EntregaLimpieza entrega = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + id
                ));

        return ResponseEntity.ok(convertirADTO(entrega));
    }

    @PutMapping
    public ResponseEntity<EntregaLimpiezaDTO> actualizar(@Valid @RequestBody EntregaLimpiezaDTO dto) {
        EntregaLimpieza entrega = eS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una entrega de limpieza con el id: " + dto.getIdEntrega()
                ));

        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + dto.getIdTurno()
                ));

        Users revisora = null;
        if (dto.getIdRevisora() != null) {
            revisora = uS.listId(dto.getIdRevisora())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La revisora no existe con el id: " + dto.getIdRevisora()
                    ));
        }

        entrega.setUrlEvidencia(dto.getUrlEvidencia());
        entrega.setComentarioUsuaria(dto.getComentarioUsuaria());
        if (dto.getFechaEntrega() != null) {
            entrega.setFechaEntrega(dto.getFechaEntrega());
        }
        if (dto.getEstadoRevision() != null) {
            entrega.setEstadoRevision(dto.getEstadoRevision());
        }
        entrega.setObservacionRevision(dto.getObservacionRevision());
        entrega.setFechaRevision(dto.getFechaRevision());
        entrega.setTurno(turno);
        entrega.setRevisora(revisora);
        entrega.setFechaLimiteRevision(dto.getFechaLimiteRevision());
        entrega.setFechaLimiteCorreccion(dto.getFechaLimiteCorreccion());
        entrega.setTipoAceptacion(dto.getTipoAceptacion() != null ? dto.getTipoAceptacion().toUpperCase() : null);
        entrega.setMotivoExcepcion(dto.getMotivoExcepcion());

        eS.update(entrega);

        return ResponseEntity.ok(convertirADTO(entrega));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        EntregaLimpieza entrega = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + id
                ));
        eS.delete(entrega.getIdEntrega());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estado")
    public ResponseEntity<List<EntregaLimpiezaDTO>> listarPorEstado(@RequestParam String estadoRevision) {
        List<EntregaLimpiezaDTO> lista = eS.listarPorEstadoRevision(estadoRevision)
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/queries")
    public ResponseEntity<List<ContarDTO>> contarEntregasPorZona() {
        List<ContarDTO> lista = eS.contarEntregasPorZona()
                .stream()
                .map(item -> {
                    ContarDTO dto = new ContarDTO();
                    dto.setName((String) item[0]);
                    dto.setQuantity(((Number) item[1]).intValue());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    private EntregaLimpiezaDTO convertirADTO(EntregaLimpieza entrega) {
        EntregaLimpiezaDTO dto = modelMapper.map(entrega, EntregaLimpiezaDTO.class);
        dto.setIdTurno(entrega.getTurno().getIdTurno());
        if (entrega.getRevisora() != null) {
            dto.setIdRevisora(entrega.getRevisora().getId());
        }
        return dto;
    }
}
