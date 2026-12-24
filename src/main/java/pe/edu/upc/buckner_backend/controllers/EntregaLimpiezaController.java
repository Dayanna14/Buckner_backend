package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.dtos.IntervencionEntregaDTO;
import pe.edu.upc.buckner_backend.entities.HistorialEntrega;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialEntregaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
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
import pe.edu.upc.buckner_backend.automatizaciones.AutomatizacionesRedBeca;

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
    private final INotificacionService nS;
    private final IHistorialEntregaService heS;
    private final ModelMapper modelMapper;

    // RN-46: días que tiene la responsable para corregir una entrega rechazada
    @Value("${redbeca.limpieza.dias-correccion:7}")
    private int diasCorreccion;

    public EntregaLimpiezaController(IEntregaLimpiezaService eS, ITurnoService tS, IUsersService uS, ModelMapper modelMapper, IItemRevisionZonaService irzS, IRevisionItemService riS, IExcepcionTurnoService etS, IGrupoLimpiezaZonaService glzS, UsuariaActual usuariaActual, INotificacionService nS, IHistorialEntregaService heS) {
        this.nS = nS;
        this.heS = heS;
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
        entrega.setIntento(1);
        entrega.setDecisionAdmin(null); // la decisión solo se registra en /intervencion
        eS.insert(entrega);

        // CA-HU030-01 / RF-40: la receptora recibe una notificación de la entrega
        if (revisora != null) {
            nS.notificar(revisora, "ENTREGA", turno.getUser().getApodo() + " registró la entrega de limpieza "
                    + entrega.getIdEntrega() + ". Está pendiente de tu revisión.", entrega.getIdEntrega());
        }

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
        String estadoAnterior = entrega.getEstadoRevision() == null ? "PENDIENTE" : entrega.getEstadoRevision().toUpperCase();
        String estadoNuevo = dto.getEstadoRevision() == null ? estadoAnterior : dto.getEstadoRevision().toUpperCase();
        boolean cambiaEstado = !estadoNuevo.equals(estadoAnterior);
        // CA-HU028-03: la responsable corrige y pide una nueva revisión (de RECHAZADA vuelve a PENDIENTE)
        boolean nuevaRevision = "RECHAZADA".equals(estadoAnterior) && "PENDIENTE".equals(estadoNuevo);

        // La compañera vuelve a mirar una limpieza ya corregida y pide otra corrección (OBSERVADA -> OBSERVADA, con otra fecha de revisión)
        boolean otraCorreccion = "OBSERVADA".equals(estadoAnterior) && "OBSERVADA".equals(estadoNuevo)
                && dto.getFechaRevision() != null && !dto.getFechaRevision().equals(entrega.getFechaRevision());

        // Según asignación: el resultado de la revisión lo registra la receptora; la evidencia y las correcciones, la responsable
        if ((cambiaEstado && !nuevaRevision) || otraCorreccion) {
            usuariaActual.exigir(entrega.getRevisora(), "Solo la receptora asignada puede aceptar o rechazar esta entrega.");
        } else {
            usuariaActual.exigir(entrega.getTurno().getUser(), "Solo la responsable del turno puede modificar su entrega.");
        }
        if (nuevaRevision && entrega.getFechaLimiteCorreccion() != null && LocalDateTime.now().isAfter(entrega.getFechaLimiteCorreccion())) {
            throw new BusinessException("Venció el plazo de corrección (" + entrega.getFechaLimiteCorreccion().toLocalDate()
                    + "). El equipo técnico debe intervenir para dar un nuevo plazo.");
        }
        // RN-43: todo rechazo debe incluir sus observaciones
        if (cambiaEstado && "RECHAZADA".equals(estadoNuevo) && (dto.getObservacionRevision() == null || dto.getObservacionRevision().isBlank())) {
            throw new BusinessException("Para rechazar una entrega se deben escribir las observaciones.");
        }
        if (cambiaEstado || otraCorreccion) {
            entrega.setDecisionAdmin(null); // hay una revisión nueva: si no se ponen de acuerdo, la administración decide otra vez
        }
        if (otraCorreccion) {
            entrega.setFechaLimiteCorreccion(dto.getFechaLimiteCorreccion());
        }
        entrega.setEstadoRevision(estadoNuevo);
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
        if (dto.getFechaLimiteRevision() != null) {
            entrega.setFechaLimiteRevision(dto.getFechaLimiteRevision());
        }
        entrega.setTipoAceptacion(dto.getTipoAceptacion() != null ? dto.getTipoAceptacion().toUpperCase() : null);
        entrega.setMotivoExcepcion(dto.getMotivoExcepcion());

        // RN-46 / CA-HU028-05: el plazo de corrección lo calcula el servidor desde el rechazo (7 días)
        if (cambiaEstado && "RECHAZADA".equals(estadoNuevo)) {
            if (entrega.getFechaRevision() == null) {
                entrega.setFechaRevision(LocalDateTime.now());
            }
            entrega.setFechaLimiteCorreccion(LocalDateTime.now().plusDays(diasCorreccion));
        }
        // CA-HU028-03 y 04: nueva revisión, nuevo intento y nuevo plazo para revisar
        if (nuevaRevision) {
            entrega.setIntento((entrega.getIntento() == null ? 1 : entrega.getIntento()) + 1);
            entrega.setFechaEntrega(LocalDateTime.now());
            entrega.setFechaLimiteRevision(LocalDateTime.now().plusHours(horasRevision));
            entrega.setFechaRevision(null);
        }
        if (cambiaEstado && "ACEPTADA".equals(estadoNuevo) && entrega.getTipoAceptacion() == null) {
            entrega.setTipoAceptacion("EXPRESA");
        }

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

        if (cambiaEstado) {
            // RN-49 / CA-HU028-08: se conservan los intentos y las revisiones
            Users quien = usuariaActual.obtener().orElse(entrega.getTurno().getUser());
            HistorialEntrega historial = new HistorialEntrega();
            historial.setEntrega(entrega);
            historial.setEstadoAnterior(estadoAnterior);
            historial.setEstadoNuevo(estadoNuevo);
            historial.setObservacion(nuevaRevision ? "Nueva revisión solicitada (intento " + entrega.getIntento() + ")" : entrega.getObservacionRevision());
            historial.setUsuario(quien);
            historial.setFecha(LocalDateTime.now());
            heS.insert(historial);

            Users responsable = entrega.getTurno().getUser();
            if ("ACEPTADA".equals(estadoNuevo)) {
                // CA-HU030-02
                nS.notificar(responsable, "ENTREGA", "Tu entrega de limpieza " + entrega.getIdEntrega() + " fue aceptada.", entrega.getIdEntrega());
            } else if ("RECHAZADA".equals(estadoNuevo)) {
                // CA-HU030-03 / RF-118: la responsable recibe las observaciones y su plazo
                nS.notificar(responsable, "ENTREGA", "Tu entrega de limpieza " + entrega.getIdEntrega() + " fue rechazada. Observaciones: "
                        + entrega.getObservacionRevision() + ". Tienes hasta el " + entrega.getFechaLimiteCorreccion().toLocalDate() + " para corregir.", entrega.getIdEntrega());
                // CA-HU030-04 / RN-47: el equipo técnico se entera desde el primer rechazo
                for (Users admin : uS.buscarPorRolYEstado("ADMIN", true)) {
                    nS.notificar(admin, "RECHAZO_LIMPIEZA", "Se rechazó la entrega de limpieza " + entrega.getIdEntrega() + " de "
                            + responsable.getApodo() + " (intento " + entrega.getIntento() + "). Observaciones: " + entrega.getObservacionRevision(), entrega.getIdEntrega());
                }
            } else if (nuevaRevision && entrega.getRevisora() != null) {
                // CA-HU030-05: la receptora sabe que hay una nueva revisión pendiente
                nS.notificar(entrega.getRevisora(), "ENTREGA", responsable.getApodo() + " corrigió la entrega de limpieza " + entrega.getIdEntrega()
                        + " (intento " + entrega.getIntento() + "). Está pendiente de tu revisión.", entrega.getIdEntrega());
            }
        }

        EntregaLimpiezaDTO responseDTO = modelMapper.map(entrega, EntregaLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // HU-031 / RN-50: el equipo técnico interviene en una entrega rechazada y su decisión queda registrada
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/intervencion")
    public ResponseEntity<EntregaLimpiezaDTO> intervenir(@Valid @RequestBody IntervencionEntregaDTO dto) {
        EntregaLimpieza entrega = eS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una entrega de limpieza con el id: " + dto.getIdEntrega()));
        Users admin = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la administradora que interviene."));

        String decision = dto.getDecision().toUpperCase();
        String estadoAnterior = entrega.getEstadoRevision() == null ? "PENDIENTE" : entrega.getEstadoRevision().toUpperCase();
        if (estadoAnterior.startsWith("ACEPTADA")) {
            throw new BusinessException("La entrega ya fue aceptada: no necesita intervención.");
        }
        if (decision.equals("ACEPTAR")) {
            entrega.setEstadoRevision("ACEPTADA");
            entrega.setTipoAceptacion("EQUIPO_TECNICO");
            entrega.setFechaRevision(LocalDateTime.now());
        } else if (decision.equals("NUEVA_CORRECCION")) {
            // CA-HU031-04 / RN-51: se da un nuevo plazo. Queda OBSERVADA: ella puede corregirla en la app y su compañera la vuelve a revisar
            int dias = dto.getDiasAdicionales() != null ? dto.getDiasAdicionales() : diasCorreccion;
            LocalDateTime ahora = LocalDateTime.now(AutomatizacionesRedBeca.LIMA);
            entrega.setEstadoRevision("OBSERVADA");
            entrega.setFechaRevision(ahora);
            entrega.setFechaLimiteCorreccion(ahora.plusDays(dias));
        } else if (decision.equals("MANTENER_RECHAZO")) {
            entrega.setEstadoRevision("RECHAZADA");
            entrega.setFechaLimiteCorreccion(null); // caso cerrado: ya no corre ningún plazo
        } else {
            throw new BusinessException("La decisión debe ser ACEPTAR, NUEVA_CORRECCION o MANTENER_RECHAZO.");
        }
        entrega.setDecisionAdmin(decision);
        eS.update(entrega);

        // CA-HU031-03, 05, 07 y 09: queda la decisión, el motivo, quién la tomó y cuándo, sin borrar lo anterior
        HistorialEntrega historial = new HistorialEntrega();
        historial.setEntrega(entrega);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(entrega.getEstadoRevision());
        historial.setObservacion("Intervención del equipo técnico (" + decision + "): " + dto.getObservacion());
        historial.setUsuario(admin);
        historial.setFecha(LocalDateTime.now());
        heS.insert(historial);

        // CA-HU031-05: la responsable recibe la decisión, el motivo y, si corresponde, su nuevo plazo
        String resultado = switch (decision) {
            case "ACEPTAR" -> "la dio por aceptada";
            case "NUEVA_CORRECCION" -> "te dio un nuevo plazo hasta el " + entrega.getFechaLimiteCorreccion().toLocalDate() + " para corregirla";
            default -> "mantuvo el rechazo";
        };
        nS.notificar(entrega.getTurno().getUser(), "ENTREGA", "El equipo técnico revisó tu entrega de limpieza " + entrega.getIdEntrega()
                + " y " + resultado + ". Motivo: " + dto.getObservacion(), entrega.getIdEntrega());
        // A la compañera que revisó también se le cuenta en qué quedó
        if (entrega.getRevisora() != null) {
            String paraRevisora = switch (decision) {
                case "ACEPTAR" -> "la dio por buena";
                case "NUEVA_CORRECCION" -> "le dio plazo hasta el " + entrega.getFechaLimiteCorreccion().toLocalDate() + " para corregirla. Cuando la corrija, la vuelves a revisar";
                default -> "mantuvo el rechazo";
            };
            nS.notificar(entrega.getRevisora(), "ENTREGA", "El equipo técnico revisó la limpieza de " + entrega.getTurno().getUser().getApodo()
                    + " y " + paraRevisora + ". Motivo: " + dto.getObservacion(), entrega.getIdEntrega());
        }

        EntregaLimpiezaDTO responseDTO = modelMapper.map(entrega, EntregaLimpiezaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Borrar no es para todas: solo quien administra
    @PreAuthorize("hasAuthority('ADMIN')")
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
