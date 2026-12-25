package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.IDespensaService;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ReporteDespensaDTO;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteDespensaService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/reportes-despensa")
public class ReporteDespensaController {
    private final ModelMapper modelMapper;
    private final IReporteDespensaService rdS;
    private final IProductoService pS;
    private final IUsersService uS;
    private final IDespensaService dS;

    public ReporteDespensaController(IReporteDespensaService rdS, IProductoService pS, IUsersService uS, IDespensaService dS, ModelMapper modelMapper) {
        this.dS = dS;
        this.modelMapper = modelMapper;
        this.rdS = rdS;
        this.pS = pS;
        this.uS = uS;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ReporteDespensaDTO> registrar(@Valid @RequestBody ReporteDespensaDTO dto) {
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto no existe!!."));
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ReporteDespensa rd = modelMapper.map(dto, ReporteDespensa.class);
        rd.setIdReporte(null); // el front envía id 0 al registrar
        rd.setProducto(producto);
        rd.setUsuario(usuario);

        rdS.insert(rd);
        // «Se acabó» entra directo a la lista de compras
        if ("AGOTADO".equalsIgnoreCase(rd.getTipo())) {
            dS.seAcabo(producto, usuario);
        }

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(rd.getIdReporte())
                .toUri();

        ReporteDespensaDTO responseDTO = modelMapper.map(rd, ReporteDespensaDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ReporteDespensaDTO>> listar() {
        List<ReporteDespensaDTO> lista = rdS.list()
                .stream()
                .map(reporteDespensa -> modelMapper.map(reporteDespensa, ReporteDespensaDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/tipo")
    public ResponseEntity<List<ReporteDespensaDTO>> listarPorTipo(@RequestParam String tipo) {
        List<ReporteDespensaDTO> lista = rdS.listarPorTipo(tipo)
                .stream()
                .map(reporteDespensa -> modelMapper.map(reporteDespensa, ReporteDespensaDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ReporteDespensaDTO> actualizar(@Valid @RequestBody ReporteDespensaDTO dto) {
        ReporteDespensa existente = rdS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un reporte con el id: " + dto.getIdReporte()));
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con el id: " + dto.getIdProducto()));
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        existente.setFecha(dto.getFecha());
        existente.setTipo(dto.getTipo());
        existente.setProducto(producto);
        existente.setUsuario(usuario);

        rdS.update(existente);

        ReporteDespensaDTO responseDTO = modelMapper.map(existente, ReporteDespensaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ReporteDespensa existente = rdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte no existe!!."));
        rdS.delete(existente.getIdReporte());
        return ResponseEntity.noContent().build();
    }
}
