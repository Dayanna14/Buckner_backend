package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ComprobanteDTO;
import pe.edu.upc.buckner_backend.dtos.ComprobanteRepetidoDTO;
import pe.edu.upc.buckner_backend.dtos.GastoRegistradoDTO;
import pe.edu.upc.buckner_backend.dtos.RegistroGastoDTO;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRegistroGastoService;
import java.util.Map;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Proveedor;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProveedorService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/comprobantes")
public class ComprobanteController {
    private final ModelMapper modelMapper;
    private final IComprobanteService cS;
    private final IListaCompraService lcS;
    private final IUsersService uS;
    private final IProveedorService pS;
    private final IRegistroGastoService rgS;
    private final UsuariaActual usuariaActual;

    public ComprobanteController(IComprobanteService cS, IListaCompraService lcS, IUsersService uS, IProveedorService pS,
                                 IRegistroGastoService rgS, UsuariaActual usuariaActual, ModelMapper modelMapper) {
        this.rgS = rgS;
        this.usuariaActual = usuariaActual;
        this.pS = pS;
        this.modelMapper = modelMapper;
        this.cS = cS;
        this.lcS = lcS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<ComprobanteDTO> registrar(@Valid @RequestBody ComprobanteDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ListaCompra lc = null;
        if (dto.getIdLista() != null) {
            lc = lcS.listId(dto.getIdLista())
                    .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
        }

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uS.listId(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("El usuario que confirma no existe!!."));
        }

        Proveedor proveedor = tienda(dto);
        if (cS.existeDocumento(proveedor == null ? null : proveedor.getIdProveedor(), dto.getTipo(), dto.getSerie(), dto.getNumero(), null)) {
            throw new BusinessException("Este comprobante ya está registrado (" + dto.getSerie() + "-" + dto.getNumero() + "). No se contará dos veces.");
        }
        Comprobante c = modelMapper.map(dto, Comprobante.class);
        c.setIdComprobante(null); // el front envía id 0 al registrar
        c.setListaCompra(lc);
        c.setUsuario(usuario);
        c.setConfirmadoPor(confirmadoPor);
        c.setProveedor(proveedor);

        cS.insert(c);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(c.getIdComprobante())
                .toUri();

        ComprobanteDTO responseDTO = modelMapper.map(c, ComprobanteDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ComprobanteDTO>> listar() {
        List<ComprobanteDTO> lista = cS.list()
                .stream()
                .map(comprobante -> modelMapper.map(comprobante, ComprobanteDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    // La foto crea el gasto: siempre a nombre de quien inició sesión
    @PostMapping("/gasto")
    public ResponseEntity<GastoRegistradoDTO> registrarGasto(@Valid @RequestBody RegistroGastoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rgS.registrar(dto, yo()));
    }

    // Lo último que subió quien inició sesión
    @GetMapping("/mios")
    public ResponseEntity<List<ComprobanteDTO>> listarMios() {
        List<ComprobanteDTO> lista = cS.ultimosDe(yo().getId())
                .stream()
                .map(comprobante -> modelMapper.map(comprobante, ComprobanteDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/siguiente-recibo")
    public ResponseEntity<Map<String, String>> siguienteRecibo() {
        return ResponseEntity.ok(Map.of("numero", cS.siguienteRecibo()));
    }

    // Antes de llenar todo, avisa si ese comprobante ya estaba. 204 si es nuevo
    @GetMapping("/repetido")
    public ResponseEntity<ComprobanteRepetidoDTO> repetido(@RequestParam(required = false) String ruc, @RequestParam String tipo,
                                                           @RequestParam String serie, @RequestParam String numero) {
        return cS.buscarDocumento(ruc, tipo, serie, numero)
                .map(c -> {
                    ComprobanteRepetidoDTO r = new ComprobanteRepetidoDTO();
                    r.setApodo(c.getUsuario().getApodo());
                    r.setFecha(c.getFecha());
                    r.setTienda(c.getProveedor() != null ? c.getProveedor().getRazonSocial() : c.getEmisorNombre());
                    r.setTotal(c.getTotal());
                    return ResponseEntity.ok(r);
                })
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private Users yo() {
        return usuariaActual.obtener().orElseThrow(() -> new ResourceNotFoundException("No se encontró tu usuaria."));
    }

    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<ComprobanteDTO>> listarPorLista(@PathVariable Long idLista) {
        List<ComprobanteDTO> lista = cS.listarPorLista(idLista)
                .stream()
                .map(comprobante -> modelMapper.map(comprobante, ComprobanteDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ComprobanteDTO> actualizar(@Valid @RequestBody ComprobanteDTO dto) {
        Comprobante existente = cS.listId(dto.getIdComprobante())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un comprobante con el id: " + dto.getIdComprobante()));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        ListaCompra lc = null;
        if (dto.getIdLista() != null) {
            lc = lcS.listId(dto.getIdLista())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));
        }

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uS.listId(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario que confirma con el id: " + dto.getIdConfirmadoPor()));
        }

        // Las pantallas que no conocen la tienda ni el tipo no los envían: se conservan los que ya tenía
        Proveedor proveedor = tienda(dto);
        if (proveedor == null) {
            proveedor = existente.getProveedor();
        }
        String tipo = dto.getTipo() == null ? existente.getTipo() : dto.getTipo();
        if (cS.existeDocumento(proveedor == null ? null : proveedor.getIdProveedor(), tipo, dto.getSerie(), dto.getNumero(), existente.getIdComprobante())) {
            throw new BusinessException("Este comprobante ya está registrado (" + dto.getSerie() + "-" + dto.getNumero() + "). No se contará dos veces.");
        }
        existente.setProveedor(proveedor);
        existente.setTipo(tipo);
        if (dto.getEmisorNombre() != null) {
            existente.setEmisorNombre(dto.getEmisorNombre());
        }
        if (dto.getRucCliente() != null) {
            existente.setRucCliente(dto.getRucCliente());
        }
        existente.setFecha(dto.getFecha());
        existente.setSerie(dto.getSerie());
        existente.setNumero(dto.getNumero());
        existente.setTotal(dto.getTotal());
        existente.setMontoRecibido(dto.getMontoRecibido());
        existente.setVueltoRecibido(dto.getVueltoRecibido());
        existente.setFotoUrl(dto.getFotoUrl());
        existente.setLeidoPorIa(dto.getLeidoPorIa());
        existente.setListaCompra(lc);
        existente.setUsuario(usuario);
        existente.setConfirmadoPor(confirmadoPor);

        cS.update(existente);

        ComprobanteDTO responseDTO = modelMapper.map(existente, ComprobanteDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // La tienda sale del RUC del emisor; sin RUC (mercado, recibo de Buckner) no hay tienda
    private Proveedor tienda(ComprobanteDTO dto) {
        if (dto.getRucEmisor() == null || dto.getRucEmisor().isBlank()) {
            return null;
        }
        return pS.obtenerOCrear(dto.getRucEmisor().trim(), dto.getRazonSocial());
    }

    // Borrar no es para todas: solo quien administra
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Comprobante existente = cS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El comprobante no existe!!."));
        cS.delete(existente.getIdComprobante());
        return ResponseEntity.noContent().build();
    }


}
