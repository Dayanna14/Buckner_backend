package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.IDespensaService;
import pe.edu.upc.buckner_backend.entities.Producto;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.automatizaciones.GeneradorListaCompra;
import pe.edu.upc.buckner_backend.dtos.CalculoCompraDTO;
import pe.edu.upc.buckner_backend.dtos.ListaCompraDTO;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/listas-compra")
public class ListaCompraController {
    private final ModelMapper modelMapper;
    private final IListaCompraService lcS;
    private final IUsersService uS;
    private final GeneradorListaCompra generador;
    private final UsuariaActual usuariaActual;
    private final IDespensaService dS;

    // Lista de aseo personal de una chica: solo la ven ella y la administración
    public static final String PERSONAL = "PERSONAL";

    public static boolean esPersonal(ListaCompra l) {
        return l != null && PERSONAL.equalsIgnoreCase(l.getTipo());
    }

    private boolean puedeVer(ListaCompra l) {
        return !esPersonal(l) || usuariaActual.esDuenaOAdmin(l.getUsuario());
    }

    private List<ListaCompraDTO> visibles(List<ListaCompra> listas) {
        return listas.stream()
                .filter(this::puedeVer)
                .map(listaCompra -> modelMapper.map(listaCompra, ListaCompraDTO.class))
                .toList();
    }

    public ListaCompraController(IListaCompraService lcS, IUsersService uS,
                                 GeneradorListaCompra generador, UsuariaActual usuariaActual, IDespensaService dS, ModelMapper modelMapper) {
        this.dS = dS;
        this.modelMapper = modelMapper;
        this.lcS = lcS;
        this.uS = uS;
        this.generador = generador;
        this.usuariaActual = usuariaActual;
    }

    // HU-050 y HU-051: genera la lista SEMANAL desde un menú aprobado, descontando la despensa confirmada.
    // personas es opcional: si no se envía, se usan las beneficiarias activas.
    @PostMapping("/generar")
    public ResponseEntity<ListaCompraDTO> generar(@RequestParam Long idMenuSemanal,
                                                  @RequestParam(required = false) Integer personas) {
        Users solicitante = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que genera la lista."));
        int total = personas != null ? personas : uS.listarBeneficiariasActivas().size();
        ListaCompra lista = generador.generar(idMenuSemanal, total, solicitante);
        ListaCompraDTO responseDTO = modelMapper.map(lista, ListaCompraDTO.class);

        return ResponseEntity.ok(responseDTO);
    }

    // La compra del mes: se arma sola el 28, y con este botón cuando haga falta
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @PostMapping("/makro")
    public ResponseEntity<ListaCompraDTO> armarMakro() {
        Users quien = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que arma la lista."));
        return ResponseEntity.ok(modelMapper.map(dS.armarMakro(quien), ListaCompraDTO.class));
    }

    // HU-051: detalle del cálculo (necesario, existencia confirmada, por comprar y si está verificado)
    @GetMapping("/calculo")
    public ResponseEntity<List<CalculoCompraDTO>> calculo(@RequestParam Long idMenuSemanal,
                                                          @RequestParam(required = false) Integer personas) {
        generador.menuParaCompra(idMenuSemanal);
        int total = personas != null ? personas : uS.listarBeneficiariasActivas().size();
        List<CalculoCompraDTO> lista = lcS.calcularCompra(idMenuSemanal, total)
                .stream()
                .map(item -> {
                    CalculoCompraDTO dto = new CalculoCompraDTO();
                    dto.setIdProducto(((Number) item[0]).longValue());
                    dto.setProducto((String) item[1]);
                    dto.setUnidad((String) item[2]);
                    dto.setCantidadNecesaria((BigDecimal) item[3]);
                    dto.setExistenciaConfirmada((BigDecimal) item[4]);
                    dto.setCantidadPorComprar((BigDecimal) item[5]);
                    dto.setVerificado((Boolean) item[6]);
                    dto.setCompra(Producto.lugar((String) item[7], (String) item[8]));
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<ListaCompraDTO> registrar(@Valid @RequestBody ListaCompraDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ListaCompra lc = modelMapper.map(dto, ListaCompra.class);
        lc.setIdLista(null); // el front envía id 0 al registrar
        lc.setUsuario(usuario);

        // Una chica solo puede abrir su propia lista personal, y empieza abierta
        if (esPersonal(lc) && !usuariaActual.esAdmin()) {
            lc.setUsuario(usuariaActual.obtener()
                    .orElseThrow(() -> new BusinessException("No se identificó a la usuaria.")));
            lc.setCerrada(false);
        }

        lcS.insert(lc);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(lc.getIdLista())
                .toUri();

        ListaCompraDTO responseDTO = modelMapper.map(lc, ListaCompraDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ListaCompraDTO>> listar() {
        return ResponseEntity.ok(visibles(lcS.list()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListaCompraDTO> buscarId(@PathVariable Long id) {
        ListaCompra lc = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la lista de compra con el id: " + id));
        if (!puedeVer(lc)) {
            throw new AccessDeniedException("Esta lista personal es solo de su dueña y de la administración.");
        }
        ListaCompraDTO responseDTO = modelMapper.map(lc, ListaCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/estado")
    public ResponseEntity<List<ListaCompraDTO>> listarPorEstado(@RequestParam Boolean cerrada) {
        return ResponseEntity.ok(visibles(lcS.listarPorEstado(cerrada)));
    }

    @PutMapping
    public ResponseEntity<ListaCompraDTO> actualizar(@Valid @RequestBody ListaCompraDTO dto) {
        ListaCompra existente = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        boolean personal = esPersonal(existente) || PERSONAL.equalsIgnoreCase(dto.getTipo());
        if (personal && !usuariaActual.esAdmin()) {
            // La dueña solo cambia la fecha: el tipo, la dueña y el cierre los maneja la administración
            usuariaActual.exigir(existente.getUsuario(), "Esta lista personal es solo de su dueña y de la administración.");
            if (!esPersonal(existente)) {
                throw new AccessDeniedException("No puedes convertir una lista de la casa en lista personal.");
            }
            existente.setFecha(dto.getFecha());
        } else {
            existente.setFecha(dto.getFecha());
            existente.setTipo(dto.getTipo());
            existente.setCerrada(dto.getCerrada());
            existente.setUsuario(usuario);
        }

        lcS.update(existente);

        ListaCompraDTO responseDTO = modelMapper.map(existente, ListaCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Borrar no es para todas: las listas de la casa, solo quien administra; la personal, su dueña o la administración
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ListaCompra existente = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
        if (esPersonal(existente)) {
            usuariaActual.exigir(existente.getUsuario(), "Esta lista personal es solo de su dueña y de la administración.");
        } else if (!usuariaActual.esAdmin() && !usuariaActual.tieneRol("DELEGADA")) {
            throw new AccessDeniedException("Solo la administración o la delegada pueden borrar listas de la casa.");
        }
        lcS.delete(existente.getIdLista());
        return ResponseEntity.noContent().build();
    }

    // HU-053: buscar listas por rango de fechas, responsable y estado
    @GetMapping("/buscar")
    public ResponseEntity<List<ListaCompraDTO>> buscar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                                      @RequestParam(required = false) Long idUsuario,
                                                      @RequestParam(required = false) Boolean cerrada) {
        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new BusinessException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return ResponseEntity.ok(visibles(lcS.buscar(inicio, fin, idUsuario, cerrada)));
    }
}
