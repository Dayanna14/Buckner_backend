package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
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
    private final ModelMapper modelMapper;
    private final ICargoInstitucionalService ciS;
    private final IUsersService uS;

    public CargoInstitucionalController(ICargoInstitucionalService ciS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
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

        CargoInstitucional x = modelMapper.map(dto, CargoInstitucional.class);
        x.setIdCargo(null); // el front envía id 0 al registrar
        x.setUsuario(usuario);
        x.setNombreCargo(dto.getNombreCargo() == null ? null : dto.getNombreCargo().toUpperCase());

        if (ciS.existeCruce(x.getUsuario().getId(), x.getNombreCargo(), x.getFechaInicio(), x.getFechaFin(), null)) {
            throw new BusinessException("La usuaria ya tiene el cargo " + x.getNombreCargo() + " en fechas que se cruzan.");
        }
        ciS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdCargo())
                .toUri();

        CargoInstitucionalDTO responseDTO = modelMapper.map(x, CargoInstitucionalDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<CargoInstitucionalDTO>> listar() {
        List<CargoInstitucionalDTO> lista = ciS.list()
                .stream()
                .map(cargoInstitucional -> modelMapper.map(cargoInstitucional, CargoInstitucionalDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<CargoInstitucionalDTO> buscarId(@PathVariable Long id) {
        CargoInstitucional x = ciS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El cargo institucional no existe."));
        CargoInstitucionalDTO responseDTO = modelMapper.map(x, CargoInstitucionalDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<CargoInstitucionalDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<CargoInstitucionalDTO> lista = ciS.listarPorUsuario(idUsuario)
                .stream()
                .map(cargoInstitucional -> modelMapper.map(cargoInstitucional, CargoInstitucionalDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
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

        if (ciS.existeCruce(existente.getUsuario().getId(), existente.getNombreCargo(), existente.getFechaInicio(), existente.getFechaFin(), existente.getIdCargo())) {
            throw new BusinessException("La usuaria ya tiene el cargo " + existente.getNombreCargo() + " en fechas que se cruzan.");
        }
        ciS.update(existente);
        CargoInstitucionalDTO responseDTO = modelMapper.map(existente, CargoInstitucionalDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CargoInstitucional x = ciS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El cargo institucional no existe."));
        ciS.delete(x.getIdCargo());
        return ResponseEntity.noContent().build();
    }


}
