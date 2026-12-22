package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ContarDTO;
import pe.edu.upc.buckner_backend.dtos.PeriodoDelegadaDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoDelegada;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/periodos-delegada")
public class PeriodoDelegadaController {
    private final ModelMapper modelMapper;
    private final IPeriodoDelegadaService pS;
    private final IUsersService uS;

    public PeriodoDelegadaController(ModelMapper modelMapper, IPeriodoDelegadaService pS, IUsersService uS) {
        this.modelMapper = modelMapper;
        this.pS = pS;
        this.uS = uS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<PeriodoDelegadaDTO>> listar() {
        List<PeriodoDelegadaDTO> lista = pS.list()
                .stream()
                .map(p -> {
                    PeriodoDelegadaDTO dto = modelMapper.map(p, PeriodoDelegadaDTO.class);
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<PeriodoDelegadaDTO> buscarId(@PathVariable Long id) {
        PeriodoDelegada p = pS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El período de delegación no existe."));

        PeriodoDelegadaDTO dto = modelMapper.map(p, PeriodoDelegadaDTO.class);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<PeriodoDelegadaDTO> registrar(@Valid @RequestBody PeriodoDelegadaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        if (("PROGRAMADA".equalsIgnoreCase(dto.getEstado()) || "ACTIVA".equalsIgnoreCase(dto.getEstado()))
                && pS.existeCruce(dto.getFechaInicio(), dto.getFechaFin(), null)) {
            throw new BusinessException("Las fechas se cruzan con otro período de delegada PROGRAMADA o ACTIVA.");
        }
        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria no existe."));

        if ("ACTIVA".equalsIgnoreCase(dto.getEstado()) && pS.existeEstado("ACTIVA")) {
            throw new BusinessException("Ya existe un período de delegada en estado ACTIVA.");
        }

        PeriodoDelegada periodo = modelMapper.map(dto, PeriodoDelegada.class);
        periodo.setIdPeriodo(null);
        periodo.setEstado(dto.getEstado().toUpperCase());
        periodo.setUser(user);
        Users registradora = null;
        if (dto.getIdRegistradoPor() != null) {
            registradora = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe una usuaria con el id: " + dto.getIdRegistradoPor()));
        }
        periodo.setRegistradoPor(registradora);
        periodo.setFechaRegistro(LocalDateTime.now());

        pS.insert(periodo);

        PeriodoDelegadaDTO responseDTO = modelMapper.map(periodo, PeriodoDelegadaDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(periodo.getIdPeriodo())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<PeriodoDelegadaDTO> actualizar(@Valid @RequestBody PeriodoDelegadaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        if (("PROGRAMADA".equalsIgnoreCase(dto.getEstado()) || "ACTIVA".equalsIgnoreCase(dto.getEstado()))
                && pS.existeCruce(dto.getFechaInicio(), dto.getFechaFin(), dto.getIdPeriodo())) {
            throw new BusinessException("Las fechas se cruzan con otro período de delegada PROGRAMADA o ACTIVA.");
        }
        PeriodoDelegada existente = pS.listId(dto.getIdPeriodo())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un período con el id: " + dto.getIdPeriodo()));

        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una usuaria con el id: " + dto.getIdUsuario()));

        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEstado(dto.getEstado().toUpperCase());
        existente.setMotivoCambio(dto.getMotivoCambio());
        existente.setUser(user);
        existente.setFechaFinEfectiva(dto.getFechaFinEfectiva());
        Users registradora = null;
        if (dto.getIdRegistradoPor() != null) {
            registradora = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe una usuaria con el id: " + dto.getIdRegistradoPor()));
        }
        existente.setRegistradoPor(registradora);

        pS.update(existente);

        PeriodoDelegadaDTO responseDTO = modelMapper.map(existente, PeriodoDelegadaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PeriodoDelegada p = pS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El período de delegación no existe."));

        pS.delete(p.getIdPeriodo());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/queries")
    public ResponseEntity<List<ContarDTO>> contarPeriodos() {
        List<ContarDTO> lista = pS.contarPeriodosPorUsuaria()
                .stream()
                .map(item -> {
                    ContarDTO dto = new ContarDTO();
                    dto.setName((String) item[0]);
                    dto.setQuantity(((Number) item[1]).intValue());
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }
}
