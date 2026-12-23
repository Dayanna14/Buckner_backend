package pe.edu.upc.buckner_backend.controllers;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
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

    public ListaCompraController(IListaCompraService lcS, IUsersService uS,
                                 GeneradorListaCompra generador, UsuariaActual usuariaActual, ModelMapper modelMapper) {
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
        List<ListaCompraDTO> lista = lcS.list()
                .stream()
                .map(listaCompra -> modelMapper.map(listaCompra, ListaCompraDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListaCompraDTO> buscarId(@PathVariable Long id) {
        ListaCompra lc = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la lista de compra con el id: " + id));
        ListaCompraDTO responseDTO = modelMapper.map(lc, ListaCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/estado")
    public ResponseEntity<List<ListaCompraDTO>> listarPorEstado(@RequestParam Boolean cerrada) {
        List<ListaCompraDTO> lista = lcS.listarPorEstado(cerrada)
                .stream()
                .map(listaCompra -> modelMapper.map(listaCompra, ListaCompraDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ListaCompraDTO> actualizar(@Valid @RequestBody ListaCompraDTO dto) {
        ListaCompra existente = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        existente.setFecha(dto.getFecha());
        existente.setTipo(dto.getTipo());
        existente.setCerrada(dto.getCerrada());
        existente.setUsuario(usuario);

        lcS.update(existente);

        ListaCompraDTO responseDTO = modelMapper.map(existente, ListaCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Borrar no es para todas: solo quien administra
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ListaCompra existente = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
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
        List<ListaCompraDTO> lista = lcS.buscar(inicio, fin, idUsuario, cerrada)
                .stream()
                .map(listaCompra -> modelMapper.map(listaCompra, ListaCompraDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
