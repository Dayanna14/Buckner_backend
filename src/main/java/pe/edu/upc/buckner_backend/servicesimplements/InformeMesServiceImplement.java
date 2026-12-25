package pe.edu.upc.buckner_backend.servicesimplements;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.dtos.*;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.IPeriodoEconomicoRepository;
import pe.edu.upc.buckner_backend.repositories.IReciboAnuladoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInformeMesService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

// El informe del mes para la administración (HU-109, HU-111 y HU-112)
@Service
public class InformeMesServiceImplement implements IInformeMesService {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    // Un salto más grande que esto es otro talonario, no recibos perdidos
    private static final int SALTO_MAXIMO = 20;

    private final IPeriodoEconomicoRepository peR;
    private final IReciboAnuladoRepository raR;
    private final IComprobanteService cS;
    private final ModelMapper modelMapper;

    @Value("${redbeca.ruc-residencia:20513860511}")
    private String rucResidencia;

    public InformeMesServiceImplement(IPeriodoEconomicoRepository peR, IReciboAnuladoRepository raR, IComprobanteService cS, ModelMapper modelMapper) {
        this.peR = peR;
        this.raR = raR;
        this.cS = cS;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public InformeMesDTO armar(String mes) {
        YearMonth ym = YearMonth.parse(mes);
        List<Gasto> gastos = peR.gastosDelInforme(ym.atDay(1), ym.atEndOfMonth());
        InformeMesDTO r = new InformeMesDTO();
        r.setPeriodo(conCalculos(peR.findByMes(mes).orElseGet(() -> nuevo(mes))));
        r.setFilas(gastos.stream().map(this::fila).toList());
        List<AvisoGastoDTO> avisos = new ArrayList<>(recibosQueFaltan(ym));
        for (Gasto g : gastos) {
            Comprobante c = g.getComprobante();
            if (c == null) {
                if (g.getJustificacionAutorizadaPor() == null) {
                    avisos.add(aviso("SIN_COMPROBANTE", "No tiene comprobante", g));
                }
            } else {
                if ("F".equals(c.getTipo()) && !rucResidencia.equals(c.getRucCliente()) && !Boolean.TRUE.equals(c.getNombreRevisado())) {
                    avisos.add(aviso("OTRO_NOMBRE", "Una factura no está a nombre de Buckner Perú", g));
                }
                if (Boolean.TRUE.equals(c.getFotoObservada())) {
                    avisos.add(aviso("FOTO_PEDIDA", c.getUsuario().getApodo() + " va a repetir una foto", g));
                }
            }
        }
        r.setAvisos(avisos);
        return r;
    }

    @Override
    @Transactional
    public InformeMesDTO cerrar(String mes, boolean aunConAvisos, Users quien) {
        InformeMesDTO r = armar(mes);
        PeriodoEconomico p = peR.findByMes(mes)
                .filter(x -> x.getMontoRecibido().signum() > 0)
                .orElseThrow(() -> new BusinessException("Antes de cerrar, anota el dinero que llegó este mes."));
        if ("CERRADO".equals(p.getEstado())) {
            throw new BusinessException("Este mes ya está cerrado.");
        }
        if (YearMonth.parse(mes).isAfter(YearMonth.now(LIMA))) {
            throw new BusinessException("Ese mes todavía no empieza.");
        }
        if (!r.getAvisos().isEmpty() && !aunConAvisos) {
            throw new BusinessException("Quedan " + r.getAvisos().size() + " avisos por revisar.");
        }
        p.setEstado("CERRADO");
        p.setFechaCierre(LocalDateTime.now(LIMA));
        p.setCerradoPor(quien);
        peR.save(p);
        r.setPeriodo(conCalculos(p));
        return r;
    }

    @Override
    @Transactional
    public InformeMesDTO reabrir(String mes) {
        PeriodoEconomico p = peR.findByMes(mes)
                .filter(x -> "CERRADO".equals(x.getEstado()))
                .orElseThrow(() -> new BusinessException("Este mes no está cerrado."));
        p.setEstado("ABIERTO");
        p.setFechaCierre(null);
        p.setCerradoPor(null);
        peR.save(p);
        return armar(mes);
    }

    @Override
    @Transactional
    public void anularRecibo(Long numero, Users quien) {
        boolean falta = faltantes().stream().anyMatch(f -> f.numero() == numero);
        if (!falta) {
            throw new BusinessException("El recibo " + String.format("%06d", numero) + " no aparece como faltante.");
        }
        ReciboAnulado r = new ReciboAnulado();
        r.setNumero(numero);
        r.setFecha(LocalDate.now(LIMA));
        r.setUsuario(quien);
        raR.save(r);
    }

    private record Faltante(long numero, long antes, long despues, YearMonth mes) {
    }

    // Números saltados entre dos recibos registrados. Pertenecen al mes del recibo que viene después
    private List<Faltante> faltantes() {
        Set<Long> anulados = new HashSet<>(raR.findAll().stream().map(ReciboAnulado::getNumero).toList());
        List<Faltante> r = new ArrayList<>();
        Long antes = null;
        for (Object[] fila : cS.recibosRegistrados()) {
            long n = ((Number) fila[0]).longValue();
            if (antes != null && n - antes <= SALTO_MAXIMO) {
                LocalDate f = fila[1] instanceof java.sql.Date d ? d.toLocalDate() : (LocalDate) fila[1];
                for (long x = antes + 1; x < n; x++) {
                    if (!anulados.contains(x)) {
                        r.add(new Faltante(x, antes, n, YearMonth.from(f)));
                    }
                }
            }
            antes = n;
        }
        return r;
    }

    private List<AvisoGastoDTO> recibosQueFaltan(YearMonth ym) {
        return faltantes().stream().filter(f -> f.mes().equals(ym)).map(f -> {
            AvisoGastoDTO a = new AvisoGastoDTO();
            a.setTipo("RECIBO_FALTA");
            a.setTitulo(String.format("Falta el recibo %06d", f.numero()));
            a.setDetalle(String.format("Están el %06d y el %06d.", f.antes(), f.despues()));
            a.setNumero(f.numero());
            return a;
        }).toList();
    }

    private AvisoGastoDTO aviso(String tipo, String titulo, Gasto g) {
        AvisoGastoDTO a = new AvisoGastoDTO();
        a.setTipo(tipo);
        a.setTitulo(titulo);
        String de = tienda(g.getComprobante());
        a.setDetalle((de == null ? g.getConcepto() : de) + " · S/ " + g.getMonto());
        a.setIdGasto(g.getIdGasto());
        a.setIdComprobante(g.getComprobante() == null ? null : g.getComprobante().getIdComprobante());
        return a;
    }

    private String tienda(Comprobante c) {
        if (c == null) {
            return null;
        }
        return c.getProveedor() != null && c.getProveedor().getRazonSocial() != null ? c.getProveedor().getRazonSocial() : c.getEmisorNombre();
    }

    private FilaInformeDTO fila(Gasto g) {
        Comprobante c = g.getComprobante();
        FilaInformeDTO f = new FilaInformeDTO();
        f.setIdGasto(g.getIdGasto());
        f.setFecha(g.getFecha());
        f.setDetalle(g.getConcepto());
        f.setMonto(g.getMonto());
        f.setIdCategoria(g.getCategoria().getIdCategoria());
        f.setApodo(g.getRegistradoPor().getApodo());
        if (c != null) {
            f.setIdComprobante(c.getIdComprobante());
            f.setTienda(tienda(c));
            f.setTipo(c.getTipo());
            f.setSerie(c.getSerie());
            f.setNumero(c.getNumero());
            f.setFotoUrl(c.getFotoUrl());
            f.setFotoObservada(Boolean.TRUE.equals(c.getFotoObservada()));
        }
        return f;
    }

    public static PeriodoEconomico nuevo(String mes) {
        PeriodoEconomico p = new PeriodoEconomico();
        p.setMes(mes);
        return p;
    }

    // Saldo = recibido - gastos del mes - comisión. Lo gastado se suma en el momento
    @Override
    public PeriodoEconomicoDTO conCalculos(PeriodoEconomico p) {
        YearMonth ym = YearMonth.parse(p.getMes());
        List<GrupoGastoDTO> grupos = peR.gastadoPorGrupo(ym.atDay(1), ym.atEndOfMonth())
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
