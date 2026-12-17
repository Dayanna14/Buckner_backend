package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.CargoInstitucionalDTO;
import pe.edu.upc.buckner_backend.entities.CargoInstitucional;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICargoInstitucionalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/cargos-institucionales")
public class CargoInstitucionalController {
    private final ICargoInstitucionalService ciS;
    private final IUsersService uS;

    public CargoInstitucionalController(ICargoInstitucionalService ciS, IUsersService uS) {
        this.ciS = ciS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<CargoInstitucionalDTO> registrar(@Valid @RequestBody CargoInstitucionalDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        CargoInstitucional x = new CargoInstitucional();
        x.setUsuario(usuario);
        x.setNombreCargo(dto.getNombreCargo() == null ? null : dto.getNombreCargo().toUpperCase());
        x.setFechaInicio(dto.getFechaInicio());
        x.setFechaFin(dto.getFechaFin());

        validarCruceDeCargos(x, null);
        ciS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdCargo())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<CargoInstitucionalDTO>> listar() {
        return ResponseEntity.ok(ciS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<CargoInstitucionalDTO> buscarId(@PathVariable Long id) {
        CargoInstitucional x = ciS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El cargo institucional no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<CargoInstitucionalDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(ciS.listarPorUsuario(idUsuario).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<CargoInstitucionalDTO> actualizar(@Valid @RequestBody CargoInstitucionalDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        CargoInstitucional existente = ciS.listId(dto.getIdCargo())
                .orElseThrow(() -> new ResourceNotFoundException("El cargo institucional con id " + dto.getIdCargo() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setUsuario(usuario);
        existente.setNombreCargo(dto.getNombreCargo() == null ? null : dto.getNombreCargo().toUpperCase());
        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());

        validarCruceDeCargos(existente, existente.getIdCargo());
        ciS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CargoInstitucional x = ciS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El cargo institucional no existe."));
        ciS.delete(x.getIdCargo());
        return ResponseEntity.noContent().build();
    }

    private CargoInstitucionalDTO mapToDTO(CargoInstitucional x) {
        CargoInstitucionalDTO dto = new CargoInstitucionalDTO();
        dto.setIdCargo(x.getIdCargo());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setNombreCargo(x.getNombreCargo());
        dto.setFechaInicio(x.getFechaInicio());
        dto.setFechaFin(x.getFechaFin());
        return dto;
    }

    // La misma usuaria no puede tener dos veces el mismo cargo en fechas que se cruzan
    private void validarCruceDeCargos(CargoInstitucional c, Long idExcluido) {
        java.time.LocalDate fin = c.getFechaFin() == null ? java.time.LocalDate.MAX : c.getFechaFin();
        boolean cruce = ciS.listarPorUsuario(c.getUsuario().getId()).stream().anyMatch(o ->
                !o.getIdCargo().equals(idExcluido)
                        && o.getNombreCargo().equalsIgnoreCase(c.getNombreCargo())
                        && !o.getFechaInicio().isAfter(fin)
                        && (o.getFechaFin() == null || !o.getFechaFin().isBefore(c.getFechaInicio())));
        if (cruce) {
            throw new BusinessException("La usuaria ya tiene el cargo " + c.getNombreCargo() + " en fechas que se cruzan.");
        }
    }
}
