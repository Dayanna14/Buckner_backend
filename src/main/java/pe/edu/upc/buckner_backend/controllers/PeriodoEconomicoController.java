package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.InformeMesDTO;
import pe.edu.upc.buckner_backend.dtos.PeriodoEconomicoDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesimplements.InformeMesServiceImplement;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInformeMesService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoEconomicoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import java.math.BigDecimal;

// El dinero del mes: lo que llegó, lo gastado, la comisión, el saldo y su devolución
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/periodos-economicos")
public class PeriodoEconomicoController {
    private final IPeriodoEconomicoService peS;
    private final IReporteMensualService rmS;
    private final IInformeMesService imS;
    private final UsuariaActual usuariaActual;

    public PeriodoEconomicoController(IPeriodoEconomicoService peS, IReporteMensualService rmS, IInformeMesService imS, UsuariaActual usuariaActual) {
        this.peS = peS;
        this.rmS = rmS;
        this.imS = imS;
        this.usuariaActual = usuariaActual;
    }

    // Un mes sin nada anotado se muestra en cero, sin guardarlo
    @GetMapping("/{mes}")
    public ResponseEntity<PeriodoEconomicoDTO> buscarMes(@PathVariable String mes) {
        exigirMes(mes);
        PeriodoEconomico p = peS.buscarPorMes(mes).orElseGet(() -> InformeMesServiceImplement.nuevo(mes));
        return ResponseEntity.ok(imS.conCalculos(p));
    }

    @PutMapping
    public ResponseEntity<PeriodoEconomicoDTO> guardar(@Valid @RequestBody PeriodoEconomicoDTO dto) {
        PeriodoEconomico p = peS.buscarPorMes(dto.getMes()).orElseGet(() -> InformeMesServiceImplement.nuevo(dto.getMes()));
        if ("CERRADO".equals(p.getEstado()) || rmS.mesAprobado(dto.getMes())) {
            throw new BusinessException("El mes " + dto.getMes() + " ya está cerrado. Para cambiarlo, primero hay que reabrirlo.");
        }
        p.setMontoRecibido(dto.getMontoRecibido());
        p.setFechaRecepcion(dto.getFechaRecepcion());
        p.setComisionBancaria(dto.getComisionBancaria());
        p.setMontoDevuelto(dto.getMontoDevuelto());
        // Sin monto no hay devolución: tampoco se conserva su fecha ni su constancia
        p.setFechaDevolucion(dto.getMontoDevuelto() == null ? null : dto.getFechaDevolucion());
        p.setConstanciaUrl(dto.getMontoDevuelto() == null ? null : dto.getConstanciaUrl());

        if (dto.getMontoDevuelto() != null) {
            if (dto.getFechaDevolucion() == null) {
                throw new BusinessException("Escribe la fecha en que se devolvió el saldo.");
            }
            BigDecimal saldo = imS.conCalculos(p).getSaldo();
            if (dto.getMontoDevuelto().compareTo(saldo) > 0) {
                throw new BusinessException("No se puede devolver más de lo que queda (S/ " + saldo.max(BigDecimal.ZERO) + ").");
            }
        }

        if (p.getIdPeriodo() == null) {
            peS.insert(p);
        } else {
            peS.update(p);
        }
        return ResponseEntity.ok(imS.conCalculos(p));
    }

    // Gastos en el orden del informe, el dinero y lo que falta revisar
    @GetMapping("/{mes}/informe")
    public ResponseEntity<InformeMesDTO> informe(@PathVariable String mes) {
        exigirMes(mes);
        return ResponseEntity.ok(imS.armar(mes));
    }

    @PutMapping("/{mes}/cerrar")
    public ResponseEntity<InformeMesDTO> cerrar(@PathVariable String mes, @RequestParam(defaultValue = "false") boolean aunConAvisos) {
        exigirMes(mes);
        return ResponseEntity.ok(imS.cerrar(mes, aunConAvisos, yo()));
    }

    @PutMapping("/{mes}/reabrir")
    public ResponseEntity<InformeMesDTO> reabrir(@PathVariable String mes) {
        exigirMes(mes);
        return ResponseEntity.ok(imS.reabrir(mes));
    }

    @PutMapping("/recibos/{numero}/anular")
    public ResponseEntity<Void> anularRecibo(@PathVariable Long numero) {
        imS.anularRecibo(numero, yo());
        return ResponseEntity.noContent().build();
    }

    private void exigirMes(String mes) {
        if (!mes.matches("^20[0-9]{2}-(0[1-9]|1[0-2])$")) {
            throw new BusinessException("El mes debe tener el formato AAAA-MM.");
        }
    }

    private Users yo() {
        return usuariaActual.obtener().orElseThrow(() -> new ResourceNotFoundException("No se encontró tu usuaria."));
    }
}
