package pe.edu.upc.buckner_backend.automatizaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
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
    private final IEgresoService egS;
    private final IExcepcionTurnoService etS;

    // RF-108 / HU-072: días antes del vencimiento del turno en que se envía el recordatorio
    @Value("${redbeca.turnos.dias-recordatorio:1}")
    private int diasRecordatorio;

    // Plazo para revisar una entrega de limpieza (RN-44/RN-45). El documento lo deja pendiente de configurar.
    @Value("${redbeca.limpieza.horas-revision:24}")
    private int horasRevision;

    // Días de anticipación con que se publica el menú aprobado (decisión de Dayana: 2 días antes)
    @Value("${redbeca.menu.dias-antes-publicacion:2}")
    private int diasAntesPublicacion;

    public AutomatizacionesRedBeca(IEntregaLimpiezaService eS, IRevisionItemService riS, IHistorialEntregaService heS,
                                   INotificacionService nS, IPeriodoDelegadaService pdS, IRoleService rS,
                                   IMenuSemanalService msS, ITurnoService tS, IGrupoLimpiezaService glS,
                                   IGrupoLimpiezaZonaService glzS, IUsersService uS, IParticipacionActividadService paS,
                                   IEgresoService egS, IExcepcionTurnoService etS) {
        this.egS = egS;
        this.etS = etS;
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
    @Transactional
    public void programadaDiaria() {
        ejecutarDiarias();
    }

    // El día 25 de cada mes, la rotación de limpieza del mes siguiente
    @Scheduled(cron = "0 0 1 25 * *", zone = "America/Lima")
    @Transactional
    public void programadaMensual() {
        generarRotacionLimpieza(YearMonth.now(LIMA).plusMonths(1));
    }

    // Cada lunes a las 00:30, los turnos de basura y compras de esa semana
    @Scheduled(cron = "0 30 0 * * MON", zone = "America/Lima")
    @Transactional
    public void programadaSemanal() {
        LocalDate lunes = LocalDate.now(LIMA).with(DayOfWeek.MONDAY);
        generarRotacionSemanal("BASURA", lunes);
        generarRotacionSemanal("COMPRAS", lunes);
    }

    @Transactional
    public List<String> ejecutarDiarias() {
        List<String> r = new ArrayList<>();
        r.addAll(aceptarEntregasVencidas());
        r.addAll(actualizarDelegadas());
        r.addAll(publicarMenusAprobados());
        r.addAll(revisarCorrecciones());
        r.addAll(recordarTurnos());
        r.addAll(ejecutarEgresos());
        r.addAll(escalarPedidosSinRespuesta());
        // Cocina: la semana actual y, desde el viernes, también la siguiente
        LocalDate hoy = LocalDate.now(LIMA);
        r.addAll(generarTurnosCocina(hoy));
        if (hoy.getDayOfWeek().getValue() >= DayOfWeek.FRIDAY.getValue()) {
            r.addAll(generarTurnosCocina(hoy.plusWeeks(1)));
        }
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
                // HU-041: aviso a las usuarias activas; las desactivadas no reciben (CA-07) y no se duplica (CA-06)
                for (Users u : uS.listarActivas()) {
                    if (!nS.existeNotificacion(u.getId(), "MENU", m.getIdMenuSemanal())) {
                        nS.notificar(u, "MENU", "Ya está publicado el menú de la semana del " + m.getFechaInicio()
                                + " al " + m.getFechaFin() + ".", m.getIdMenuSemanal());
                    }
                }
                r.add("Menú " + m.getIdMenuSemanal() + " publicado");
            }
        }
        return r;
    }

    // ==================== HU-028 / RN-46: plazo de corrección de entregas rechazadas ====================

    public List<String> revisarCorrecciones() {
        List<String> r = new ArrayList<>();
        LocalDateTime ahora = LocalDateTime.now(LIMA);

        // CA-HU028-06 / CA-HU030-06: recordatorio a la responsable cuando falta un día para el vencimiento
        List<EntregaLimpieza> conPlazo = eS.list().stream().filter(AutomatizacionesRedBeca::correccionDeLaAdministracion).toList();
        List<EntregaLimpieza> porVencer = new ArrayList<>(eS.listarCorreccionesPorVencer(ahora, ahora.plusDays(1)));
        conPlazo.stream().filter(e -> !ahora.isAfter(e.getFechaLimiteCorreccion()) && !e.getFechaLimiteCorreccion().isAfter(ahora.plusDays(1))).forEach(porVencer::add);
        for (EntregaLimpieza e : porVencer) {
            Users responsable = e.getTurno().getUser();
            if (!nS.existeNotificacion(responsable.getId(), "RECORDATORIO_CORRECCION", e.getIdEntrega())) {
                nS.notificar(responsable, "RECORDATORIO_CORRECCION", "Mañana vence el plazo para corregir tu entrega de limpieza "
                        + e.getIdEntrega() + " (" + e.getFechaLimiteCorreccion().toLocalDate() + ").", e.getIdEntrega());
                r.add("Recordatorio de corrección de la entrega " + e.getIdEntrega());
            }
        }
        // CA-HU028-07 / CA-HU030-07: vencido el plazo, la entrega queda atrasada y se alerta al equipo técnico
        List<EntregaLimpieza> vencidas = new ArrayList<>(eS.listarCorreccionesVencidas(ahora));
        conPlazo.stream().filter(e -> ahora.isAfter(e.getFechaLimiteCorreccion())).forEach(vencidas::add);
        for (EntregaLimpieza e : vencidas) {
            Users responsable = e.getTurno().getUser();
            for (Users admin : uS.buscarPorRolYEstado("ADMIN", true)) {
                if (!nS.existeNotificacion(admin.getId(), "CORRECCION_VENCIDA", e.getIdEntrega())) {
                    nS.notificar(admin, "CORRECCION_VENCIDA", "Venció el plazo de corrección de la entrega de limpieza " + e.getIdEntrega()
                            + " de " + responsable.getApodo() + ". Requiere intervención del equipo técnico.", e.getIdEntrega());
                    r.add("Corrección vencida de la entrega " + e.getIdEntrega() + " avisada a " + admin.getApodo());
                }
            }
        }
        return r;
    }

    // La administración le dio un plazo para corregir y todavía no la corrige
    static boolean correccionDeLaAdministracion(EntregaLimpieza e) {
        return "OBSERVADA".equalsIgnoreCase(e.getEstadoRevision()) && "NUEVA_CORRECCION".equals(e.getDecisionAdmin())
                && e.getFechaLimiteCorreccion() != null
                && (e.getFechaRevision() == null || e.getFechaEntrega() == null || !e.getFechaEntrega().isAfter(e.getFechaRevision()));
    }

    // ==================== HU-072 / RF-108: recordatorio de turnos ====================

    public List<String> recordarTurnos() {
        List<String> r = new ArrayList<>();
        LocalDate hoy = LocalDate.now(LIMA);
        for (Turno t : tS.listarPendientesEntre(hoy, hoy.plusDays(diasRecordatorio))) {
            // CA-HU072-08: si hay una sustitución aprobada, el recordatorio va a la sustituta
            List<ExcepcionTurno> sustituciones = etS.listarSustitucionesAprobadas(t.getIdTurno());
            Users responsable = sustituciones.isEmpty() ? t.getUser() : sustituciones.get(0).getSustituta();
            // CA-HU072-06: las cuentas desactivadas no reciben recordatorios
            if (responsable == null || !Boolean.TRUE.equals(responsable.getEnabled())) {
                continue;
            }
            // CA-HU072-07: no se duplica si la tarea se ejecuta dos veces
            if (nS.existeNotificacion(responsable.getId(), "RECORDATORIO", t.getIdTurno())) {
                continue;
            }
            nS.notificar(responsable, "RECORDATORIO", "Recordatorio: tu turno de " + t.getTipoActividad() + " vence el "
                    + t.getFechaProgramada() + ".", t.getIdTurno());
            r.add("Recordatorio del turno " + t.getIdTurno() + " para " + responsable.getApodo());
        }
        return r;
    }

    // ==================== HU-095 / HU-098: ejecución de egresos confirmados ====================

    public List<String> ejecutarEgresos() {
        List<String> r = new ArrayList<>();
        LocalDate hoy = LocalDate.now(LIMA);
        List<Users> admins = uS.buscarPorRolYEstado("ADMIN", true);
        // CA-HU095-01, 08 y 09: solo los CONFIRMADOS cuya fecha llegó; al quedar EJECUTADO no se repite
        for (Egreso eg : egS.listarPorEjecutar(hoy)) {
            Users u = eg.getUsuario();
            eg.setEstado("EJECUTADO");
            eg.setFechaEfectiva(hoy);
            egS.update(eg);

            // CA-HU095-02 y 04: la cuenta se desactiva y la beneficiaria ya no entra en nuevas rotaciones.
            // Sus turnos, compras, comprobantes y entregas se conservan (CA-HU095-05 y 06)
            u.setEnabled(false);
            if (u.getFechaEgreso() == null) {
                u.setFechaEgreso(eg.getFechaProgramada());
            }
            uS.update(u);

            // CA-HU095-07 y CA-HU098-01 a 07: el equipo técnico recibe lo que queda pendiente para reasignarlo
            int pendientes = (int) egS.pendientesDeUsuaria(u.getId(), hoy).stream()
                    .filter(item -> !"CUMPLIDO".equals(item[4]) && !"REASIGNADO".equals(item[4]))
                    .count();
            for (Users admin : admins) {
                nS.notificar(admin, "EGRESO", "Se ejecutó el egreso de " + u.getApodo() + " y su cuenta quedó desactivada. "
                        + (pendientes > 0 ? "Tiene " + pendientes + " responsabilidades pendientes: revísalas en el egreso " + eg.getIdEgreso() + "."
                                         : "No tiene responsabilidades pendientes."), eg.getIdEgreso());
            }
            r.add("Egreso " + eg.getIdEgreso() + " ejecutado (" + u.getApodo() + ")");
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
        // CA-HU022-09 / CA-HU023-03: si los grupos cambiaron (agrupación o separación), cada beneficiaria
        // continúa desde el grupo nuevo que contiene una de las zonas de su grupo anterior
        Map<Long, Integer> grupoPorZona = new HashMap<>();
        for (int i = 0; i < grupos.size(); i++) {
            for (GrupoLimpiezaZona gz : glzS.listarPorGrupo(grupos.get(i).getIdGrupo())) {
                grupoPorZona.put(gz.getZona().getIdZona(), i);
            }
        }
        List<Users> orden = new ArrayList<>(usuarias);
        orden.sort(Comparator.comparingInt((Users u) -> {
            Long g = grupoAnterior.get(u.getId());
            int i = g == null ? -1 : idsGrupos.indexOf(g);
            if (i < 0 && g != null) {
                for (GrupoLimpiezaZona gz : glzS.listarPorGrupo(g)) {
                    Integer nuevo = grupoPorZona.get(gz.getZona().getIdZona());
                    if (nuevo != null) {
                        i = nuevo;
                        break;
                    }
                }
            }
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

    // ==================== Turno diario de cocina ====================
    // Cada chica conserva su día de la semana (como ya lo hacen en la casa). Si una sale del programa o deja de
    // participar, su día pasa a quien no tenga día y, si todas tienen, a la que cocina menos días.

    @Transactional
    public List<String> generarTurnosCocina(LocalDate semana) {
        List<String> r = new ArrayList<>();
        LocalDate lunes = semana.with(DayOfWeek.MONDAY);
        if (!turnosCocina(lunes).isEmpty()) {
            return r; // la semana ya está repartida
        }
        // El reparto más reciente de las últimas 4 semanas. Sin uno anterior no se inventa el orden
        List<Turno> anterior = List.of();
        for (int i = 1; i <= 4 && anterior.isEmpty(); i++) {
            anterior = turnosCocina(lunes.minusWeeks(i));
        }
        if (anterior.isEmpty()) {
            r.add("No se generó el turno de cocina: registra una primera semana en Turnos para seguir ese orden.");
            return r;
        }
        List<Users> usuarias = habilitadas("COCINA", lunes.plusDays(6));
        if (usuarias.isEmpty()) {
            r.add("No hay beneficiarias habilitadas para COCINA: no se generó el turno.");
            return r;
        }
        usuarias.sort(Comparator.comparing(Users::getFechaIngreso, Comparator.nullsLast(Comparator.naturalOrder())).thenComparing(Users::getId));
        Map<Long, Users> porId = new HashMap<>();
        Map<Long, Integer> dias = new HashMap<>();
        usuarias.forEach(u -> { porId.put(u.getId(), u); dias.put(u.getId(), 0); });

        Map<DayOfWeek, Users> reparto = new TreeMap<>();
        List<DayOfWeek> libres = new ArrayList<>();
        for (Turno t : anterior) {
            DayOfWeek dia = t.getFechaProgramada().getDayOfWeek();
            Users u = porId.get(t.getUser().getId());
            if (reparto.containsKey(dia)) {
                continue;
            }
            if (u == null) {
                libres.add(dia);
            } else {
                reparto.put(dia, u);
                dias.merge(u.getId(), 1, Integer::sum);
            }
        }
        libres.removeIf(reparto::containsKey);
        // Si alguien se queda sin día y hay un día (lunes a sábado) sin cocinera, también se le asigna
        long sinDia = dias.values().stream().filter(n -> n == 0).count();
        for (int i = 1; i <= 6 && libres.size() < sinDia; i++) {
            DayOfWeek dia = DayOfWeek.of(i);
            if (!reparto.containsKey(dia) && !libres.contains(dia)) {
                libres.add(dia);
            }
        }
        for (DayOfWeek dia : libres.stream().distinct().sorted().toList()) {
            Users u = usuarias.stream().min(Comparator.comparingInt((Users x) -> dias.get(x.getId()))).orElseThrow();
            reparto.put(dia, u);
            dias.merge(u.getId(), 1, Integer::sum);
        }

        for (Map.Entry<DayOfWeek, Users> e : reparto.entrySet()) {
            LocalDate fecha = lunes.with(e.getKey());
            if (fecha.isBefore(LocalDate.now(LIMA))) {
                continue; // no se crean turnos de días que ya pasaron
            }
            Turno t = new Turno();
            t.setTipoActividad("COCINA");
            t.setFechaProgramada(fecha);
            t.setEstado("PENDIENTE");
            t.setUser(e.getValue());
            t.setOrigen("AUTOMATICO");
            t.setFechaGeneracion(LocalDateTime.now(LIMA));
            tS.insert(t);
            r.add("COCINA " + fecha + ": " + e.getValue().getApodo());
        }
        return r;
    }

    private List<Turno> turnosCocina(LocalDate lunes) {
        return tS.listarPorRangoFechas(lunes, lunes.plusDays(6)).stream()
                .filter(t -> "COCINA".equalsIgnoreCase(t.getTipoActividad()) && !"CANCELADO".equalsIgnoreCase(t.getEstado()))
                .toList();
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

    // ==================== Pedidos de ayuda sin respuesta ====================
    // Si la delegada no responde un pedido de ayuda en 2 días, pasa solo a la administración.
    // (Antes lo hacía el navegador de cualquier usuaria; ahora cada una solo ve sus notificaciones.)
    public List<String> escalarPedidosSinRespuesta() {
        List<String> r = new ArrayList<>();
        Set<Long> admins = new HashSet<>();
        for (Role x : rS.listarPorRol("ADMIN")) {
            admins.add(x.getUser().getId());
        }
        Set<Long> delegadas = new HashSet<>();
        for (Role x : rS.listarPorRol("DELEGADA")) {
            delegadas.add(x.getUser().getId());
        }
        if (admins.isEmpty()) {
            return r;
        }
        LocalDateTime limite = LocalDateTime.now(LIMA).minusDays(2);
        for (Notificacion n : nS.list()) {
            Long duena = n.getUsuario() == null ? null : n.getUsuario().getId();
            boolean vencido = "PEDIDO".equals(n.getTipo()) && !Boolean.TRUE.equals(n.getLeida())
                    && duena != null && delegadas.contains(duena) && !admins.contains(duena)
                    && n.getFecha() != null && n.getFecha().isBefore(limite);
            if (!vencido) {
                continue;
            }
            for (Long idAdmin : admins) {
                uS.listId(idAdmin).ifPresent(a -> notificar(a, "PEDIDO", n.getMensaje() + " · (pasó solo: 2 días sin respuesta)", n.getIdEvento()));
            }
            n.setLeida(true);
            nS.update(n);
            r.add("Pedido " + n.getIdNotificacion() + " pasado a la administración");
        }
        return r;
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
