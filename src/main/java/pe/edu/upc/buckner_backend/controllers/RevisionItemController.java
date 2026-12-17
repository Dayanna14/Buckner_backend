package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.securities.UsuariaActual;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.RevisionItemDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.entities.RevisionItem;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRevisionItemService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/revisiones-item")
public class RevisionItemController {
    private final UsuariaActual usuariaActual;
    private final IRevisionItemService rS;
    private final IEntregaLimpiezaService eS;
    private final IItemRevisionZonaService iS;
    private final ModelMapper modelMapper;

    public RevisionItemController(IRevisionItemService rS, IEntregaLimpiezaService eS, IItemRevisionZonaService iS, ModelMapper modelMapper, UsuariaActual usuariaActual) {
        this.usuariaActual = usuariaActual;
        this.rS = rS;
        this.eS = eS;
        this.iS = iS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<RevisionItemDTO> registrar(@Valid @RequestBody RevisionItemDTO dto) {
        EntregaLimpieza entrega = eS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + dto.getIdEntrega()
                ));

        ItemRevisionZona item = iS.listId(dto.getIdItem())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El ítem de revisión no existe con el id: " + dto.getIdItem()
                ));

        RevisionItem revision = new RevisionItem();
        revision.setCumplido(dto.getCumplido());
        revision.setObservacion(dto.getObservacion());
        revision.setEntrega(entrega);
        revision.setItemRevision(item);

        usuariaActual.exigir(entrega.getRevisora(), "Solo la receptora asignada puede revisar los ítems de esta entrega.");
        rS.insert(revision);

        RevisionItemDTO responseDTO = convertirADTO(revision);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(revision.getIdRevisionItem())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<RevisionItemDTO>> listar() {
        List<RevisionItemDTO> lista = rS.list()
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RevisionItemDTO> buscarId(@PathVariable Long id) {
        RevisionItem revision = rS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La revisión de ítem no existe con el id: " + id
                ));

        return ResponseEntity.ok(convertirADTO(revision));
    }

    @PutMapping
    public ResponseEntity<RevisionItemDTO> actualizar(@Valid @RequestBody RevisionItemDTO dto) {
        RevisionItem revision = rS.listId(dto.getIdRevisionItem())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una revisión de ítem con el id: " + dto.getIdRevisionItem()
                ));

        EntregaLimpieza entrega = eS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + dto.getIdEntrega()
                ));

        ItemRevisionZona item = iS.listId(dto.getIdItem())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El ítem de revisión no existe con el id: " + dto.getIdItem()
                ));

        revision.setCumplido(dto.getCumplido());
        revision.setObservacion(dto.getObservacion());
        revision.setEntrega(entrega);
        revision.setItemRevision(item);

        usuariaActual.exigir(entrega.getRevisora(), "Solo la receptora asignada puede revisar los ítems de esta entrega.");
        rS.update(revision);

        return ResponseEntity.ok(convertirADTO(revision));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        RevisionItem revision = rS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La revisión de ítem no existe con el id: " + id
                ));
        usuariaActual.exigir(revision.getEntrega().getRevisora(), "Solo la receptora asignada puede borrar esta revisión.");
        rS.delete(revision.getIdRevisionItem());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/entrega/{idEntrega}")
    public ResponseEntity<List<RevisionItemDTO>> listarPorEntrega(@PathVariable Long idEntrega) {
        List<RevisionItemDTO> lista = rS.listarPorEntrega(idEntrega)
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    private RevisionItemDTO convertirADTO(RevisionItem revision) {
        RevisionItemDTO dto = modelMapper.map(revision, RevisionItemDTO.class);
        dto.setIdEntrega(revision.getEntrega().getIdEntrega());
        dto.setIdItem(revision.getItemRevision().getIdItem());
        return dto;
    }
}
