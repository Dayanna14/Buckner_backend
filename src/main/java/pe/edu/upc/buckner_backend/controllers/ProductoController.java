package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ProductoInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ProductoListDTO;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final IProductoService service;
    private final ModelMapper modelMapper;

    public ProductoController(IProductoService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ProductoListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ProductoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ProductoListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ProductoListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<ProductoListDTO> insertar(@Valid @RequestBody ProductoInsertDTO dto) {
        Producto producto = modelMapper.map(dto, Producto.class);
        Producto guardado = service.insert(producto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ProductoListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ProductoListDTO modificar(@Valid @RequestBody ProductoInsertDTO dto) {
        Producto producto = modelMapper.map(dto, Producto.class);
        return modelMapper.map(service.update(producto), ProductoListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/codigo/{codigoBarras}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ProductoListDTO buscarPorCodigoBarras(@PathVariable String codigoBarras) {
        return modelMapper.map(service.buscarPorCodigoBarras(codigoBarras), ProductoListDTO.class);
    }

    @GetMapping("/por-acabarse")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ProductoListDTO> porAcabarse() {
        return service.porAcabarse().stream()
                .map(x -> modelMapper.map(x, ProductoListDTO.class))
                .collect(Collectors.toList());
    }
}
