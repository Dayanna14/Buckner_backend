package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.CompraProductoDTO;
import pe.edu.upc.buckner_backend.dtos.PrecioProductoDTO;
import pe.edu.upc.buckner_backend.dtos.ProductoReconocidoDTO;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICompraProductoService;

import java.util.List;

// Los productos de un comprobante. Se guardan junto con el gasto en /api/comprobantes/gasto
@RestController
@Validated
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/compras-productos")
public class CompraProductoController {
    private final ICompraProductoService cpS;

    public CompraProductoController(ICompraProductoService cpS) {
        this.cpS = cpS;
    }

    // Qué producto de la despensa es cada renglón. No guarda nada
    @PostMapping("/reconocer")
    public ResponseEntity<List<ProductoReconocidoDTO>> reconocer(@RequestBody @Size(max = 200) List<@Valid CompraProductoDTO> renglones) {
        return ResponseEntity.ok(cpS.reconocer(renglones));
    }

    @GetMapping("/precios")
    public ResponseEntity<List<PrecioProductoDTO>> ultimosPrecios() {
        return ResponseEntity.ok(cpS.ultimosPrecios());
    }

    // Para comparar tiendas y ver qué subió o bajó
    @GetMapping("/historial")
    public ResponseEntity<List<PrecioProductoDTO>> historial() {
        return ResponseEntity.ok(cpS.historialPrecios());
    }

    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<Long>> yaIngresados(@PathVariable Long idLista) {
        return ResponseEntity.ok(cpS.yaIngresados(idLista));
    }
}
