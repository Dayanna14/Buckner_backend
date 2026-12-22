package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.securities.UsuariaActual;

import pe.edu.upc.buckner_backend.entities.Zona;

import org.springframework.beans.factory.annotation.Value;

import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaZonaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IExcepcionTurnoService;

import pe.edu.upc.buckner_backend.entities.RevisionItem;

import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRevisionItemService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ContarDTO;
import pe.edu.upc.buckner_backend.dtos.EntregaLimpiezaDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/entregas-limpieza")
public class EntregaLimpiezaController {
    private final UsuariaActual usuariaActual;
    private final IGrupoLimpiezaZonaService glzS;

    // Plazo de revisión (RN-44/RN-45), el mismo que usa la aceptación automática
    @Value("${redbeca.limpieza.horas-revision:24}")
    private int horasRevision;
    private final IExcepcionTurnoService etS;
    private final IRevisionItemService riS;
    private final IItemRevisionZonaService irzS;
    private final IEntregaLimpiezaService eS;
    private final ITurnoService tS;
    private final IUsersService uS;
    private final ModelMapper modelMapper;

    public EntregaLimpiezaController(IEntregaLimpiezaService eS, ITurnoService tS, IUsersService uS, ModelMapper modelMapper, IItemRevisionZonaService irzS, IRevisionItemService riS, IExcepcionTurnoService etS, IGrupoLimpiezaZonaService glzS, UsuariaActual usuariaActual) {
        this.usuariaActual = usuariaActual;
        this.glzS = glzS;
        this.etS = etS;
        this.riS = riS;
        this.irzS = irzS;
        this.eS = eS;
        this.tS = tS;
        this.uS = uS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<EntregaLimpiezaDTO> registrar(@Valid @RequestBody EntregaLimpiezaDTO dto) {
        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + dto.getIdTurno()
                ));

        Users revisora = null;
        if (dto.getIdRevisora() != null) {
            revisora = uS.listId(dto.getIdRevisora())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La revisora no existe con el id: " + dto.getIdRevisora()
                    ));
        }

        EntregaLimpieza entrega = modelMapper.map(dto, EntregaLimpieza.class);
        entrega.setIdEntrega(null); // el front envía id 0 al registrar
        entrega.setFechaEntrega(dto.getFechaEntrega() != null ? dto.getFechaEntrega() : LocalDateTime.now());
        entrega.setEstadoRevision(dto.getEstadoRevision() != null ? dto.getEstadoRevision() : "PENDIENTE");
        if ("ACEPTADA".equalsIgnoreCase(entrega.getEstadoRevision())) {
            throw new BusinessException("Una entrega nueva no puede registrarse como ACEPTADA: primero se revisan sus ítems.");
        }
        entrega.setObservacionRevision(dto.getObservacionRevision());
        entrega.setFechaRevision(dto.getFechaRevision());
        entrega.setTurno(turno);
        entrega.setRevisora(revisora);
        if (!"LIMPIEZA".equalsIgnoreCase(turno.getTipoActividad())) {
            throw new BusinessException("El turno " + turno.getIdTurno() + " no es de LIMPIEZA.");
        }
        if (revisora != null && revisora.getId().equals(turno.getUser().getId())) {
            throw new BusinessException("La usuaria del turno no puede revisar su propia entrega.");
        }
        entrega.setFechaLimiteRevision(dto.getFechaLimiteRevision() != null
                ? dto.getFechaLimiteRevision()
                : entrega.getFechaEntrega().plusHours(horasRevision));
        entrega.setFechaLimiteCorreccion(dto.getFechaLimiteCorreccion());
        entrega.setTipoAceptacion(dto.getTipoAceptacion() != null ? dto.getTipoAceptacion().toUpperCase() : null);
        entrega.setMotivoExcepcion(dto.getMotivoExcepcion());

        // Entrega fuera de plazo: solo con una excepción APROBADA para ese turno
        if (entrega.getFechaEntrega().toLocalDate().isAfter(turno.getFechaProgramada())) {
            if (!etS.tieneExcepcionAprobada(turno.getIdTurno())) {
                throw new BusinessException("El plazo del turno venció el " + turno.getFechaProgramada()
                        + ". Para entregar después se necesita una excepción APROBADA.");
            }
        }
        usuariaActual.exigir(turno.getUser(), "Solo la responsable del turno puede registrar su entrega.");
        eS.insert(entrega);

        EntregaLimpiezaDTO responseDTO = modelMapper.map(entrega, EntregaLimpiezaDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entrega.getIdEntrega())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<EntregaLimpiezaDTO>> listar() {
        List<EntregaLimpiezaDTO> lista = eS.list()
                .stream()
                .map(entregaLimpieza -> modelMapper.map(entregaLimpieza, EntregaLimpiezaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntregaLimpiezaDTO> buscarId(@PathVariable Long id) {
        EntregaLimpieza entrega = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + id
                ));

        EntregaLimpiezaDTO responseDTO = modelMapper.map(entrega, EntregaLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping
    public ResponseEntity<EntregaLimpiezaDTO> actualizar(@Valid @RequestBody EntregaLimpiezaDTO dto) {
        EntregaLimpieza entrega = eS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una entrega de limpieza con el id: " + dto.getIdEntrega()
                ));

        if (entrega.getEstadoRevision() != null && entrega.getEstadoRevision().toUpperCase().startsWith("ACEPTADA")) {
            throw new BusinessException("La entrega ya fue aceptada definitivamente y no se puede volver a revisar.");
        }

        Turno turno = tS.listId(dto.getIdTurno())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El turno no existe con el id: " + dto.getIdTurno()
                ));

        Users revisora = null;
        if (dto.getIdRevisora() != null) {
            revisora = uS.listId(dto.getIdRevisora())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "La revisora no existe con el id: " + dto.getIdRevisora()
                    ));
        }

        entrega.setUrlEvidencia(dto.getUrlEvidencia());
        entrega.setComentarioUsuaria(dto.getComentarioUsuaria());
        if (dto.getFechaEntrega() != null) {
            entrega.setFechaEntrega(dto.getFechaEntrega());
        }
        // Según asignación: el resultado de la revisión lo registra la receptora; la evidencia, la responsable
        boolean cambiaEstado = dto.getEstadoRevision() != null && !dto.getEstadoRevision().equalsIgnoreCase(entrega.getEstadoRevision());
        if (cambiaEstado) {
            usuariaActual.exigir(entrega.getRevisora(), "Solo la receptora asignada puede aceptar o rechazar esta entrega.");
        } else {
            usuariaActual.exigir(entrega.getTurno().getUser(), "Solo la responsable del turno puede modificar su entrega.");
        }
        if (dto.getEstadoRevision() != null) {
            entrega.setEstadoRevision(dto.getEstadoRevision());
        }
        entrega.setObservacionRevision(dto.getObservacionRevision());
        entrega.setFechaRevision(dto.getFechaRevision());
        entrega.setTurno(turno);
        entrega.setRevisora(revisora);
        if (!"LIMPIEZA".equalsIgnoreCase(turno.getTipoActividad())) {
            throw new BusinessException("El turno " + turno.getIdTurno() + " no es de LIMPIEZA.");
        }
        if (revisora != null && revisora.getId().equals(turno.getUser().getId())) {
            throw new BusinessException("La usuaria del turno no puede revisar su propia entrega.");
        }
        entrega.setFechaLimiteRevision(dto.getFechaLimiteRevision());
        entrega.setFechaLimiteCorreccion(dto.getFechaLimiteCorreccion());
        entrega.setTipoAceptacion(dto.getTipoAceptacion() != null ? dto.getTipoAceptacion().toUpperCase() : null);
        entrega.setMotivoExcepcion(dto.getMotivoExcepcion());

        // Solo se acepta si todos los ítems obligatorios de la zona (o de las zonas del grupo) están cumplidos
        if ("ACEPTADA".equalsIgnoreCase(entrega.getEstadoRevision())) {
            if (entrega.getTurno().getZona() == null && entrega.getTurno().getGrupoLimpieza() == null) {
                throw new BusinessException("El turno no tiene zona ni grupo de limpieza asignado.");
            }
            List<String> pendientes = riS.obligatoriosSinCumplir(entrega.getIdEntrega(), entrega.getTurno().getIdTurno());
            if (!pendientes.isEmpty()) {
                throw new BusinessException("No se puede aceptar: el ítem obligatorio \"" + pendientes.get(0) + "\" no está marcado como cumplido.");
            }
        }
        eS.update(entrega);

        EntregaLimpiezaDTO responseDTO = modelMapper.map(entrega, EntregaLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        EntregaLimpieza entrega = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La entrega de limpieza no existe con el id: " + id
                ));
        eS.delete(entrega.getIdEntrega());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estado")
    public ResponseEntity<List<EntregaLimpiezaDTO>> listarPorEstado(@RequestParam String estadoRevision) {
        List<EntregaLimpiezaDTO> lista = eS.listarPorEstadoRevision(estadoRevision)
                .stream()
                .map(entregaLimpieza -> modelMapper.map(entregaLimpieza, EntregaLimpiezaDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/queries")
    public ResponseEntity<List<ContarDTO>> contarEntregasPorZona() {
        List<ContarDTO> lista = eS.contarEntregasPorZona()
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
