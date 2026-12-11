package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ItemListaCompraInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ItemListaCompraListDTO;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/items-lista")
public class ItemListaCompraController {
    private final IItemListaCompraService service;
    private final ModelMapper modelMapper;

    public ItemListaCompraController(IItemListaCompraService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ItemListaCompraListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ItemListaCompraListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ItemListaCompraListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ItemListaCompraListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<ItemListaCompraListDTO> insertar(@Valid @RequestBody ItemListaCompraInsertDTO dto) {
        ItemListaCompra itemListaCompra = modelMapper.map(dto, ItemListaCompra.class);
        ItemListaCompra guardado = service.insert(itemListaCompra);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ItemListaCompraListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ItemListaCompraListDTO modificar(@Valid @RequestBody ItemListaCompraInsertDTO dto) {
        ItemListaCompra itemListaCompra = modelMapper.map(dto, ItemListaCompra.class);
        return modelMapper.map(service.update(itemListaCompra), ItemListaCompraListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/lista/{idLista}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ItemListaCompraListDTO> listarPorLista(@PathVariable int idLista) {
        return service.listarPorLista(idLista).stream()
                .map(x -> modelMapper.map(x, ItemListaCompraListDTO.class))
                .collect(Collectors.toList());
    }
}
