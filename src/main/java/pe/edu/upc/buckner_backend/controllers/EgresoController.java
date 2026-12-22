package pe.edu.upc.buckner_backend.controllers;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.dtos.PendienteEgresoDTO;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.EgresoDTO;
import pe.edu.upc.buckner_backend.entities.Egreso;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEgresoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/egresos")
public class EgresoController {
    private final ModelMapper modelMapper;
    private final IEgresoService eS;
    private final IUsersService uS;

    public EgresoController(IEgresoService eS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.eS = eS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<EgresoDTO> registrar(@Valid @RequestBody EgresoDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        Egreso x = modelMapper.map(dto, Egreso.class);
        x.setIdEgreso(null); // el front envía id 0 al registrar
        x.setUsuario(usuario);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setRegistradoPor(registradoPor);
        if (x.getEstado() == null) {
            x.setEstado("PROGRAMADO");
        }

        if (usuario.getFechaIngreso() != null && (x.getFechaProgramada().isBefore(usuario.getFechaIngreso())
                || (x.getFechaEfectiva() != null && x.getFechaEfectiva().isBefore(usuario.getFechaIngreso())))) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso (" + usuario.getFechaIngreso() + ").");
        }
        eS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdEgreso())
                .toUri();

        EgresoDTO responseDTO = modelMapper.map(x, EgresoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping
    public ResponseEntity<List<EgresoDTO>> listar() {
        List<EgresoDTO> lista = eS.list()
                .stream()
                .map(egreso -> modelMapper.map(egreso, EgresoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/{id}")
    public ResponseEntity<EgresoDTO> buscarId(@PathVariable Long id) {
        Egreso x = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El egreso no existe."));
        EgresoDTO responseDTO = modelMapper.map(x, EgresoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<EgresoDTO>> listarPorEstado(@PathVariable String estado) {
        List<EgresoDTO> lista = eS.listarPorEstado(estado)
                .stream()
                .map(egreso -> modelMapper.map(egreso, EgresoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<EgresoDTO> actualizar(@Valid @RequestBody EgresoDTO dto) {
        Egreso existente = eS.listId(dto.getIdEgreso())
                .orElseThrow(() -> new ResourceNotFoundException("El egreso con id " + dto.getIdEgreso() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        existente.setUsuario(usuario);
        existente.setFechaProgramada(dto.getFechaProgramada());
        existente.setFechaEfectiva(dto.getFechaEfectiva());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        existente.setRegistradoPor(registradoPor);
        if (existente.getEstado() == null) {
            existente.setEstado("PROGRAMADO");
        }

        if (usuario.getFechaIngreso() != null && (existente.getFechaProgramada().isBefore(usuario.getFechaIngreso())
                || (existente.getFechaEfectiva() != null && existente.getFechaEfectiva().isBefore(usuario.getFechaIngreso())))) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso (" + usuario.getFechaIngreso() + ").");
        }
        eS.update(existente);
        EgresoDTO responseDTO = modelMapper.map(existente, EgresoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Egreso x = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El egreso no existe."));
        eS.delete(x.getIdEgreso());
        return ResponseEntity.noContent().build();
    }

    // HU-098: responsabilidades de la beneficiaria que egresa. Los turnos se muestran desde 30 días antes de la salida
    // para distinguir los cumplidos, los pendientes y los reasignados (con sustituta en /api/excepciones-turno)
    @GetMapping("/{id}/pendientes")
    public ResponseEntity<List<PendienteEgresoDTO>> pendientes(@PathVariable Long id) {
        Egreso egreso = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el egreso con el id: " + id));
        List<PendienteEgresoDTO> lista = eS.pendientesDeUsuaria(egreso.getUsuario().getId(), egreso.getFechaProgramada().minusDays(30))
                .stream()
                .map(item -> {
                    PendienteEgresoDTO dto = new PendienteEgresoDTO();
                    dto.setTipo((String) item[0]);
                    dto.setId(((Number) item[1]).longValue());
                    dto.setDetalle((String) item[2]);
                    dto.setFecha((LocalDate) item[3]);
                    dto.setEstado((String) item[4]);
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }
}
