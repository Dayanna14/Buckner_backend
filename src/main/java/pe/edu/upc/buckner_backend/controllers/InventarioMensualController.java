package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.InventarioMensualDTO;
import pe.edu.upc.buckner_backend.entities.InventarioMensual;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioMensualService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/inventarios-mensuales")
public class InventarioMensualController {
    private final ModelMapper modelMapper;
    private final IInventarioMensualService imS;
    private final IUsersService uS;

    public InventarioMensualController(IInventarioMensualService imS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.imS = imS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<InventarioMensualDTO> registrar(@Valid @RequestBody InventarioMensualDTO dto) {
        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        InventarioMensual x = modelMapper.map(dto, InventarioMensual.class);
        x.setIdInventario(null); // el front envía id 0 al registrar
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setRegistradoPor(registradoPor);
        if (x.getEstado() == null) {
            x.setEstado("ABIERTO");
        }

        imS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdInventario())
                .toUri();

        InventarioMensualDTO responseDTO = modelMapper.map(x, InventarioMensualDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<InventarioMensualDTO>> listar() {
        List<InventarioMensualDTO> lista = imS.list()
                .stream()
                .map(inventarioMensual -> modelMapper.map(inventarioMensual, InventarioMensualDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<InventarioMensualDTO> buscarId(@PathVariable Long id) {
        InventarioMensual x = imS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual no existe."));
        InventarioMensualDTO responseDTO = modelMapper.map(x, InventarioMensualDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mes/{mes}")
    public ResponseEntity<List<InventarioMensualDTO>> listarPorMes(@PathVariable String mes) {
        List<InventarioMensualDTO> lista = imS.listarPorMes(mes)
                .stream()
                .map(inventarioMensual -> modelMapper.map(inventarioMensual, InventarioMensualDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<InventarioMensualDTO> actualizar(@Valid @RequestBody InventarioMensualDTO dto) {
        InventarioMensual existente = imS.listId(dto.getIdInventario())
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual con id " + dto.getIdInventario() + " no existe."));

        if ("CERRADO".equals(existente.getEstado())) {
            throw new BusinessException("El inventario " + existente.getMes() + " está CERRADO y no se puede modificar.");
        }

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        existente.setMes(dto.getMes());
        existente.setFechaConteo(dto.getFechaConteo());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setRegistradoPor(registradoPor);
        if (existente.getEstado() == null) {
            existente.setEstado("ABIERTO");
        }

        imS.update(existente);
        InventarioMensualDTO responseDTO = modelMapper.map(existente, InventarioMensualDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        InventarioMensual x = imS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El inventario mensual no existe."));
        if ("CERRADO".equals(x.getEstado())) {
            throw new BusinessException("El inventario " + x.getMes() + " está CERRADO y no se puede eliminar.");
        }
        imS.delete(x.getIdInventario());
        return ResponseEntity.noContent().build();
    }
}
