package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.DevolucionDineroDTO;
import pe.edu.upc.buckner_backend.entities.DevolucionDinero;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IDevolucionDineroService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRendicionCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/devoluciones-dinero")
public class DevolucionDineroController {
    private final IDevolucionDineroService ddS;
    private final IRendicionCompraService rcS;
    private final IUsersService uS;

    public DevolucionDineroController(IDevolucionDineroService ddS, IRendicionCompraService rcS, IUsersService uS) {
        this.ddS = ddS;
        this.rcS = rcS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<DevolucionDineroDTO> registrar(@Valid @RequestBody DevolucionDineroDTO dto) {
        RendicionCompra rendicion = rcS.listId(dto.getIdRendicion())
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra con id " + dto.getIdRendicion() + " no existe."));

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uS.listId(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdConfirmadoPor() + " no existe."));
        }

        DevolucionDinero x = new DevolucionDinero();
        x.setRendicion(rendicion);
        x.setMonto(dto.getMonto());
        x.setFecha(dto.getFecha());
        x.setConfirmadoPor(confirmadoPor);
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        ddS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdDevolucion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<DevolucionDineroDTO>> listar() {
        return ResponseEntity.ok(ddS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DevolucionDineroDTO> buscarId(@PathVariable Long id) {
        DevolucionDinero x = ddS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La devolución de dinero no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/rendicion/{idRendicion}")
    public ResponseEntity<List<DevolucionDineroDTO>> listarPorRendicion(@PathVariable Long idRendicion) {
        return ResponseEntity.ok(ddS.listarPorRendicion(idRendicion).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<DevolucionDineroDTO> actualizar(@Valid @RequestBody DevolucionDineroDTO dto) {
        DevolucionDinero existente = ddS.listId(dto.getIdDevolucion())
                .orElseThrow(() -> new ResourceNotFoundException("La devolución de dinero con id " + dto.getIdDevolucion() + " no existe."));

        RendicionCompra rendicion = rcS.listId(dto.getIdRendicion())
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra con id " + dto.getIdRendicion() + " no existe."));

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uS.listId(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdConfirmadoPor() + " no existe."));
        }

        existente.setRendicion(rendicion);
        existente.setMonto(dto.getMonto());
        existente.setFecha(dto.getFecha());
        existente.setConfirmadoPor(confirmadoPor);
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        ddS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        DevolucionDinero x = ddS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La devolución de dinero no existe."));
        ddS.delete(x.getIdDevolucion());
        return ResponseEntity.noContent().build();
    }

    private DevolucionDineroDTO mapToDTO(DevolucionDinero x) {
        DevolucionDineroDTO dto = new DevolucionDineroDTO();
        dto.setIdDevolucion(x.getIdDevolucion());
        dto.setIdRendicion(x.getRendicion().getIdRendicion());
        dto.setMonto(x.getMonto());
        dto.setFecha(x.getFecha());
        if (x.getConfirmadoPor() != null) {
            dto.setIdConfirmadoPor(x.getConfirmadoPor().getId());
            dto.setApodoConfirmadoPor(x.getConfirmadoPor().getApodo());
        }
        return dto;
    }
}
