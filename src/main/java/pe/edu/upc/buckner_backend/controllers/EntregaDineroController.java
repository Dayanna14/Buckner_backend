package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.EntregaDineroDTO;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/entregas-dinero")
public class EntregaDineroController {
    private final IEntregaDineroService edS;
    private final IListaCompraService lcS;
    private final IUsersService uS;

    public EntregaDineroController(IEntregaDineroService edS, IListaCompraService lcS, IUsersService uS) {
        this.edS = edS;
        this.lcS = lcS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<EntregaDineroDTO> registrar(@Valid @RequestBody EntregaDineroDTO dto) {
        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        Users entregadoPor = uS.listId(dto.getIdEntregadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdEntregadoPor() + " no existe."));

        Users recibidoPor = uS.listId(dto.getIdRecibidoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRecibidoPor() + " no existe."));

        EntregaDinero x = new EntregaDinero();
        x.setLista(lista);
        x.setMonto(dto.getMonto());
        x.setFecha(dto.getFecha());
        x.setEntregadoPor(entregadoPor);
        x.setRecibidoPor(recibidoPor);
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        // Evita registrar dos veces la misma entrega (misma lista, receptora, monto y día)
        boolean duplicada = edS.listarPorLista(lista.getIdLista()).stream().anyMatch(e ->
                e.getRecibidoPor().getId().equals(recibidoPor.getId())
                        && e.getMonto().compareTo(x.getMonto()) == 0
                        && e.getFecha().toLocalDate().equals(x.getFecha().toLocalDate()));
        if (duplicada) {
            throw new BusinessException("Esa entrega de dinero ya fue registrada hoy para la misma lista y receptora.");
        }
        edS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdEntregaDinero())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<EntregaDineroDTO>> listar() {
        return ResponseEntity.ok(edS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<EntregaDineroDTO> buscarId(@PathVariable Long id) {
        EntregaDinero x = edS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<EntregaDineroDTO>> listarPorLista(@PathVariable Long idLista) {
        return ResponseEntity.ok(edS.listarPorLista(idLista).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<EntregaDineroDTO> actualizar(@Valid @RequestBody EntregaDineroDTO dto) {
        EntregaDinero existente = edS.listId(dto.getIdEntregaDinero())
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero con id " + dto.getIdEntregaDinero() + " no existe."));

        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        Users entregadoPor = uS.listId(dto.getIdEntregadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdEntregadoPor() + " no existe."));

        Users recibidoPor = uS.listId(dto.getIdRecibidoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRecibidoPor() + " no existe."));

        existente.setLista(lista);
        existente.setMonto(dto.getMonto());
        existente.setFecha(dto.getFecha());
        existente.setEntregadoPor(entregadoPor);
        existente.setRecibidoPor(recibidoPor);
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        edS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        EntregaDinero x = edS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero no existe."));
        edS.delete(x.getIdEntregaDinero());
        return ResponseEntity.noContent().build();
    }

    private EntregaDineroDTO mapToDTO(EntregaDinero x) {
        EntregaDineroDTO dto = new EntregaDineroDTO();
        dto.setIdEntregaDinero(x.getIdEntregaDinero());
        dto.setIdLista(x.getLista().getIdLista());
        dto.setMonto(x.getMonto());
        dto.setFecha(x.getFecha());
        dto.setIdEntregadoPor(x.getEntregadoPor().getId());
        dto.setApodoEntregadoPor(x.getEntregadoPor().getApodo());
        dto.setIdRecibidoPor(x.getRecibidoPor().getId());
        dto.setApodoRecibidoPor(x.getRecibidoPor().getApodo());
        return dto;
    }
}
