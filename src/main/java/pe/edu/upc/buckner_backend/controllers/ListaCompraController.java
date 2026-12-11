package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ListaCompraInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ListaCompraListDTO;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/listas-compra")
public class ListaCompraController {
    private final IListaCompraService service;
    private final ModelMapper modelMapper;

    public ListaCompraController(IListaCompraService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ListaCompraListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ListaCompraListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ListaCompraListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ListaCompraListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<ListaCompraListDTO> insertar(@Valid @RequestBody ListaCompraInsertDTO dto) {
        ListaCompra listaCompra = modelMapper.map(dto, ListaCompra.class);
        ListaCompra guardado = service.insert(listaCompra);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ListaCompraListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ListaCompraListDTO modificar(@Valid @RequestBody ListaCompraInsertDTO dto) {
        ListaCompra listaCompra = modelMapper.map(dto, ListaCompra.class);
        return modelMapper.map(service.update(listaCompra), ListaCompraListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/tipo/{tipo}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ListaCompraListDTO> listarPorTipo(@PathVariable String tipo) {
        return service.listarPorTipo(tipo).stream()
                .map(x -> modelMapper.map(x, ListaCompraListDTO.class))
                .collect(Collectors.toList());
    }
}
