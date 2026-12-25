package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.GrupoGastoDTO;
import pe.edu.upc.buckner_backend.dtos.PeriodoEconomicoDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoEconomicoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

// El dinero del mes: lo que llegó, lo gastado, la comisión, el saldo y su devolución
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/periodos-economicos")
public class PeriodoEconomicoController {
    private final IPeriodoEconomicoService peS;
    private final IReporteMensualService rmS;
    private final ModelMapper modelMapper;

    public PeriodoEconomicoController(IPeriodoEconomicoService peS, IReporteMensualService rmS, ModelMapper modelMapper) {
        this.peS = peS;
        this.rmS = rmS;
        this.modelMapper = modelMapper;
    }

    // Un mes sin nada anotado se muestra en cero, sin guardarlo
    @GetMapping("/{mes}")
    public ResponseEntity<PeriodoEconomicoDTO> buscarMes(@PathVariable String mes) {
        if (!mes.matches("^20[0-9]{2}-(0[1-9]|1[0-2])$")) {
            throw new BusinessException("El mes debe tener el formato AAAA-MM.");
        }
        PeriodoEconomico p = peS.buscarPorMes(mes).orElseGet(() -> nuevo(mes));
        return ResponseEntity.ok(conCalculos(p));
    }

    @PutMapping
    public ResponseEntity<PeriodoEconomicoDTO> guardar(@Valid @RequestBody PeriodoEconomicoDTO dto) {
        PeriodoEconomico p = peS.buscarPorMes(dto.getMes()).orElseGet(() -> nuevo(dto.getMes()));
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
            BigDecimal saldo = conCalculos(p).getSaldo();
            if (dto.getMontoDevuelto().compareTo(saldo) > 0) {
                throw new BusinessException("No se puede devolver más de lo que queda (S/ " + saldo.max(BigDecimal.ZERO) + ").");
            }
        }

        if (p.getIdPeriodo() == null) {
            peS.insert(p);
        } else {
            peS.update(p);
        }
        return ResponseEntity.ok(conCalculos(p));
    }

    private PeriodoEconomico nuevo(String mes) {
        PeriodoEconomico p = new PeriodoEconomico();
        p.setMes(mes);
        return p;
    }

    // Saldo = recibido - gastos del mes - comisión. Lo gastado se suma en el momento
    private PeriodoEconomicoDTO conCalculos(PeriodoEconomico p) {
        YearMonth ym = YearMonth.parse(p.getMes());
        List<GrupoGastoDTO> grupos = peS.gastadoPorGrupo(ym.atDay(1), ym.atEndOfMonth())
                .stream()
                .map(item -> {
                    GrupoGastoDTO g = new GrupoGastoDTO();
                    g.setIdCategoria(((Number) item[0]).longValue());
                    g.setNombre((String) item[1]);
                    g.setCodigo((String) item[2]);
                    g.setTotal((BigDecimal) item[3]);
                    g.setCantidad(((Number) item[4]).longValue());
                    return g;
                })
                .toList();
        BigDecimal gastado = grupos.stream().map(GrupoGastoDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldo = p.getMontoRecibido().subtract(gastado).subtract(p.getComisionBancaria());
        BigDecimal devuelto = p.getMontoDevuelto() == null ? BigDecimal.ZERO : p.getMontoDevuelto();

        PeriodoEconomicoDTO dto = modelMapper.map(p, PeriodoEconomicoDTO.class);
        dto.setGrupos(grupos);
        dto.setGastado(gastado);
        dto.setCantidadGastos(grupos.stream().mapToLong(GrupoGastoDTO::getCantidad).sum());
        dto.setSaldo(saldo);
        dto.setPorDevolver(saldo.subtract(devuelto).max(BigDecimal.ZERO));
        return dto;
    }
}
