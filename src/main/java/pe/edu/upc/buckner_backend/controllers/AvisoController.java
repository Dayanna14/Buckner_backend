package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialAvisoService;
import pe.edu.upc.buckner_backend.entities.Notificacion;
import pe.edu.upc.buckner_backend.entities.HistorialAviso;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AvisoDTO;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/avisos")
public class AvisoController {
    private final ModelMapper modelMapper;
    private final IAvisoService aS;
    private final IUsersService uS;
    private final IHistorialAvisoService haS;
    private final INotificacionService nS;
    private final UsuariaActual usuariaActual;

    public AvisoController(IAvisoService aS, IUsersService uS, ModelMapper modelMapper, IHistorialAvisoService haS,
                           INotificacionService nS, UsuariaActual usuariaActual) {
        this.modelMapper = modelMapper;
        this.aS = aS;
        this.uS = uS;
        this.haS = haS;
        this.nS = nS;
        this.usuariaActual = usuariaActual;
    }

    @PostMapping
    public ResponseEntity<AvisoDTO> registrar(@Valid @RequestBody AvisoDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        Aviso aviso = modelMapper.map(dto, Aviso.class);
        aviso.setIdAviso(null); // el front envía id 0 al registrar
        aviso.setFechaPublicacion(dto.getFechaPublicacion() != null ? dto.getFechaPublicacion() : LocalDateTime.now());
        aviso.setUsuario(usuario);

        aS.insert(aviso);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(aviso.getIdAviso())
                .toUri();

        AvisoDTO responseDTO = modelMapper.map(aviso, AvisoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AvisoDTO>> listar() {
        List<AvisoDTO> lista = aS.list()
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activos")
    public ResponseEntity<List<AvisoDTO>> listarActivos() {
        List<AvisoDTO> lista = aS.listarActivos()
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/tipo")
    public ResponseEntity<List<AvisoDTO>> listarPorTipo(@RequestParam String tipo) {
        List<AvisoDTO> lista = aS.listarPorTipo(tipo)
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AvisoDTO> actualizar(@Valid @RequestBody AvisoDTO dto) {
        Aviso existente = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un aviso con el id: " + dto.getIdAviso()));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        // CA-HU076-02 y 07: una delegada solo modifica sus propios avisos; ADMIN puede modificar cualquiera
        usuariaActual.exigir(existente.getUsuario(), "Solo la autora del aviso o una administradora puede modificarlo.");
        Users editora = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que modifica el aviso."));

        // CA-HU076-03, 04 y 08: se guarda la versión anterior, quién la cambió y cuándo
        boolean cambioImportante = !existente.getTitulo().equals(dto.getTitulo()) || !existente.getMensaje().equals(dto.getMensaje());
        HistorialAviso historial = new HistorialAviso();
        historial.setAviso(existente);
        historial.setAccion("MODIFICACION");
        historial.setTituloAnterior(existente.getTitulo());
        historial.setMensajeAnterior(existente.getMensaje());
        historial.setTipoAnterior(existente.getTipo());
        historial.setActivoAnterior(existente.getActivo());
        historial.setUsuario(editora);
        historial.setFecha(LocalDateTime.now());
        haS.insert(historial);

        existente.setTitulo(dto.getTitulo());
        existente.setMensaje(dto.getMensaje());
        existente.setTipo(dto.getTipo());
        if (dto.getFechaPublicacion() != null) {
            existente.setFechaPublicacion(dto.getFechaPublicacion());
        }
        existente.setActivo(dto.getActivo());
        existente.setUsuario(usuario);

        aS.update(existente);

        // CA-HU076-05: si cambió el título o el mensaje de un aviso vigente, se avisa a las usuarias activas
        if (cambioImportante && Boolean.TRUE.equals(existente.getActivo())) {
            for (Users destinataria : uS.listarActivas()) {
                Notificacion n = new Notificacion();
                n.setUsuario(destinataria);
                n.setTipo("AVISO");
                n.setMensaje("Se actualizó el aviso: " + existente.getTitulo());
                n.setFecha(LocalDateTime.now());
                n.setLeida(false);
                n.setIdEvento(existente.getIdAviso());
                nS.insert(n);
            }
        }

        AvisoDTO responseDTO = modelMapper.map(existente, AvisoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Aviso existente = aS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El aviso no existe!!."));
        // CA-HU077-05: una delegada solo retira sus propios avisos
        usuariaActual.exigir(existente.getUsuario(), "Solo la autora del aviso o una administradora puede retirarlo.");
        Users responsable = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que retira el aviso."));

        // CA-HU077-04: se conserva la fecha y la usuaria responsable del retiro
        HistorialAviso historial = new HistorialAviso();
        historial.setAviso(existente);
        historial.setAccion("RETIRO");
        historial.setTituloAnterior(existente.getTitulo());
        historial.setMensajeAnterior(existente.getMensaje());
        historial.setTipoAnterior(existente.getTipo());
        historial.setActivoAnterior(existente.getActivo());
        historial.setUsuario(responsable);
        historial.setFecha(LocalDateTime.now());
        haS.insert(historial);

        // Retiro controlado (tabla 7.15): el aviso deja de estar vigente, pero se conserva con sus lecturas
        existente.setActivo(false);
        aS.update(existente);
        return ResponseEntity.noContent().build();
    }

    // HU-078: buscar avisos por rango de fechas y autora; solo ADMIN ve los retirados
    @GetMapping("/buscar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AvisoDTO>> buscar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                                @RequestParam(required = false) Long idAutora,
                                                @RequestParam(defaultValue = "false") boolean incluirRetirados) {
        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new BusinessException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        List<AvisoDTO> lista = aS.buscar(inicio, fin, idAutora, incluirRetirados && usuariaActual.esAdmin())
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
