package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.PermanenciaBeneficiariaDTO;
import pe.edu.upc.buckner_backend.entities.PermanenciaBeneficiaria;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPermanenciaBeneficiariaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/permanencias")
public class PermanenciaBeneficiariaController {
    private final IPermanenciaBeneficiariaService pbS;
    private final IUsersService uS;

    public PermanenciaBeneficiariaController(IPermanenciaBeneficiariaService pbS, IUsersService uS) {
        this.pbS = pbS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<PermanenciaBeneficiariaDTO> registrar(@Valid @RequestBody PermanenciaBeneficiariaDTO dto) {
        if (dto.getFechaEgreso() != null && dto.getFechaEgreso().isBefore(dto.getFechaIngreso())) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso.");
        }

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        PermanenciaBeneficiaria x = new PermanenciaBeneficiaria();
        x.setUsuario(usuario);
        x.setFechaIngreso(dto.getFechaIngreso());
        x.setFechaEgreso(dto.getFechaEgreso());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setMotivo(dto.getMotivo());
        if (x.getEstado() == null) {
            x.setEstado("ACTIVA");
        }

        pbS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdPermanencia())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<PermanenciaBeneficiariaDTO>> listar() {
        return ResponseEntity.ok(pbS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermanenciaBeneficiariaDTO> buscarId(@PathVariable Long id) {
        PermanenciaBeneficiaria x = pbS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La permanencia no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<PermanenciaBeneficiariaDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(pbS.listarPorUsuario(idUsuario).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<PermanenciaBeneficiariaDTO> actualizar(@Valid @RequestBody PermanenciaBeneficiariaDTO dto) {
        PermanenciaBeneficiaria existente = pbS.listId(dto.getIdPermanencia())
                .orElseThrow(() -> new ResourceNotFoundException("La permanencia con id " + dto.getIdPermanencia() + " no existe."));

        if (dto.getFechaEgreso() != null && dto.getFechaEgreso().isBefore(dto.getFechaIngreso())) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso.");
        }

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setUsuario(usuario);
        existente.setFechaIngreso(dto.getFechaIngreso());
        existente.setFechaEgreso(dto.getFechaEgreso());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setMotivo(dto.getMotivo());
        if (existente.getEstado() == null) {
            existente.setEstado("ACTIVA");
        }

        pbS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PermanenciaBeneficiaria x = pbS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La permanencia no existe."));
        pbS.delete(x.getIdPermanencia());
        return ResponseEntity.noContent().build();
    }

    private PermanenciaBeneficiariaDTO mapToDTO(PermanenciaBeneficiaria x) {
        PermanenciaBeneficiariaDTO dto = new PermanenciaBeneficiariaDTO();
        dto.setIdPermanencia(x.getIdPermanencia());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setFechaIngreso(x.getFechaIngreso());
        dto.setFechaEgreso(x.getFechaEgreso());
        dto.setEstado(x.getEstado());
        dto.setMotivo(x.getMotivo());
        return dto;
    }
}
