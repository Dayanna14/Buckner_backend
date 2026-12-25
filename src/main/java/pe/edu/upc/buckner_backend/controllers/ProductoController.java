package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ProductoDTO;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/productos")
public class ProductoController {
    private final ModelMapper modelMapper;
    private final IProductoService pS;

    public ProductoController(ModelMapper modelMapper, IProductoService pS) {
        this.modelMapper = modelMapper;
        this.pS = pS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listar() {
        List<ProductoDTO> lista = pS.list()
                .stream()
                .map(p -> modelMapper.map(p, ProductoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> buscarId(@PathVariable Long id) {
        Producto producto = pS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con el id: " + id));
        return ResponseEntity.ok(modelMapper.map(producto, ProductoDTO.class));
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> registrar(@Valid @RequestBody ProductoDTO dto) {
        if (pS.existeNombre(dto.getNombre(), null)) {
            throw new BusinessException("Ya existe un producto con el nombre " + dto.getNombre() + ".");
        }
        Producto producto = modelMapper.map(dto, Producto.class);
        producto.setIdProducto(null); // el front envía id 0 al registrar
        pS.insert(producto);
        ProductoDTO responseDTO = modelMapper.map(producto, ProductoDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(producto.getIdProducto())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<ProductoDTO> actualizar(@Valid @RequestBody ProductoDTO dto) {
        if (pS.existeNombre(dto.getNombre(), dto.getIdProducto())) {
            throw new BusinessException("Ya existe un producto con el nombre " + dto.getNombre() + ".");
        }
        Producto existente = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con el id: " + dto.getIdProducto()));

        Producto producto = modelMapper.map(dto, Producto.class);
        producto.setIdProducto(existente.getIdProducto());
        // El stock cambia solo con movimientos de inventario (/api/movimientos-inventario)
        if (existente.getStockEstimado() != null && dto.getStockEstimado() != null
                && existente.getStockEstimado().compareTo(dto.getStockEstimado()) != 0) {
            throw new BusinessException("El stock no se modifica directamente. Registra un movimiento de inventario (INGRESO, SALIDA o AJUSTE).");
        }
        producto.setStockEstimado(existente.getStockEstimado());
        if (dto.getCompra() == null) {
            producto.setCompra(existente.getCompra());
        }
        pS.update(producto);

        return ResponseEntity.ok(modelMapper.map(producto, ProductoDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Producto existente = pS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con el id: " + id));
        // Desactivación lógica (tabla 7.15): el producto se conserva para recetas, compras e inventarios
        existente.setActivo(false);
        pS.update(existente);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/categoria")
    public ResponseEntity<List<ProductoDTO>> obtenerPorCategoria(@RequestParam String categoria) {
        List<ProductoDTO> lista = pS.obtenerPorCategoria(categoria)
                .stream()
                .map(p -> modelMapper.map(p, ProductoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
