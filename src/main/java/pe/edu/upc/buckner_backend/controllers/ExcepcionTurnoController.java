package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ExcepcionTurnoDTO;
import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IExcepcionTurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/excepciones-turno")
public class ExcepcionTurnoController {
    private final ModelMapper modelMapper;
    private final IPeriodoDelegadaService pdS;
    private final IExcepcionTurnoService etS;
    private final ITurnoService tS;
    private final IUsersService uS;

    public ExcepcionTurnoController(IExcepcionTurnoService etS, ITurnoService tS, IUsersService uS, IPeriodoDelegadaService pdS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.pdS = pdS;
        this.etS = etS;
        this.tS = tS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<ExcepcionTurnoDTO> registrar(@Valid @RequestBody ExcepcionTurnoDTO dto) {
        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException("El turno con id " + dto.getIdTurno() + " no existe."));

        Users sustituta = null;
        if (dto.getIdSustituta() != null) {
            sustituta = uS.listId(dto.getIdSustituta())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdSustituta() + " no existe."));
        }

        Users autorizadoPor = null;
        if (dto.getIdAutorizadoPor() != null) {
            autorizadoPor = uS.listId(dto.getIdAutorizadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAutorizadoPor() + " no existe."));
        }

        ExcepcionTurno x = modelMapper.map(dto, ExcepcionTurno.class);
        x.setIdExcepcion(null); // el front envía id 0 al registrar
        x.setTurno(turno);
        x.setSustituta(sustituta);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setAutorizadoPor(autorizadoPor);
        if (x.getEstado() == null) {
            x.setEstado("PENDIENTE");
        }
        if (x.getFechaRegistro() == null) {
            x.setFechaRegistro(LocalDateTime.now());
        }

        if (autorizadoPor != null && pdS.delegadaFueraDePeriodo(autorizadoPor.getId())) {
            throw new BusinessException(autorizadoPor.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
        etS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdExcepcion())
                .toUri();

        ExcepcionTurnoDTO responseDTO = modelMapper.map(x, ExcepcionTurnoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ExcepcionTurnoDTO>> listar() {
        List<ExcepcionTurnoDTO> lista = etS.list()
                .stream()
                .map(excepcionTurno -> modelMapper.map(excepcionTurno, ExcepcionTurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ExcepcionTurnoDTO> buscarId(@PathVariable Long id) {
        ExcepcionTurno x = etS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno no existe."));
        ExcepcionTurnoDTO responseDTO = modelMapper.map(x, ExcepcionTurnoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/turno/{idTurno}")
    public ResponseEntity<List<ExcepcionTurnoDTO>> listarPorTurno(@PathVariable Long idTurno) {
        List<ExcepcionTurnoDTO> lista = etS.listarPorTurno(idTurno)
                .stream()
                .map(excepcionTurno -> modelMapper.map(excepcionTurno, ExcepcionTurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ExcepcionTurnoDTO>> listarPorEstado(@PathVariable String estado) {
        List<ExcepcionTurnoDTO> lista = etS.listarPorEstado(estado)
                .stream()
                .map(excepcionTurno -> modelMapper.map(excepcionTurno, ExcepcionTurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ExcepcionTurnoDTO> actualizar(@Valid @RequestBody ExcepcionTurnoDTO dto) {
        ExcepcionTurno existente = etS.listId(dto.getIdExcepcion())
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno con id " + dto.getIdExcepcion() + " no existe."));

        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException("El turno con id " + dto.getIdTurno() + " no existe."));

        Users sustituta = null;
        if (dto.getIdSustituta() != null) {
            sustituta = uS.listId(dto.getIdSustituta())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdSustituta() + " no existe."));
        }

        Users autorizadoPor = null;
        if (dto.getIdAutorizadoPor() != null) {
            autorizadoPor = uS.listId(dto.getIdAutorizadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAutorizadoPor() + " no existe."));
        }

        existente.setTurno(turno);
        existente.setSustituta(sustituta);
        existente.setMotivo(dto.getMotivo());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setAutorizadoPor(autorizadoPor);
        existente.setFechaRegistro(dto.getFechaRegistro());
        if (existente.getEstado() == null) {
            existente.setEstado("PENDIENTE");
        }
        if (existente.getFechaRegistro() == null) {
            existente.setFechaRegistro(LocalDateTime.now());
        }

        if (autorizadoPor != null && pdS.delegadaFueraDePeriodo(autorizadoPor.getId())) {
            throw new BusinessException(autorizadoPor.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
        etS.update(existente);
        ExcepcionTurnoDTO responseDTO = modelMapper.map(existente, ExcepcionTurnoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ExcepcionTurno x = etS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La excepción de turno no existe."));
        etS.delete(x.getIdExcepcion());
        return ResponseEntity.noContent().build();
    }


}
