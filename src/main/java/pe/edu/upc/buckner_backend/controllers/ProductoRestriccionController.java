package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ProductoRestriccionDTO;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.entities.ProductoRestriccion;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoRestriccionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/productos-restriccion")
public class ProductoRestriccionController {
    private final ModelMapper modelMapper;
    private final IProductoRestriccionService prS;
    private final IProductoService pS;
    private final IRestriccionAlimentariaService raS;

    public ProductoRestriccionController(IProductoRestriccionService prS, IProductoService pS, IRestriccionAlimentariaService raS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.prS = prS;
        this.pS = pS;
        this.raS = raS;
    }

    @PostMapping
    public ResponseEntity<ProductoRestriccionDTO> registrar(@Valid @RequestBody ProductoRestriccionDTO dto) {
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        RestriccionAlimentaria restriccion = raS.listId(dto.getIdRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria con id " + dto.getIdRestriccion() + " no existe."));

        ProductoRestriccion x = modelMapper.map(dto, ProductoRestriccion.class);
        x.setIdProductoRestriccion(null); // el front envía id 0 al registrar
        x.setProducto(producto);
        x.setRestriccion(restriccion);

        prS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdProductoRestriccion())
                .toUri();

        return ResponseEntity.created(location).body(modelMapper.map(x, ProductoRestriccionDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ProductoRestriccionDTO>> listar() {
        return ResponseEntity.ok(prS.list().stream().map(productoRestriccion -> modelMapper.map(productoRestriccion, ProductoRestriccionDTO.class)).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoRestriccionDTO> buscarId(@PathVariable Long id) {
        ProductoRestriccion x = prS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La relación producto-restricción no existe."));
        return ResponseEntity.ok(modelMapper.map(x, ProductoRestriccionDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/restriccion/{idRestriccion}")
    public ResponseEntity<List<ProductoRestriccionDTO>> listarPorRestriccion(@PathVariable Long idRestriccion) {
        return ResponseEntity.ok(prS.listarPorRestriccion(idRestriccion).stream().map(productoRestriccion -> modelMapper.map(productoRestriccion, ProductoRestriccionDTO.class)).toList());
    }

    @PutMapping
    public ResponseEntity<ProductoRestriccionDTO> actualizar(@Valid @RequestBody ProductoRestriccionDTO dto) {
        ProductoRestriccion existente = prS.listId(dto.getIdProductoRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("La relación producto-restricción con id " + dto.getIdProductoRestriccion() + " no existe."));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        RestriccionAlimentaria restriccion = raS.listId(dto.getIdRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria con id " + dto.getIdRestriccion() + " no existe."));

        existente.setProducto(producto);
        existente.setRestriccion(restriccion);

        prS.update(existente);
        return ResponseEntity.ok(modelMapper.map(existente, ProductoRestriccionDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ProductoRestriccion x = prS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La relación producto-restricción no existe."));
        prS.delete(x.getIdProductoRestriccion());
        return ResponseEntity.noContent().build();
    }
}
