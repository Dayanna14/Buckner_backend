package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.MovimientoInventarioDTO;
import pe.edu.upc.buckner_backend.entities.MovimientoInventario;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMovimientoInventarioService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/movimientos-inventario")
public class MovimientoInventarioController {
    private final ModelMapper modelMapper;
    private final IMovimientoInventarioService miS;
    private final IProductoService pS;
    private final IUsersService uS;

    public MovimientoInventarioController(IMovimientoInventarioService miS, IProductoService pS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.miS = miS;
        this.pS = pS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<MovimientoInventarioDTO> registrar(@Valid @RequestBody MovimientoInventarioDTO dto) {
        if (!java.util.List.of("INGRESO", "SALIDA", "AJUSTE").contains(dto.getTipo().toUpperCase())) {
            throw new BusinessException("El tipo debe ser INGRESO, SALIDA o AJUSTE.");
        }

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        MovimientoInventario x = modelMapper.map(dto, MovimientoInventario.class);
        x.setIdMovimiento(null); // el front envía id 0 al registrar
        x.setProducto(producto);
        x.setTipo(dto.getTipo() == null ? null : dto.getTipo().toUpperCase());
        x.setUsuario(usuario);
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        // Actualiza el stock estimado del producto según el tipo de movimiento
        BigDecimal actual = producto.getStockEstimado() == null ? BigDecimal.ZERO : producto.getStockEstimado();
        BigDecimal cantidad = x.getCantidad();
        BigDecimal nuevo = switch (x.getTipo()) {
            case "INGRESO" -> actual.add(cantidad);
            case "SALIDA" -> actual.subtract(cantidad);
            default -> cantidad; // AJUSTE: la cantidad contada pasa a ser el stock
        };
        if (nuevo.signum() < 0) {
            throw new BusinessException("La salida supera el stock estimado del producto.");
        }
        producto.setStockEstimado(nuevo);
        pS.update(producto);

        miS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdMovimiento())
                .toUri();

        MovimientoInventarioDTO responseDTO = modelMapper.map(x, MovimientoInventarioDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<MovimientoInventarioDTO>> listar() {
        List<MovimientoInventarioDTO> lista = miS.list()
                .stream()
                .map(movimientoInventario -> modelMapper.map(movimientoInventario, MovimientoInventarioDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventarioDTO> buscarId(@PathVariable Long id) {
        MovimientoInventario x = miS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El movimiento de inventario no existe."));
        MovimientoInventarioDTO responseDTO = modelMapper.map(x, MovimientoInventarioDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<MovimientoInventarioDTO>> listarPorProducto(@PathVariable Long idProducto) {
        List<MovimientoInventarioDTO> lista = miS.listarPorProducto(idProducto)
                .stream()
                .map(movimientoInventario -> modelMapper.map(movimientoInventario, MovimientoInventarioDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<MovimientoInventarioDTO> actualizar(@Valid @RequestBody MovimientoInventarioDTO dto) {
        MovimientoInventario existente = miS.listId(dto.getIdMovimiento())
                .orElseThrow(() -> new ResourceNotFoundException("El movimiento de inventario con id " + dto.getIdMovimiento() + " no existe."));

        if (!java.util.List.of("INGRESO", "SALIDA", "AJUSTE").contains(dto.getTipo().toUpperCase())) {
            throw new BusinessException("El tipo debe ser INGRESO, SALIDA o AJUSTE.");
        }

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setProducto(producto);
        existente.setTipo(dto.getTipo() == null ? null : dto.getTipo().toUpperCase());
        existente.setCantidad(dto.getCantidad());
        existente.setFecha(dto.getFecha());
        existente.setUsuario(usuario);
        existente.setObservacion(dto.getObservacion());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        miS.update(existente);
        MovimientoInventarioDTO responseDTO = modelMapper.map(existente, MovimientoInventarioDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Borrar no es para todas: solo quien administra
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        MovimientoInventario x = miS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El movimiento de inventario no existe."));
        miS.delete(x.getIdMovimiento());
        return ResponseEntity.noContent().build();
    }
}
