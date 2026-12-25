package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import pe.edu.upc.buckner_backend.automatizaciones.GeneradorListaCompra;
import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AprobacionMenuDTO;
import pe.edu.upc.buckner_backend.entities.AprobacionMenu;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionMenuService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/aprobaciones-menu")
public class AprobacionMenuController {
    private final ModelMapper modelMapper;
    private final IPlatoMenuService pmS;
    private final GeneradorListaCompra generador;
    private final INotificacionService nS;
    private final IRestriccionAlimentariaService raS;
    private final IPeriodoDelegadaService pdS;
    private final IAprobacionMenuService amS;
    private final IMenuSemanalService msS;
    private final IUsersService uS;

    public AprobacionMenuController(IAprobacionMenuService amS, IMenuSemanalService msS, IUsersService uS, IPeriodoDelegadaService pdS, IRestriccionAlimentariaService raS, IPlatoMenuService pmS, GeneradorListaCompra generador, INotificacionService nS, ModelMapper modelMapper) {
        this.generador = generador;
        this.nS = nS;
        this.modelMapper = modelMapper;
        this.pmS = pmS;
        this.raS = raS;
        this.pdS = pdS;
        this.amS = amS;
        this.msS = msS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AprobacionMenuDTO> registrar(@Valid @RequestBody AprobacionMenuDTO dto) {
        MenuSemanal menuSemanal = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        AprobacionMenu x = modelMapper.map(dto, AprobacionMenu.class);
        x.setIdAprobacion(null); // el front envía id 0 al registrar
        x.setMenuSemanal(menuSemanal);
        x.setRegistradoPor(registradoPor);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        if (!"APROBADO".equals(x.getEstado()) && !"DEVUELTO".equals(x.getEstado())) {
            throw new BusinessException("El estado de la aprobación debe ser APROBADO o DEVUELTO.");
        }
        if ("PUBLICADO".equals(menuSemanal.getEstado())) {
            throw new BusinessException("El menú ya está PUBLICADO.");
        }
        if ("APROBADO".equals(x.getEstado()) && pmS.listarPorMenu(menuSemanal.getIdMenuSemanal()).isEmpty()) {
            throw new BusinessException("No se puede aprobar un menú sin platos asignados.");
        }
        if ("APROBADO".equals(x.getEstado()) && raS.contarPendientesPorMenu(menuSemanal.getIdMenuSemanal()) > 0) {
            throw new BusinessException("No se puede aprobar: hay restricciones alimentarias sin alternativa registrada.");
        }

        if (registradoPor != null && pdS.delegadaFueraDePeriodo(registradoPor.getId())) {
            throw new BusinessException(registradoPor.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
        amS.insert(x);

        // APROBADO deja el menú aprobado; DEVUELTO lo regresa a BORRADOR para corregirlo
        menuSemanal.setEstado("APROBADO".equals(x.getEstado()) ? "APROBADO" : "BORRADOR");
        msS.update(menuSemanal);

        // La lista de compras se arma sola. Si algo lo impide (un plato sin receta), el menú igual queda aprobado
        if ("APROBADO".equals(x.getEstado())) {
            try {
                generador.alAprobar(menuSemanal.getIdMenuSemanal(), registradoPor);
            } catch (BusinessException e) {
                nS.notificar(registradoPor, "COMPRA", "El menú quedó aprobado, pero no se armó la lista de compras: " + e.getMessage(), menuSemanal.getIdMenuSemanal());
            }
        }

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdAprobacion())
                .toUri();

        AprobacionMenuDTO responseDTO = modelMapper.map(x, AprobacionMenuDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AprobacionMenuDTO>> listar() {
        List<AprobacionMenuDTO> lista = amS.list()
                .stream()
                .map(aprobacionMenu -> modelMapper.map(aprobacionMenu, AprobacionMenuDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<AprobacionMenuDTO> buscarId(@PathVariable Long id) {
        AprobacionMenu x = amS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú no existe."));
        AprobacionMenuDTO responseDTO = modelMapper.map(x, AprobacionMenuDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/menu/{idMenuSemanal}")
    public ResponseEntity<List<AprobacionMenuDTO>> listarPorMenu(@PathVariable Long idMenuSemanal) {
        List<AprobacionMenuDTO> lista = amS.listarPorMenu(idMenuSemanal)
                .stream()
                .map(aprobacionMenu -> modelMapper.map(aprobacionMenu, AprobacionMenuDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AprobacionMenuDTO> actualizar(@Valid @RequestBody AprobacionMenuDTO dto) {
        AprobacionMenu existente = amS.listId(dto.getIdAprobacion())
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú con id " + dto.getIdAprobacion() + " no existe."));

        MenuSemanal menuSemanal = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        existente.setMenuSemanal(menuSemanal);
        existente.setRegistradoPor(registradoPor);
        existente.setFecha(dto.getFecha());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        if (registradoPor != null && pdS.delegadaFueraDePeriodo(registradoPor.getId())) {
            throw new BusinessException(registradoPor.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
        amS.update(existente);
        AprobacionMenuDTO responseDTO = modelMapper.map(existente, AprobacionMenuDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AprobacionMenu x = amS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del menú no existe."));
        amS.delete(x.getIdAprobacion());
        return ResponseEntity.noContent().build();
    }


}
