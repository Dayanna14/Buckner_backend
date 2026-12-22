package pe.edu.upc.buckner_backend.automatizaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * HU-022 y HU-023 (RF-32 a RF-36, RN-31 a RN-39): agrupa o separa las zonas de limpieza para que haya
 * tantos grupos como beneficiarias habilitadas.
 * - Cada zona empieza sola. Mientras sobren grupos, se juntan los dos de menor esfuerzo (RN-33 y RN-34)
 *   que se puedan agrupar y no sean incompatibles (RN-32 y CA-HU022-05).
 * - Si aumentan las beneficiarias, se vuelve a calcular desde las zonas solas: los grupos se separan (HU-023).
 * - Si la configuración resultante es la vigente, no se cambia nada (CA-HU023-05).
 * - Los grupos anteriores se cierran con fecha_fin y no se borran (RN-35, RN-37, CA-HU022-07).
 * - Si no hay una agrupación válida, no se publica nada y se avisa al equipo técnico (RN-39, CA-HU022-08).
 */
@Component
public class GeneradorGruposLimpieza {

    private static final Logger log = LoggerFactory.getLogger(GeneradorGruposLimpieza.class);

    private final IZonaService zS;
    private final ICompatibilidadZonaService czS;
    private final IGrupoLimpiezaService glS;
    private final IGrupoLimpiezaZonaService glzS;
    private final IUsersService uS;
    private final INotificacionService nS;

    public GeneradorGruposLimpieza(IZonaService zS, ICompatibilidadZonaService czS, IGrupoLimpiezaService glS,
                                   IGrupoLimpiezaZonaService glzS, IUsersService uS, INotificacionService nS) {
        this.zS = zS;
        this.czS = czS;
        this.glS = glS;
        this.glzS = glzS;
        this.uS = uS;
        this.nS = nS;
    }

    // El día 24 de cada mes se prepara la agrupación del mes siguiente; el 25 corre la rotación de limpieza
    @Scheduled(cron = "0 0 1 24 * *", zone = "America/Lima")
    public void programadaMensual() {
        YearMonth mes = YearMonth.now(AutomatizacionesRedBeca.LIMA).plusMonths(1);
        try {
            generar(mes, true);
        } catch (BusinessException ex) {
            for (Users admin : uS.buscarPorRolYEstado("ADMIN", true)) {
                nS.notificar(admin, "AGRUPACION", "No se pudo preparar la agrupación de zonas de " + mes + ": " + ex.getMessage(), null);
            }
            log.warn("Agrupación de {} no generada: {}", mes, ex.getMessage());
        }
    }

    /**
     * Calcula la agrupación del mes. Con confirmar = false solo devuelve la propuesta (sin guardar);
     * con confirmar = true cierra los grupos vigentes y registra los nuevos.
     */
    @Transactional
    public List<GrupoLimpieza> generar(YearMonth mes, boolean confirmar) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fin = mes.atEndOfMonth();

        // RF-32 / RN-31 / CA-HU022-10: solo cuentan las habilitadas para limpieza en ese mes
        int beneficiarias = uS.contarHabilitadas("LIMPIEZA", fin);
        List<Zona> zonas = zS.listarActivas();
        if (beneficiarias == 0) {
            throw new BusinessException("No hay beneficiarias habilitadas para limpieza en " + mes + ".");
        }
        if (zonas.isEmpty()) {
            throw new BusinessException("No hay zonas activas para agrupar.");
        }
        if (beneficiarias > zonas.size()) {
            throw new BusinessException("Hay " + beneficiarias + " beneficiarias y solo " + zonas.size()
                    + " zonas activas. El equipo técnico debe definir un trabajo conjunto.");
        }

        // CA-HU023-01 y 02: se parte de todas las zonas separadas
        List<List<Zona>> grupos = new ArrayList<>();
        for (Zona z : zonas) {
            grupos.add(new ArrayList<>(List.of(z)));
        }
        // RN-33 y RN-34: mientras sobren grupos, se juntan los dos compatibles de menor esfuerzo
        while (grupos.size() > beneficiarias) {
            int mejorA = -1;
            int mejorB = -1;
            double mejorEsfuerzo = Double.MAX_VALUE;
            for (int a = 0; a < grupos.size(); a++) {
                for (int b = a + 1; b < grupos.size(); b++) {
                    double esfuerzo = esfuerzo(grupos.get(a)) + esfuerzo(grupos.get(b));
                    if (esfuerzo < mejorEsfuerzo && sePuedenJuntar(grupos.get(a), grupos.get(b))) {
                        mejorEsfuerzo = esfuerzo;
                        mejorA = a;
                        mejorB = b;
                    }
                }
            }
            if (mejorA < 0) {
                throw new BusinessException("No existe una agrupación compatible para formar " + beneficiarias
                        + " grupos con las zonas activas. Se necesita la intervención del equipo técnico.");
            }
            grupos.get(mejorA).addAll(grupos.remove(mejorB));
        }

        // CA-HU023-05: si la configuración ya es la vigente, se mantiene tal cual
        List<GrupoLimpieza> vigentes = glS.vigentesEn(inicio);
        Set<Set<Long>> propuesta = new HashSet<>();
        for (List<Zona> g : grupos) {
            Set<Long> ids = new HashSet<>();
            g.forEach(z -> ids.add(z.getIdZona()));
            propuesta.add(ids);
        }
        Set<Set<Long>> actual = new HashSet<>();
        for (GrupoLimpieza g : vigentes) {
            Set<Long> ids = new HashSet<>();
            glzS.listarPorGrupo(g.getIdGrupo()).forEach(gz -> ids.add(gz.getZona().getIdZona()));
            actual.add(ids);
        }
        if (propuesta.equals(actual)) {
            return vigentes;
        }

        List<GrupoLimpieza> nuevos = new ArrayList<>();
        int numero = 1;
        for (List<Zona> g : grupos) {
            GrupoLimpieza grupo = new GrupoLimpieza();
            grupo.setNombre("Grupo " + numero++ + ". " + String.join(" + ", g.stream().map(Zona::getNombre).toList()));
            grupo.setFechaInicio(inicio);
            grupo.setEsfuerzoTotal(esfuerzo(g));
            nuevos.add(grupo);
        }
        if (!confirmar) {
            return nuevos;
        }

        // RN-37 / CA-HU022-07: los grupos anteriores se cierran, no se borran
        for (GrupoLimpieza g : vigentes) {
            if (!g.getFechaInicio().isBefore(inicio)) {
                throw new BusinessException("Ya hay grupos registrados desde " + inicio + " con otra configuración ("
                        + g.getNombre() + "). Ciérralos o elimínalos antes de generar una nueva agrupación para ese mes.");
            }
            g.setFechaFin(inicio.minusDays(1));
            glS.update(g);
        }
        // RN-35 / CA-HU022-06: cada zona conserva su identificador dentro del grupo
        for (int i = 0; i < nuevos.size(); i++) {
            glS.insert(nuevos.get(i));
            for (Zona z : grupos.get(i)) {
                GrupoLimpiezaZona gz = new GrupoLimpiezaZona();
                gz.setGrupo(nuevos.get(i));
                gz.setZona(z);
                glzS.insert(gz);
            }
        }
        log.info("Agrupación de {}: {} grupos", mes, nuevos.size());
        return nuevos;
    }

    private double esfuerzo(List<Zona> grupo) {
        double total = 0;
        for (Zona z : grupo) {
            total += z.getEsfuerzoEstimado() == null ? 1 : z.getEsfuerzoEstimado();
        }
        return total;
    }

    // RN-32 / RF-34: Cocina (y toda zona no agrupable) va sola; CA-HU022-05: las incompatibles no se juntan
    private boolean sePuedenJuntar(List<Zona> a, List<Zona> b) {
        for (Zona x : a) {
            for (Zona y : b) {
                if (!agrupable(x) || !agrupable(y) || czS.sonIncompatibles(x.getIdZona(), y.getIdZona())) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean agrupable(Zona z) {
        return !Boolean.FALSE.equals(z.getAgrupable()) && !"COCINA".equalsIgnoreCase(z.getNombre().trim());
    }
}
