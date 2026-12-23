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
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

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

    public ComprobanteController(IComprobanteService cS, IListaCompraService lcS, IUsersService uS, ModelMapper modelMapper) {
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

        if (cS.existeSerieNumero(dto.getSerie(), dto.getNumero(), null)) {
            throw new BusinessException("Ya existe un comprobante con serie " + dto.getSerie() + " y número " + dto.getNumero() + ".");
        }
        Comprobante c = modelMapper.map(dto, Comprobante.class);
        c.setIdComprobante(null); // el front envía id 0 al registrar
        c.setListaCompra(lc);
        c.setUsuario(usuario);
        c.setConfirmadoPor(confirmadoPor);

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

        if (cS.existeSerieNumero(dto.getSerie(), dto.getNumero(), existente.getIdComprobante())) {
            throw new BusinessException("Ya existe un comprobante con serie " + dto.getSerie() + " y número " + dto.getNumero() + ".");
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
