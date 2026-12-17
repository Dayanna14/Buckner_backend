package pe.edu.upc.buckner_backend.automatizaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.*;
import java.util.*;

/**
 * Tareas automáticas de RedBeca (capítulo 9 del documento de requisitos).
 * Cada tarea se puede ejecutar sola (con @Scheduled) o a mano desde AutomatizacionController,
 * y en ambos casos usa las mismas reglas (consideración 9.16.6).
 * Todas son idempotentes: si se ejecutan otra vez, no duplican registros (9.16.1).
 */
@Component
public class AutomatizacionesRedBeca {

    private static final Logger log = LoggerFactory.getLogger(AutomatizacionesRedBeca.class);
    public static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final IEntregaLimpiezaService eS;
    private final IRevisionItemService riS;
    private final IHistorialEntregaService heS;
    private final INotificacionService nS;
    private final IPeriodoDelegadaService pdS;
    private final IRoleService rS;
    private final IMenuSemanalService msS;
    private final ITurnoService tS;
    private final IGrupoLimpiezaService glS;
    private final IGrupoLimpiezaZonaService glzS;
    private final IUsersService uS;
    private final IParticipacionActividadService paS;

    // Plazo para revisar una entrega de limpieza (RN-44/RN-45). El documento lo deja pendiente de configurar.
    @Value("${redbeca.limpieza.horas-revision:24}")
    private int horasRevision;

    // Días de anticipación con que se publica el menú aprobado (decisión de Dayana: 2 días antes)
    @Value("${redbeca.menu.dias-antes-publicacion:2}")
    private int diasAntesPublicacion;

    // Permite apagar la ejecución al iniciar (por ejemplo, en pruebas)
    @Value("${redbeca.automatizaciones.al-iniciar:true}")
    private boolean alIniciarActivo;

    public AutomatizacionesRedBeca(IEntregaLimpiezaService eS, IRevisionItemService riS, IHistorialEntregaService heS,
                                   INotificacionService nS, IPeriodoDelegadaService pdS, IRoleService rS,
                                   IMenuSemanalService msS, ITurnoService tS, IGrupoLimpiezaService glS,
                                   IGrupoLimpiezaZonaService glzS, IUsersService uS, IParticipacionActividadService paS) {
        this.eS = eS;
        this.riS = riS;
        this.heS = heS;
        this.nS = nS;
        this.pdS = pdS;
        this.rS = rS;
        this.msS = msS;
        this.tS = tS;
        this.glS = glS;
        this.glzS = glzS;
        this.uS = uS;
        this.paS = paS;
    }

    // ==================== Programación ====================

    // Todos los días a las 00:05 (hora de Lima)
    @Scheduled(cron = "0 5 0 * * *", zone = "America/Lima")
    public void programadaDiaria() {
        ejecutarDiarias();
    }

    // El día 25 de cada mes, la rotación de limpieza del mes siguiente
    @Scheduled(cron = "0 0 1 25 * *", zone = "America/Lima")
    public void programadaMensual() {
        generarRotacionLimpieza(YearMonth.now(LIMA).plusMonths(1));
    }

    // Cada lunes a las 00:30, los turnos de basura y compras de esa semana
    @Scheduled(cron = "0 30 0 * * MON", zone = "America/Lima")
    public void programadaSemanal() {
        LocalDate lunes = LocalDate.now(LIMA).with(DayOfWeek.MONDAY);
        generarRotacionSemanal("BASURA", lunes);
        generarRotacionSemanal("COMPRAS", lunes);
    }

    // Render (plan gratuito) apaga el servidor cuando no hay uso: al despertar se ponen al día las tareas diarias
    @EventListener(ApplicationReadyEvent.class)
    public void alIniciar() {
        if (!alIniciarActivo) {
            return;
        }
        try {
            ejecutarDiarias();
        } catch (Exception ex) {
            log.warn("No se pudieron ejecutar las tareas diarias al iniciar: {}", ex.getMessage());
        }
    }

    public List<String> ejecutarDiarias() {
        List<String> r = new ArrayList<>();
        r.addAll(aceptarEntregasVencidas());
        r.addAll(actualizarDelegadas());
        r.addAll(publicarMenusAprobados());
        log.info("Tareas diarias de RedBeca: {}", r);
        return r;
    }

    // ==================== HU-029: aceptación automática de entregas ====================

    public List<String> aceptarEntregasVencidas() {
        List<String> r = new ArrayList<>();
        LocalDateTime ahora = LocalDateTime.now(LIMA);
        for (EntregaLimpieza e : eS.list()) {
            String estado = e.getEstadoRevision() == null ? "" : e.getEstadoRevision().toUpperCase();
            // Solo las que esperan revisión; las aceptadas, rechazadas o en intervención no se tocan (CA-02, 03, 07, 09)
            if (!estado.equals("PENDIENTE") && !estado.equals("EN_REVISION")) {
                continue;
            }
            LocalDateTime limite = e.getFechaLimiteRevision() != null
                    ? e.getFechaLimiteRevision()
                    : e.getFechaEntrega().plusHours(horasRevision);
            if (!ahora.isAfter(limite)) {
                continue;
            }
            // Si la revisora ya marcó algún ítem como no cumplido, hay observaciones: no se acepta sola
            if (!riS.listarNoCumplidosPorEntrega(e.getIdEntrega()).isEmpty()) {
                continue;
            }
            e.setEstadoRevision("ACEPTADA_AUTOMATICA");
            e.setTipoAceptacion("AUTOMATICA");
            e.setFechaRevision(ahora);
            e.setObservacionRevision("Aceptada automáticamente por el sistema: venció el plazo de revisión sin observaciones.");
            eS.update(e);

            Users duena = e.getTurno().getUser();
            HistorialEntrega h = new HistorialEntrega();
            h.setEntrega(e);
            h.setEstadoAnterior(estado);
            h.setEstadoNuevo("ACEPTADA_AUTOMATICA");
            h.setObservacion("Generado por el sistema (aceptación automática).");
            h.setUsuario(e.getRevisora() != null ? e.getRevisora() : duena);
            h.setFecha(ahora);
            heS.insert(h);

            notificar(duena, "ENTREGA", "Tu entrega de limpieza " + e.getIdEntrega() + " fue aceptada automáticamente.", e.getIdEntrega());
            if (e.getRevisora() != null) {
                notificar(e.getRevisora(), "ENTREGA", "La entrega " + e.getIdEntrega() + " se aceptó automáticamente porque venció el plazo de revisión.", e.getIdEntrega());
            }
            r.add("Entrega " + e.getIdEntrega() + " aceptada automáticamente");
        }
        return r;
    }

    // ==================== RN-17/RN-18: inicio y fin de los períodos de delegada ====================

    public List<String> actualizarDelegadas() {
        List<String> r = new ArrayList<>();
        LocalDate hoy = LocalDate.now(LIMA);

        // 1. Terminar los períodos vencidos y retirar solo el rol DELEGADA
        for (PeriodoDelegada p : pdS.list()) {
            if ("ACTIVA".equals(p.getEstado()) && p.getFechaFin().isBefore(hoy)) {
                p.setEstado("FINALIZADA");
                if (p.getFechaFinEfectiva() == null) {
                    p.setFechaFinEfectiva(p.getFechaFin());
                }
                pdS.update(p);
                for (Role rol : rS.listarPorUsuario(p.getUser().getId())) {
                    if ("DELEGADA".equalsIgnoreCase(rol.getRol())) {
                        rS.delete(rol.getId());
                    }
                }
                notificar(p.getUser(), "DELEGADA", "Terminó tu período como delegada. Gracias por tu servicio.", p.getIdPeriodo());
                r.add("Período " + p.getIdPeriodo() + " finalizado");
            }
        }

        // 2. Activar el período PROGRAMADA (ya aprobado por el equipo) que empieza hoy o antes
        for (PeriodoDelegada p : pdS.list()) {
            if ("PROGRAMADA".equals(p.getEstado()) && !p.getFechaInicio().isAfter(hoy) && !p.getFechaFin().isBefore(hoy)) {
                if (pdS.existeEstado("ACTIVA")) {
                    r.add("Período " + p.getIdPeriodo() + " no se activó: todavía hay otra delegada ACTIVA (revisar el equipo técnico)");
                    continue;
                }
                p.setEstado("ACTIVA");
                pdS.update(p);
                if (!rS.existeRolEnUsuario(p.getUser().getId(), "DELEGADA")) {
                    Role rol = new Role();
                    rol.setRol("DELEGADA");
                    rol.setUser(p.getUser());
                    rS.insert(rol);
                }
                notificar(p.getUser(), "DELEGADA", "Desde hoy eres la delegada de la residencia.", p.getIdPeriodo());
                r.add("Período " + p.getIdPeriodo() + " activado");
            }
        }
        return r;
    }

    // ==================== RN-60: publicar menús aprobados 2 días antes de que empiece su semana ====================

    public List<String> publicarMenusAprobados() {
        List<String> r = new ArrayList<>();
        LocalDate hoy = LocalDate.now(LIMA);
        for (MenuSemanal m : msS.listarPorEstado("APROBADO")) {
            if (!m.getFechaInicio().minusDays(diasAntesPublicacion).isAfter(hoy)) {
                m.setEstado("PUBLICADO");
                m.setPublicadoAutomatico(true);
                m.setFechaPublicacion(LocalDateTime.now(LIMA));
                msS.update(m);
                r.add("Menú " + m.getIdMenuSemanal() + " publicado");
            }
        }
        return r;
    }

    // ==================== HU-020: rotación mensual de limpieza ====================

    public List<String> generarRotacionLimpieza(YearMonth mes) {
        List<String> r = new ArrayList<>();
        LocalDate inicio = mes.atDay(1);
        LocalDate fin = mes.atEndOfMonth();

        // CA-04 / RN-30: si ya existe el cronograma del mes, no se duplica
        boolean existe = tS.listarPorRangoFechas(inicio, fin).stream()
                .anyMatch(t -> "LIMPIEZA".equalsIgnoreCase(t.getTipoActividad()) && t.getGrupoLimpieza() != null);
        if (existe) {
            r.add("La rotación de limpieza de " + mes + " ya existe: no se generó nada nuevo.");
            return r;
        }

        List<GrupoLimpieza> grupos = glS.list().stream()
                .filter(g -> !g.getFechaInicio().isAfter(fin) && (g.getFechaFin() == null || !g.getFechaFin().isBefore(inicio)))
                .sorted(Comparator.comparing(GrupoLimpieza::getIdGrupo))
                .toList();
        List<Users> usuarias = habilitadas("LIMPIEZA", fin);

        if (grupos.isEmpty() || usuarias.isEmpty()) {
            r.add("No se generó la rotación de " + mes + ": faltan grupos de limpieza vigentes o beneficiarias habilitadas.");
            return r;
        }
        // RN-31 / RN-39: cada beneficiaria recibe un grupo; si no coinciden, interviene el equipo técnico
        if (grupos.size() != usuarias.size()) {
            r.add("No se generó la rotación de " + mes + ": hay " + usuarias.size() + " beneficiarias habilitadas y "
                    + grupos.size() + " grupos vigentes. Ajusta la agrupación de áreas.");
            return r;
        }

        // RN-26: se parte del mes anterior. CA-07: sin cronograma anterior no se inventa el orden
        YearMonth anterior = mes.minusMonths(1);
        Map<Long, Long> grupoAnterior = new HashMap<>();
        for (Turno t : tS.listarPorRangoFechas(anterior.atDay(1), anterior.atEndOfMonth())) {
            if ("LIMPIEZA".equalsIgnoreCase(t.getTipoActividad()) && t.getGrupoLimpieza() != null) {
                grupoAnterior.put(t.getUser().getId(), t.getGrupoLimpieza().getIdGrupo());
            }
        }
        if (grupoAnterior.isEmpty()) {
            r.add("No se generó la rotación de " + mes + ": no hay cronograma de " + anterior
                    + " para continuar el orden. Registra ese mes manualmente.");
            return r;
        }

        // RN-25/RN-27: cada beneficiaria avanza al grupo siguiente (circular); las nuevas ocupan los últimos lugares
        List<Long> idsGrupos = grupos.stream().map(GrupoLimpieza::getIdGrupo).toList();
        List<Users> orden = new ArrayList<>(usuarias);
        orden.sort(Comparator.comparingInt((Users u) -> {
            Long g = grupoAnterior.get(u.getId());
            int i = g == null ? -1 : idsGrupos.indexOf(g);
            return i < 0 ? Integer.MAX_VALUE : i;
        }).thenComparing(Users::getFechaIngreso, Comparator.nullsLast(Comparator.naturalOrder())));

        int n = grupos.size();
        for (int k = 0; k < n; k++) {
            Users u = orden.get(k);
            GrupoLimpieza g = grupos.get((k + 1) % n);
            List<GrupoLimpiezaZona> zonas = glzS.listarPorGrupo(g.getIdGrupo());

            Turno t = new Turno();
            t.setTipoActividad("LIMPIEZA");
            t.setFechaProgramada(fin);
            t.setEstado("PENDIENTE");
            t.setObservaciones("Rotación mensual de limpieza " + mes);
            t.setUser(u);
            t.setGrupoLimpieza(g);
            t.setZona(zonas.size() == 1 ? zonas.get(0).getZona() : null);
            t.setOrigen("AUTOMATICO");
            t.setFechaGeneracion(LocalDateTime.now(LIMA));
            tS.insert(t);
            notificar(u, "TURNO", "En " + mes + " te toca el grupo de limpieza " + g.getNombre() + ".", t.getIdTurno());
            r.add(u.getApodo() + " -> " + g.getNombre());
        }
        return r;
    }

    // ==================== HU-068 / RN-72 a RN-77: turnos semanales de basura y compras ====================

    public List<String> generarRotacionSemanal(String tipo, LocalDate lunes) {
        List<String> r = new ArrayList<>();
        String actividad = tipo.toUpperCase();
        LocalDate inicio = lunes.with(DayOfWeek.MONDAY);
        LocalDate domingo = inicio.plusDays(6);

        boolean existe = tS.listarPorRangoFechas(inicio, domingo).stream()
                .anyMatch(t -> actividad.equalsIgnoreCase(t.getTipoActividad()));
        if (existe) {
            r.add("El turno de " + actividad + " de la semana " + inicio + " ya existe: no se generó nada nuevo.");
            return r;
        }

        List<Users> usuarias = habilitadas(actividad, domingo);
        if (usuarias.isEmpty()) {
            r.add("No hay beneficiarias habilitadas para " + actividad + ": no se generó el turno.");
            return r;
        }
        // Se sigue el orden que ya existe (por ejemplo, el de diciembre): le toca a quien hace más tiempo
        // tuvo este turno. Quien nunca lo tuvo entra según su fecha de ingreso, es decir, después de las que ya rotaban.
        Map<Long, LocalDate> ultimaVez = new HashMap<>();
        for (Turno previo : tS.list()) {
            if (actividad.equalsIgnoreCase(previo.getTipoActividad()) && previo.getUser() != null
                    && previo.getFechaProgramada().isBefore(inicio)) {
                ultimaVez.merge(previo.getUser().getId(), previo.getFechaProgramada(), (a, b) -> a.isAfter(b) ? a : b);
            }
        }
        if (ultimaVez.isEmpty()) {
            r.add("No se generó el turno de " + actividad + ": no hay turnos anteriores para seguir el orden. Registra las primeras semanas manualmente.");
            return r;
        }
        usuarias.sort(Comparator.comparing((Users x) -> ultimaVez.getOrDefault(x.getId(),
                        x.getFechaIngreso() != null ? x.getFechaIngreso() : inicio))
                .thenComparing(Users::getId));
        int siguiente = 0;

        Users u = usuarias.get(siguiente);
        Turno t = new Turno();
        t.setTipoActividad(actividad);
        t.setFechaProgramada(domingo);
        t.setEstado("PENDIENTE");
        t.setObservaciones("Semana del " + inicio + " al " + domingo);
        t.setUser(u);
        t.setOrigen("AUTOMATICO");
        t.setFechaGeneracion(LocalDateTime.now(LIMA));
        tS.insert(t);
        notificar(u, "TURNO", "Esta semana (" + inicio + " al " + domingo + ") te toca " + actividad + ".", t.getIdTurno());
        r.add(actividad + " semana " + inicio + ": " + u.getApodo());
        return r;
    }

    // ==================== Ayudas ====================

    // Beneficiarias habilitadas, con participación activa en la actividad y sin egreso antes de la fecha (RN-76/RN-77)
    private List<Users> habilitadas(String actividad, LocalDate hasta) {
        Set<Long> participan = new HashSet<>();
        for (ParticipacionActividad p : paS.listarActivasPorActividad(actividad)) {
            participan.add(p.getUser().getId());
        }
        List<Users> lista = new ArrayList<>();
        for (Users u : uS.list()) {
            if (Boolean.TRUE.equals(u.getEnabled()) && participan.contains(u.getId())
                    && (u.getFechaEgreso() == null || u.getFechaEgreso().isAfter(hasta))) {
                lista.add(u);
            }
        }
        return lista;
    }

    private void notificar(Users u, String tipo, String mensaje, Long idEvento) {
        Notificacion n = new Notificacion();
        n.setUsuario(u);
        n.setTipo(tipo);
        n.setMensaje(mensaje);
        n.setFecha(LocalDateTime.now(LIMA));
        n.setLeida(false);
        n.setIdEvento(idEvento);
        nS.insert(n);
    }
}
