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
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/comprobantes")
public class ComprobanteController {
    private final IComprobanteService cS;
    private final IListaCompraService lcS;
    private final IUsersRepository uR;

    public ComprobanteController(IComprobanteService cS, IListaCompraService lcS, IUsersRepository uR) {
        this.cS = cS;
        this.lcS = lcS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<ComprobanteDTO> registrar(@Valid @RequestBody ComprobanteDTO dto) {
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ListaCompra lc = null;
        if (dto.getIdLista() != null) {
            lc = lcS.listId(dto.getIdLista())
                    .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
        }

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uR.findById(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("El usuario que confirma no existe!!."));
        }

        validarSerieNumero(dto.getSerie(), dto.getNumero(), null);
        Comprobante c = new Comprobante();
        c.setFecha(dto.getFecha());
        c.setSerie(dto.getSerie());
        c.setNumero(dto.getNumero());
        c.setTotal(dto.getTotal());
        c.setMontoRecibido(dto.getMontoRecibido());
        c.setVueltoRecibido(dto.getVueltoRecibido());
        c.setFotoUrl(dto.getFotoUrl());
        c.setLeidoPorIa(dto.getLeidoPorIa());
        c.setListaCompra(lc);
        c.setUsuario(usuario);
        c.setConfirmadoPor(confirmadoPor);

        cS.insert(c);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(c.getIdComprobante())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(c));
    }

    @GetMapping
    public ResponseEntity<List<ComprobanteDTO>> listar() {
        List<ComprobanteDTO> lista = cS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<ComprobanteDTO>> listarPorLista(@PathVariable Long idLista) {
        List<ComprobanteDTO> lista = cS.listarPorLista(idLista)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ComprobanteDTO> actualizar(@Valid @RequestBody ComprobanteDTO dto) {
        Comprobante existente = cS.listId(dto.getIdComprobante())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un comprobante con el id: " + dto.getIdComprobante()));

        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        ListaCompra lc = null;
        if (dto.getIdLista() != null) {
            lc = lcS.listId(dto.getIdLista())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));
        }

        Users confirmadoPor = null;
        if (dto.getIdConfirmadoPor() != null) {
            confirmadoPor = uR.findById(dto.getIdConfirmadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario que confirma con el id: " + dto.getIdConfirmadoPor()));
        }

        validarSerieNumero(dto.getSerie(), dto.getNumero(), existente.getIdComprobante());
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

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Comprobante existente = cS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El comprobante no existe!!."));
        cS.delete(existente.getIdComprobante());
        return ResponseEntity.noContent().build();
    }

    private ComprobanteDTO mapToDTO(Comprobante c) {
        ComprobanteDTO dto = new ComprobanteDTO();
        dto.setIdComprobante(c.getIdComprobante());
        dto.setFecha(c.getFecha());
        dto.setSerie(c.getSerie());
        dto.setNumero(c.getNumero());
        dto.setTotal(c.getTotal());
        dto.setMontoRecibido(c.getMontoRecibido());
        dto.setVueltoRecibido(c.getVueltoRecibido());
        dto.setFotoUrl(c.getFotoUrl());
        dto.setLeidoPorIa(c.getLeidoPorIa());
        dto.setIdUsuario(c.getUsuario().getId());
        dto.setApodoUsuario(c.getUsuario().getApodo());
        if (c.getListaCompra() != null) {
            dto.setIdLista(c.getListaCompra().getIdLista());
        }
        if (c.getConfirmadoPor() != null) {
            dto.setIdConfirmadoPor(c.getConfirmadoPor().getId());
            dto.setApodoConfirmadoPor(c.getConfirmadoPor().getApodo());
        }
        return dto;
    }

    // No se registran dos comprobantes con la misma serie y número
    private void validarSerieNumero(String serie, String numero, Long idExcluido) {
        boolean repetido = cS.list().stream().anyMatch(c ->
                !c.getIdComprobante().equals(idExcluido)
                        && c.getSerie().equalsIgnoreCase(serie) && c.getNumero().equalsIgnoreCase(numero));
        if (repetido) {
            throw new BusinessException("Ya existe un comprobante con serie " + serie + " y número " + numero + ".");
        }
    }
}
