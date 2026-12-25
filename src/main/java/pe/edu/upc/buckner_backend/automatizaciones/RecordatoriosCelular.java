package pe.edu.upc.buckner_backend.automatizaciones;

import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import pe.edu.upc.buckner_backend.dtos.InformeMesDTO;
import java.util.Locale;
import java.time.format.TextStyle;
import java.time.YearMonth;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recordatorios que suenan en el celular y se repiten hasta que la usuaria responde o cumple.
 * De 11 p. m. a 7 a. m. no suena nada: lo de la noche llega en el resumen de las 8 a. m.
 */
@Component
public class RecordatoriosCelular {

    private static final String LIMA = "America/Lima";

    private final IPendienteCasaService pcS;
    private final IPushService pushS;
    private final INotificacionService nS;
    private final ITurnoService tS;
    private final IExcepcionTurnoService etS;
    private final IAvisoService aS;
    private final IAvisoLecturaService alS;
    private final IUsersService uS;
    private final IInformeMesService imS;
    private final IMenuSemanalService msS;

    public RecordatoriosCelular(IPendienteCasaService pcS, IPushService pushS, INotificacionService nS, ITurnoService tS,
                                IExcepcionTurnoService etS, IAvisoService aS, IAvisoLecturaService alS, IUsersService uS, IInformeMesService imS, IMenuSemanalService msS) {
        this.msS = msS;
        this.imS = imS;
        this.pcS = pcS;
        this.pushS = pushS;
        this.nS = nS;
        this.tS = tS;
        this.etS = etS;
        this.aS = aS;
        this.alS = alS;
        this.uS = uS;
    }

    // Platos sucios y demás pendientes: cada media hora se mira a quién le toca otro aviso
    @Scheduled(cron = "0 0/30 7-22 * * *", zone = LIMA)
    public void pendientes() {
        pcS.recordar(LocalDateTime.now(AutomatizacionesRedBeca.LIMA));
    }

    // 8 a. m.: lo que llegó de noche y quién cocina hoy
    @Scheduled(cron = "0 0 8 * * *", zone = LIMA)
    @Transactional
    public void manana() {
        LocalDateTime ahora = LocalDateTime.now(AutomatizacionesRedBeca.LIMA);
        for (Users u : uS.listarActivas()) {
            List<Notificacion> nuevas = nS.listarNoLeidas(u.getId()).stream()
                    .filter(n -> n.getFecha() != null && n.getFecha().isAfter(ahora.minusHours(9))
                            && esDeNoche(n.getFecha().toLocalTime()))
                    .toList();
            if (!nuevas.isEmpty()) {
                pushS.enviar(u, nuevas.size() == 1 ? "Tienes un aviso" : "Tienes " + nuevas.size() + " avisos",
                        nuevas.get(0).getMensaje(), "/avisos/ver", "resumen");
            }
        }
        recordarCocinaDeHoy(ahora.toLocalDate());
        reclamarCocinaDeAyer(ahora.toLocalDate());
        saludarCumpleanos(ahora.toLocalDate());
    }

    // Último día del mes a las 6 p. m. y el 1 a las 9 a. m.: el informe ya está armado, solo falta mirarlo y enviarlo
    @Scheduled(cron = "0 0 18 L * *", zone = LIMA)
    @Transactional
    public void informeListo() {
        avisarInforme(YearMonth.now(AutomatizacionesRedBeca.LIMA));
    }

    @Scheduled(cron = "0 0 9 1 * *", zone = LIMA)
    @Transactional
    public void informePendiente() {
        avisarInforme(YearMonth.now(AutomatizacionesRedBeca.LIMA).minusMonths(1));
    }

    void avisarInforme(YearMonth mes) {
        InformeMesDTO i = imS.armar(mes.toString());
        if ("CERRADO".equals(i.getPeriodo().getEstado()) || i.getFilas().isEmpty()) {
            return;
        }
        int n = i.getFilas().size(), a = i.getAvisos().size();
        String nombre = mes.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-PE"));
        for (Users u : uS.buscarPorRolYEstado("ADMIN", true)) {
            nS.notificar(u, "INFORME", "El informe de " + nombre + " está armado con " + n + (n == 1 ? " gasto" : " gastos")
                    + (a == 0 ? ". Solo falta enviarlo." : ". Hay " + a + (a == 1 ? " aviso" : " avisos") + " por revisar."), mes.getYear() * 100L + mes.getMonthValue());
        }
    }

    // De miércoles a sábado a las 10 a. m.: sin menú no hay lista de compras para el domingo
    @Scheduled(cron = "0 0 10 * * WED-SAT", zone = LIMA)
    @Transactional
    public void menuPendiente() {
        recordarMenu(LocalDate.now(AutomatizacionesRedBeca.LIMA));
    }

    void recordarMenu(LocalDate hoy) {
        LocalDate lunes = hoy.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        String estado = msS.list().stream()
                .filter(m -> !m.getFechaInicio().isAfter(lunes) && !m.getFechaFin().isBefore(lunes))
                .map(MenuSemanal::getEstado).findFirst().orElse("FALTA");
        if ("APROBADO".equals(estado) || "PUBLICADO".equals(estado)) {
            return;
        }
        boolean porAprobar = "PROPUESTO".equals(estado);
        List<Users> quienes = porAprobar ? List.of() : uS.buscarPorRolYEstado("DELEGADA", true);
        if (quienes.isEmpty()) {
            quienes = uS.buscarPorRolYEstado("ADMIN", true); // por aprobar, o no hay delegada
        }
        String texto = porAprobar ? "El menú de la próxima semana espera tu aprobación. Al aprobarlo se arma la lista de compras."
                : "Falta el menú de la próxima semana. Cuando esté aprobado, la lista de compras se arma sola.";
        for (Users u : quienes) {
            pushS.enviar(u, porAprobar ? "Menú por aprobar" : "Falta el menú", texto, porAprobar ? "/cocina/aprobar" : "/cocina/armar", "menu-pendiente");
        }
    }

    // 8, 9 y 10 p. m.: falta la foto de la cocina limpia
    @Scheduled(cron = "0 0 20-22 * * *", zone = LIMA)
    @Transactional
    public void cocinaLimpia() {
        LocalDate hoy = LocalDate.now(AutomatizacionesRedBeca.LIMA);
        for (Turno t : pendientesDe("COCINA", hoy, hoy)) {
            pushS.enviar(responsable(t), "Falta la foto de la cocina limpia",
                    "Hoy te tocó cocinar. Limpia la cocina, sube la foto y, si quedaron platos de otras, repórtalos.", "/limpieza/mis-turnos", "cocina");
        }
    }

    // 7:30 p. m.: la basura, todos los días de su semana hasta que marque «Ya la saqué»
    @Scheduled(cron = "0 30 19 * * *", zone = LIMA)
    @Transactional
    public void basura() {
        LocalDate hoy = LocalDate.now(AutomatizacionesRedBeca.LIMA);
        for (Turno t : pendientesDe("BASURA", hoy, hoy.plusDays(6))) {
            pushS.enviar(responsable(t), "Te toca sacar la basura", "Esta semana es tu turno. Cuando la saques, marca «Ya la saqué».", "/limpieza/mis-turnos", "basura");
        }
    }

    // Sábado y domingo a las 10 a. m.: las compras de la semana
    @Scheduled(cron = "0 0 10 * * SAT,SUN", zone = LIMA)
    @Transactional
    public void compras() {
        LocalDate hoy = LocalDate.now(AutomatizacionesRedBeca.LIMA);
        for (Turno t : pendientesDe("COMPRAS", hoy, hoy.plusDays(1))) {
            pushS.enviar(responsable(t), "Te tocan las compras", "Revisa la lista de la semana en RedBeca antes de salir.", "/compras", "compras");
        }
    }

    // 9 a. m., 1 p. m. y 7 p. m.: avisos de la casa que todavía no marca como leídos (de los últimos 7 días)
    @Scheduled(cron = "0 0 9,13,19 * * *", zone = LIMA)
    @Transactional
    public void avisosSinLeer() {
        LocalDateTime desde = LocalDateTime.now(AutomatizacionesRedBeca.LIMA).minusDays(7);
        List<Aviso> avisos = aS.listarActivos().stream()
                .filter(a -> a.getFechaPublicacion() != null && a.getFechaPublicacion().isAfter(desde))
                .toList();
        if (avisos.isEmpty()) {
            return;
        }
        for (Users u : uS.listarBeneficiariasActivas()) {
            Set<Long> leidos = alS.listarPorUsuario(u.getId()).stream().map(l -> l.getAviso().getIdAviso()).collect(Collectors.toSet());
            List<Aviso> faltan = avisos.stream()
                    .filter(a -> !leidos.contains(a.getIdAviso()) && !a.getUsuario().getId().equals(u.getId()))
                    .toList();
            if (!faltan.isEmpty()) {
                pushS.enviar(u, faltan.size() == 1 ? "Te falta leer un aviso" : "Te faltan leer " + faltan.size() + " avisos",
                        faltan.get(faltan.size() - 1).getTitulo() + ". Ábrelo y toca «Entendido».", "/avisos/ver", "avisos");
            }
        }
    }

    public static boolean esDeNoche(LocalTime hora) {
        return hora.getHour() >= 23 || hora.getHour() < 7;
    }

    // A la cumpleañera se le saluda y a las demás se les avisa. El 29 de febrero se celebra el 28 si el año no es bisiesto
    void saludarCumpleanos(LocalDate hoy) {
        List<Users> activas = uS.listarActivas();
        for (Users c : activas) {
            if (!cumpleHoy(c.getCumpleanos(), hoy)) {
                continue;
            }
            for (Users u : activas) {
                if (u.getId().equals(c.getId())) {
                    pushS.enviar(u, "¡Feliz cumpleaños, " + c.getApodo() + "! 🎂", "Que tengas un día muy bonito. Te queremos en casa.", "/inicio", "cumple");
                } else {
                    pushS.enviar(u, "Hoy cumple años " + c.getApodo() + " 🎂", "¡No te olvides de saludarla!", "/inicio", "cumple-" + c.getId());
                }
            }
        }
    }

    static boolean cumpleHoy(String cumpleanos, LocalDate hoy) {
        if (cumpleanos == null || cumpleanos.isBlank()) {
            return false;
        }
        return java.time.MonthDay.parse("--" + cumpleanos).atYear(hoy.getYear()).equals(hoy);
    }

    void recordarCocinaDeHoy(LocalDate hoy) {
        for (Turno t : pendientesDe("COCINA", hoy, hoy)) {
            pushS.enviar(responsable(t), "Hoy te toca cocinar", "Mira el menú de hoy. En la noche deja la cocina limpia y sube la foto.", "/cocina/menu", "cocina");
        }
    }

    // Si anoche no subió la foto, se le recuerda y se entera la delegada (una sola vez por turno)
    void reclamarCocinaDeAyer(LocalDate hoy) {
        for (Turno t : pendientesDe("COCINA", hoy.minusDays(1), hoy.minusDays(1))) {
            Users r = responsable(t);
            pushS.enviar(r, "Quedó pendiente la cocina de ayer", "No subiste la foto de la cocina limpia. Todavía puedes hacerlo.", "/limpieza/mis-turnos", "cocina-ayer");
            for (Users d : uS.buscarPorRolYEstado("DELEGADA", true)) {
                if (!nS.existeNotificacion(d.getId(), "COCINA_PENDIENTE", t.getIdTurno())) {
                    nS.notificar(d, "COCINA_PENDIENTE", r.getApodo() + " no subió la foto de la cocina limpia de ayer.", t.getIdTurno());
                }
            }
        }
    }

    private List<Turno> pendientesDe(String actividad, LocalDate desde, LocalDate hasta) {
        return tS.listarPendientesEntre(desde, hasta).stream()
                .filter(t -> actividad.equalsIgnoreCase(t.getTipoActividad()))
                .toList();
    }

    // Si hay un cambio de turno aprobado, le toca a la sustituta
    private Users responsable(Turno t) {
        List<ExcepcionTurno> cambios = etS.listarSustitucionesAprobadas(t.getIdTurno());
        return cambios.isEmpty() ? t.getUser() : cambios.get(0).getSustituta();
    }
}
