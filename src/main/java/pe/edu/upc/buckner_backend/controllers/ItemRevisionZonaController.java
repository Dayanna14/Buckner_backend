package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ItemRevisionZonaInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ItemRevisionZonaListDTO;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/items-revision")
public class ItemRevisionZonaController {
    private final IItemRevisionZonaService service;
    private final ModelMapper modelMapper;

    public ItemRevisionZonaController(IItemRevisionZonaService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ItemRevisionZonaListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ItemRevisionZonaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ItemRevisionZonaListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ItemRevisionZonaListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ItemRevisionZonaListDTO> insertar(@Valid @RequestBody ItemRevisionZonaInsertDTO dto) {
        ItemRevisionZona itemRevisionZona = modelMapper.map(dto, ItemRevisionZona.class);
        ItemRevisionZona guardado = service.insert(itemRevisionZona);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ItemRevisionZonaListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ItemRevisionZonaListDTO modificar(@Valid @RequestBody ItemRevisionZonaInsertDTO dto) {
        ItemRevisionZona itemRevisionZona = modelMapper.map(dto, ItemRevisionZona.class);
        return modelMapper.map(service.update(itemRevisionZona), ItemRevisionZonaListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/zona/{idZona}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ItemRevisionZonaListDTO> listarPorZona(@PathVariable int idZona) {
        return service.listarPorZona(idZona).stream()
                .map(x -> modelMapper.map(x, ItemRevisionZonaListDTO.class))
                .collect(Collectors.toList());
    }
}
