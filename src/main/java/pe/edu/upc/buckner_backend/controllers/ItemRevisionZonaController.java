package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ItemRevisionZonaDTO;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/items-revision-zona")
public class ItemRevisionZonaController {
    private final IItemRevisionZonaService iS;
    private final IZonaService zS;
    private final ModelMapper modelMapper;

    public ItemRevisionZonaController(IItemRevisionZonaService iS, IZonaService zS, ModelMapper modelMapper) {
        this.iS = iS;
        this.zS = zS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ItemRevisionZonaDTO> registrar(@Valid @RequestBody ItemRevisionZonaDTO dto) {
        Zona zona = zS.listId(dto.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La zona no existe con el id: " + dto.getIdZona()
                ));

        ItemRevisionZona item = new ItemRevisionZona();
        item.setDescripcion(dto.getDescripcion());
        item.setObligatorio(dto.getObligatorio());
        item.setActivo(dto.getActivo());
        item.setZona(zona);

        iS.insert(item);

        ItemRevisionZonaDTO responseDTO = modelMapper.map(item, ItemRevisionZonaDTO.class);
        responseDTO.setIdZona(zona.getIdZona());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(item.getIdItem())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ItemRevisionZonaDTO>> listar() {
        List<ItemRevisionZonaDTO> lista = iS.list()
                .stream()
                .map(item -> {
                    ItemRevisionZonaDTO dto = modelMapper.map(item, ItemRevisionZonaDTO.class);
                    dto.setIdZona(item.getZona().getIdZona());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ItemRevisionZonaDTO> buscarId(@PathVariable Long id) {
        ItemRevisionZona item = iS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El ítem de revisión no existe con el id: " + id
                ));

        ItemRevisionZonaDTO responseDTO = modelMapper.map(item, ItemRevisionZonaDTO.class);
        responseDTO.setIdZona(item.getZona().getIdZona());
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping
    public ResponseEntity<ItemRevisionZonaDTO> actualizar(@Valid @RequestBody ItemRevisionZonaDTO dto) {
        ItemRevisionZona item = iS.listId(dto.getIdItem())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un ítem con el id: " + dto.getIdItem()
                ));

        Zona zona = zS.listId(dto.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una zona con el id: " + dto.getIdZona()
                ));

        item.setDescripcion(dto.getDescripcion());
        item.setObligatorio(dto.getObligatorio());
        item.setActivo(dto.getActivo());
        item.setZona(zona);

        iS.update(item);

        ItemRevisionZonaDTO responseDTO = modelMapper.map(item, ItemRevisionZonaDTO.class);
        responseDTO.setIdZona(zona.getIdZona());
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ItemRevisionZona item = iS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El ítem de revisión no existe con el id: " + id
                ));
        iS.delete(item.getIdItem());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/zona/{idZona}")
    public ResponseEntity<List<ItemRevisionZonaDTO>> listarPorZona(@PathVariable Long idZona) {
        List<ItemRevisionZonaDTO> lista = iS.listarActivosPorZona(idZona)
                .stream()
                .map(item -> {
                    ItemRevisionZonaDTO dto = modelMapper.map(item, ItemRevisionZonaDTO.class);
                    dto.setIdZona(item.getZona().getIdZona());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }
}
