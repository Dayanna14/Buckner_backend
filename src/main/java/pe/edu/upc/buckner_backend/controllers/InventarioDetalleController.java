package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.InventarioDetalleDTO;
import pe.edu.upc.buckner_backend.entities.InventarioDetalle;
import pe.edu.upc.buckner_backend.entities.InventarioMensual;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioDetalleService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioMensualService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/inventarios-detalle")
public class InventarioDetalleController {
    private final ModelMapper modelMapper;
    private final IInventarioDetalleService idS;
    private final IInventarioMensualService imS;
    private final IProductoService pS;

    public InventarioDetalleController(IInventarioDetalleService idS, IInventarioMensualService imS, IProductoService pS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.idS = idS;
        this.imS = imS;
        this.pS = pS;
    }

    @PostMapping
    public ResponseEntity<InventarioDetalleDTO> registrar(@Valid @RequestBody InventarioDetalleDTO dto) {
        InventarioMensual inventario = imS.listId(dto.getIdInventario())
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual con id " + dto.getIdInventario() + " no existe."));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        InventarioDetalle x = modelMapper.map(dto, InventarioDetalle.class);
        x.setIdDetalle(null); // el front envía id 0 al registrar
        x.setInventario(inventario);
        x.setProducto(producto);
        x.setDiferencia(x.getCantidadEstimada() == null ? null : x.getCantidadContada().subtract(x.getCantidadEstimada()));

        if ("CERRADO".equals(inventario.getEstado())) {
            throw new BusinessException("El inventario " + inventario.getMes() + " está CERRADO y no se puede modificar.");
        }
        if (idS.existeProducto(inventario.getIdInventario(), producto.getIdProducto(), null)) {
            throw new BusinessException("Ese producto ya está registrado en este inventario.");
        }
        idS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdDetalle())
                .toUri();

        InventarioDetalleDTO responseDTO = modelMapper.map(x, InventarioDetalleDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<InventarioDetalleDTO>> listar() {
        List<InventarioDetalleDTO> lista = idS.list()
                .stream()
                .map(inventarioDetalle -> modelMapper.map(inventarioDetalle, InventarioDetalleDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<InventarioDetalleDTO> buscarId(@PathVariable Long id) {
        InventarioDetalle x = idS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario no existe."));
        InventarioDetalleDTO responseDTO = modelMapper.map(x, InventarioDetalleDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/inventario/{idInventario}")
    public ResponseEntity<List<InventarioDetalleDTO>> listarPorInventario(@PathVariable Long idInventario) {
        List<InventarioDetalleDTO> lista = idS.listarPorInventario(idInventario)
                .stream()
                .map(inventarioDetalle -> modelMapper.map(inventarioDetalle, InventarioDetalleDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<InventarioDetalleDTO> actualizar(@Valid @RequestBody InventarioDetalleDTO dto) {
        InventarioDetalle existente = idS.listId(dto.getIdDetalle())
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario con id " + dto.getIdDetalle() + " no existe."));

        InventarioMensual inventario = imS.listId(dto.getIdInventario())
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual con id " + dto.getIdInventario() + " no existe."));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        if ("CERRADO".equals(existente.getInventario().getEstado())) {
            throw new BusinessException("El inventario " + existente.getInventario().getMes() + " está CERRADO y no se puede modificar.");
        }
        existente.setInventario(inventario);
        existente.setProducto(producto);
        existente.setCantidadEstimada(dto.getCantidadEstimada());
        existente.setCantidadContada(dto.getCantidadContada());
        existente.setDiferencia(existente.getCantidadEstimada() == null ? null : existente.getCantidadContada().subtract(existente.getCantidadEstimada()));

        if ("CERRADO".equals(inventario.getEstado())) {
            throw new BusinessException("El inventario " + inventario.getMes() + " está CERRADO y no se puede modificar.");
        }
        if (idS.existeProducto(inventario.getIdInventario(), producto.getIdProducto(), existente.getIdDetalle())) {
            throw new BusinessException("Ese producto ya está registrado en este inventario.");
        }
        idS.update(existente);
        InventarioDetalleDTO responseDTO = modelMapper.map(existente, InventarioDetalleDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        InventarioDetalle x = idS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario no existe."));
        if ("CERRADO".equals(x.getInventario().getEstado())) {
            throw new BusinessException("El inventario " + x.getInventario().getMes() + " está CERRADO y no se puede modificar.");
        }
        idS.delete(x.getIdDetalle());
        return ResponseEntity.noContent().build();
    }


}
