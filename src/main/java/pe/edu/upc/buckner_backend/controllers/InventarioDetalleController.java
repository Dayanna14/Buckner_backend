package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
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
    private final IInventarioDetalleService idS;
    private final IInventarioMensualService imS;
    private final IProductoService pS;

    public InventarioDetalleController(IInventarioDetalleService idS, IInventarioMensualService imS, IProductoService pS) {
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

        InventarioDetalle x = new InventarioDetalle();
        x.setInventario(inventario);
        x.setProducto(producto);
        x.setCantidadEstimada(dto.getCantidadEstimada());
        x.setCantidadContada(dto.getCantidadContada());
        x.setDiferencia(x.getCantidadEstimada() == null ? null : x.getCantidadContada().subtract(x.getCantidadEstimada()));

        validarInventarioAbierto(inventario);
        validarProductoUnico(inventario.getIdInventario(), producto.getIdProducto(), null);
        idS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdDetalle())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<InventarioDetalleDTO>> listar() {
        return ResponseEntity.ok(idS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<InventarioDetalleDTO> buscarId(@PathVariable Long id) {
        InventarioDetalle x = idS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/inventario/{idInventario}")
    public ResponseEntity<List<InventarioDetalleDTO>> listarPorInventario(@PathVariable Long idInventario) {
        return ResponseEntity.ok(idS.listarPorInventario(idInventario).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<InventarioDetalleDTO> actualizar(@Valid @RequestBody InventarioDetalleDTO dto) {
        InventarioDetalle existente = idS.listId(dto.getIdDetalle())
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario con id " + dto.getIdDetalle() + " no existe."));

        InventarioMensual inventario = imS.listId(dto.getIdInventario())
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual con id " + dto.getIdInventario() + " no existe."));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto con id " + dto.getIdProducto() + " no existe."));

        validarInventarioAbierto(existente.getInventario());
        existente.setInventario(inventario);
        existente.setProducto(producto);
        existente.setCantidadEstimada(dto.getCantidadEstimada());
        existente.setCantidadContada(dto.getCantidadContada());
        existente.setDiferencia(existente.getCantidadEstimada() == null ? null : existente.getCantidadContada().subtract(existente.getCantidadEstimada()));

        validarInventarioAbierto(inventario);
        validarProductoUnico(inventario.getIdInventario(), producto.getIdProducto(), existente.getIdDetalle());
        idS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        InventarioDetalle x = idS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El detalle de inventario no existe."));
        validarInventarioAbierto(x.getInventario());
        idS.delete(x.getIdDetalle());
        return ResponseEntity.noContent().build();
    }

    private InventarioDetalleDTO mapToDTO(InventarioDetalle x) {
        InventarioDetalleDTO dto = new InventarioDetalleDTO();
        dto.setIdDetalle(x.getIdDetalle());
        dto.setIdInventario(x.getInventario().getIdInventario());
        dto.setIdProducto(x.getProducto().getIdProducto());
        dto.setCantidadEstimada(x.getCantidadEstimada());
        dto.setCantidadContada(x.getCantidadContada());
        dto.setDiferencia(x.getDiferencia());
        return dto;
    }

    private void validarInventarioAbierto(InventarioMensual inv) {
        if ("CERRADO".equals(inv.getEstado())) {
            throw new BusinessException("El inventario " + inv.getMes() + " está CERRADO y no se puede modificar.");
        }
    }

    // Un producto aparece una sola vez en cada inventario mensual
    private void validarProductoUnico(Long idInventario, Long idProducto, Long idExcluido) {
        boolean repetido = idS.listarPorInventario(idInventario).stream().anyMatch(d ->
                !d.getIdDetalle().equals(idExcluido) && d.getProducto().getIdProducto().equals(idProducto));
        if (repetido) {
            throw new BusinessException("Ese producto ya está registrado en este inventario.");
        }
    }
}
