package pe.edu.upc.buckner_backend.controllers;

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
@RequestMapping("/api/turnos")
public class TurnoController {
    private final ITurnoService tS;
    private final IUsersService uS;
    private final IZonaService zS;
    private final ModelMapper modelMapper;
    private final IGrupoLimpiezaService glS;

    public TurnoController(ITurnoService tS, IUsersService uS, IZonaService zS, ModelMapper modelMapper, IGrupoLimpiezaService glS) {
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

        Turno turno = new Turno();
        turno.setTipoActividad(dto.getTipoActividad());
        turno.setFechaProgramada(dto.getFechaProgramada());
        turno.setEstado(dto.getEstado());
        turno.setObservaciones(dto.getObservaciones());
        turno.setUser(user);
        turno.setZona(zona);
        turno.setGrupoLimpieza(buscarGrupo(dto.getIdGrupoLimpieza()));
        turno.setOrigen(dto.getOrigen() != null ? dto.getOrigen().toUpperCase() : "MANUAL");
        turno.setFechaGeneracion(dto.getFechaGeneracion() != null ? dto.getFechaGeneracion() : LocalDateTime.now());

        tS.insert(turno);

        TurnoDTO responseDTO = convertirADTO(turno);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(turno.getIdTurno())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<TurnoDTO>> listar() {
        List<TurnoDTO> lista = tS.list()
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurnoDTO> buscarId(@PathVariable Long id) {
        Turno turno = tS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + id
                ));

        return ResponseEntity.ok(convertirADTO(turno));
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

        turno.setTipoActividad(dto.getTipoActividad());
        turno.setFechaProgramada(dto.getFechaProgramada());
        turno.setEstado(dto.getEstado());
        turno.setObservaciones(dto.getObservaciones());
        turno.setUser(user);
        turno.setZona(zona);
        turno.setGrupoLimpieza(buscarGrupo(dto.getIdGrupoLimpieza()));
        turno.setOrigen(dto.getOrigen() != null ? dto.getOrigen().toUpperCase() : "MANUAL");
        turno.setFechaGeneracion(dto.getFechaGeneracion() != null ? dto.getFechaGeneracion() : LocalDateTime.now());

        tS.update(turno);

        return ResponseEntity.ok(convertirADTO(turno));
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

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<TurnoDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<TurnoDTO> lista = tS.listarPorUsuario(idUsuario)
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/actividad")
    public ResponseEntity<List<TurnoDTO>> listarPorActividad(@RequestParam String tipoActividad) {
        List<TurnoDTO> lista = tS.listarPorActividad(tipoActividad)
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/fechas")
    public ResponseEntity<List<TurnoDTO>> listarPorFechas(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        List<TurnoDTO> lista = tS.listarPorRangoFechas(inicio, fin)
                .stream()
                .map(this::convertirADTO)
                .toList();

        return ResponseEntity.ok(lista);
    }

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

    private GrupoLimpieza buscarGrupo(Long idGrupo) {
        if (idGrupo == null) {
            return null;
        }
        return glS.listId(idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe con el id: " + idGrupo));
    }

    private TurnoDTO convertirADTO(Turno turno) {
        TurnoDTO dto = modelMapper.map(turno, TurnoDTO.class);
        dto.setIdUsuario(turno.getUser().getId());
        if (turno.getZona() != null) {
            dto.setIdZona(turno.getZona().getIdZona());
        }
        dto.setIdGrupoLimpieza(turno.getGrupoLimpieza() != null ? turno.getGrupoLimpieza().getIdGrupo() : null);
        return dto;
    }
}
