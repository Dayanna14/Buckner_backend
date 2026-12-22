package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IParticipacionActividadService;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ContarDTO;
import pe.edu.upc.buckner_backend.dtos.TurnoDTO;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/turnos")
public class TurnoController {
    private final IParticipacionActividadService paS;
    private final ITurnoService tS;
    private final IUsersService uS;
    private final IZonaService zS;
    private final ModelMapper modelMapper;
    private final IGrupoLimpiezaService glS;

    public TurnoController(ITurnoService tS, IUsersService uS, IZonaService zS, ModelMapper modelMapper, IGrupoLimpiezaService glS, IParticipacionActividadService paS) {
        this.paS = paS;
        this.glS = glS;
        this.tS = tS;
        this.uS = uS;
        this.zS = zS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<TurnoDTO> registrar(@Valid @RequestBody TurnoDTO dto) {
        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La usuaria no existe con el id: " + dto.getIdUsuario()
                ));

        Zona zona = null;
        if (dto.getIdZona() != null) {
            zona = zS.listId(dto.getIdZona())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La zona no existe con el id: " + dto.getIdZona()
                    ));
        }

        Turno turno = modelMapper.map(dto, Turno.class);
        turno.setIdTurno(null); // el front envía id 0 al registrar
        turno.setUser(user);
        turno.setZona(zona);
        GrupoLimpieza grupo = null;
        if (dto.getIdGrupoLimpieza() != null) {
            grupo = glS.listId(dto.getIdGrupoLimpieza())
                    .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe con el id: " + dto.getIdGrupoLimpieza()));
        }
        turno.setGrupoLimpieza(grupo);
        turno.setOrigen(dto.getOrigen() != null ? dto.getOrigen().toUpperCase() : "MANUAL");
        turno.setFechaGeneracion(dto.getFechaGeneracion() != null ? dto.getFechaGeneracion() : LocalDateTime.now());

        if (!Boolean.TRUE.equals(turno.getUser().getEnabled())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " está deshabilitada y no puede recibir turnos.");
        }
        if (turno.getUser().getFechaEgreso() != null && !turno.getFechaProgramada().isBefore(turno.getUser().getFechaEgreso())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " egresa el " + turno.getUser().getFechaEgreso() + " y no puede recibir turnos desde esa fecha.");
        }
        if (!paS.participaActiva(turno.getUser().getId(), turno.getTipoActividad())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " no tiene participación activa en " + turno.getTipoActividad() + ".");
        }
        if (tS.existeTurnoMismoDia(turno.getUser().getId(), turno.getFechaProgramada(), turno.getTipoActividad(), null)) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " ya tiene un turno de " + turno.getTipoActividad() + " el " + turno.getFechaProgramada() + ".");
        }
        if (turno.getZona() != null && !Boolean.TRUE.equals(turno.getZona().getActiva())) {
            throw new BusinessException("La zona " + turno.getZona().getNombre() + " está inactiva.");
        }
        tS.insert(turno);

        TurnoDTO responseDTO = modelMapper.map(turno, TurnoDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(turno.getIdTurno())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<TurnoDTO>> listar() {
        List<TurnoDTO> lista = tS.list()
                .stream()
                .map(turno -> modelMapper.map(turno, TurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<TurnoDTO> buscarId(@PathVariable Long id) {
        Turno turno = tS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + id
                ));

        return ResponseEntity.ok(modelMapper.map(turno, TurnoDTO.class));
    }

    @PutMapping
    public ResponseEntity<TurnoDTO> actualizar(@Valid @RequestBody TurnoDTO dto) {
        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un turno con el id: " + dto.getIdTurno()
                ));

        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La usuaria no existe con el id: " + dto.getIdUsuario()
                ));

        Zona zona = null;
        if (dto.getIdZona() != null) {
            zona = zS.listId(dto.getIdZona())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La zona no existe con el id: " + dto.getIdZona()
                    ));
        }

        Zona zonaAnterior = turno.getZona();
        turno.setTipoActividad(dto.getTipoActividad());
        turno.setFechaProgramada(dto.getFechaProgramada());
        turno.setEstado(dto.getEstado());
        turno.setObservaciones(dto.getObservaciones());
        turno.setUser(user);
        turno.setZona(zona);
        GrupoLimpieza grupo = null;
        if (dto.getIdGrupoLimpieza() != null) {
            grupo = glS.listId(dto.getIdGrupoLimpieza())
                    .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe con el id: " + dto.getIdGrupoLimpieza()));
        }
        turno.setGrupoLimpieza(grupo);
        turno.setOrigen(dto.getOrigen() != null ? dto.getOrigen().toUpperCase() : "MANUAL");
        turno.setFechaGeneracion(dto.getFechaGeneracion() != null ? dto.getFechaGeneracion() : LocalDateTime.now());

        if (!Boolean.TRUE.equals(turno.getUser().getEnabled())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " está deshabilitada y no puede recibir turnos.");
        }
        if (turno.getUser().getFechaEgreso() != null && !turno.getFechaProgramada().isBefore(turno.getUser().getFechaEgreso())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " egresa el " + turno.getUser().getFechaEgreso() + " y no puede recibir turnos desde esa fecha.");
        }
        if (!paS.participaActiva(turno.getUser().getId(), turno.getTipoActividad())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " no tiene participación activa en " + turno.getTipoActividad() + ".");
        }
        if (tS.existeTurnoMismoDia(turno.getUser().getId(), turno.getFechaProgramada(), turno.getTipoActividad(), turno.getIdTurno())) {
            throw new BusinessException("La usuaria " + turno.getUser().getApodo() + " ya tiene un turno de " + turno.getTipoActividad() + " el " + turno.getFechaProgramada() + ".");
        }
        // la zona inactiva solo se revisa si se cambió de zona
        if (turno.getZona() != null && (zonaAnterior == null || !zonaAnterior.getIdZona().equals(turno.getZona().getIdZona()))
                && !Boolean.TRUE.equals(turno.getZona().getActiva())) {
            throw new BusinessException("La zona " + turno.getZona().getNombre() + " está inactiva.");
        }
        tS.update(turno);

        return ResponseEntity.ok(modelMapper.map(turno, TurnoDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Turno turno = tS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + id
                ));
        tS.delete(turno.getIdTurno());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<TurnoDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<TurnoDTO> lista = tS.listarPorUsuario(idUsuario)
                .stream()
                .map(turno -> modelMapper.map(turno, TurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/actividad")
    public ResponseEntity<List<TurnoDTO>> listarPorActividad(@RequestParam String tipoActividad) {
        List<TurnoDTO> lista = tS.listarPorActividad(tipoActividad)
                .stream()
                .map(turno -> modelMapper.map(turno, TurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/fechas")
    public ResponseEntity<List<TurnoDTO>> listarPorFechas(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        List<TurnoDTO> lista = tS.listarPorRangoFechas(inicio, fin)
                .stream()
                .map(turno -> modelMapper.map(turno, TurnoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/queries")
    public ResponseEntity<List<ContarDTO>> contarTurnosPorUsuaria() {
        List<ContarDTO> lista = tS.contarTurnosPorUsuaria()
                .stream()
                .map(item -> {
                    ContarDTO dto = new ContarDTO();
                    dto.setName((String) item[0]);
                    dto.setQuantity(((Number) item[1]).intValue());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

}
