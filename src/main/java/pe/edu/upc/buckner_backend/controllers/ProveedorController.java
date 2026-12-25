package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ProveedorDTO;
import pe.edu.upc.buckner_backend.entities.Proveedor;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProveedorService;

import java.util.List;

// Tiendas: se crean solas al registrar un comprobante con RUC
@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/proveedores")
public class ProveedorController {
    private final IProveedorService pS;
    private final ModelMapper modelMapper;

    public ProveedorController(IProveedorService pS, ModelMapper modelMapper) {
        this.pS = pS;
        this.modelMapper = modelMapper;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public ResponseEntity<List<ProveedorDTO>> listar() {
        List<ProveedorDTO> lista = pS.list()
                .stream()
                .map(proveedor -> modelMapper.map(proveedor, ProveedorDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    // Quien sube el comprobante consulta si la tienda ya es conocida
    @GetMapping("/ruc/{ruc}")
    public ResponseEntity<ProveedorDTO> buscarPorRuc(@PathVariable String ruc) {
        Proveedor p = pS.buscarPorRuc(ruc)
                .orElseThrow(() -> new ResourceNotFoundException("Todavía no se conoce la tienda con RUC " + ruc + "."));
        return ResponseEntity.ok(modelMapper.map(p, ProveedorDTO.class));
    }

    // Solo cambia el nombre: el RUC identifica a la tienda
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping
    public ResponseEntity<ProveedorDTO> actualizar(@Valid @RequestBody ProveedorDTO dto) {
        Proveedor existente = pS.listId(dto.getIdProveedor())
                .orElseThrow(() -> new ResourceNotFoundException("La tienda no existe."));
        existente.setRazonSocial(dto.getRazonSocial().trim());
        pS.update(existente);
        return ResponseEntity.ok(modelMapper.map(existente, ProveedorDTO.class));
    }
}
