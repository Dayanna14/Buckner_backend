package pe.edu.upc.buckner_backend.automatizaciones;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/**
 * HU-034 y HU-035: genera la propuesta de menú semanal (RN-53 a RN-62).
 * - Solo platos activos con receta VIGENTE que tenga ingredientes (CA-HU034-04 y 05).
 * - No repite platos de los últimos N días (30 por defecto, configurable) ni dentro de la misma semana.
 * - Varía la proteína: evita la del día anterior y prefiere la menos usada en la semana.
 * - Prefiere platos sin choque con restricciones alimentarias. Los choques que queden y los platos que se
 *   repitan se consultan en /api/platos-menu/restricciones-pendientes y /api/menus-semanales/repetidos.
 * - Deja el menú en PROPUESTO, pendiente de aprobación (CA-HU034-06). No toca menús históricos (RN-62).
 */
@Component
public class GeneradorMenuSemanal {

    private final IMenuSemanalService msS;
    private final IPlatoMenuService pmS;
    private final IPlatoService plS;
    private final IVersionRecetaService vrS;
    private final IIngredientePlatoService ipS;
    private final IRestriccionAlimentariaService raS;
    private final IAtencionRestriccionService arS;
    private final SecureRandom azar = new SecureRandom();

    @Value("${redbeca.menu.dias-sin-repetir:30}")
    private int diasSinRepetir;

    @Value("${redbeca.menu.dias-preparacion:6}")
    private int diasPreparacion; // 6 = lunes a sábado; el domingo no hay responsable de almuerzo

    public GeneradorMenuSemanal(IMenuSemanalService msS, IPlatoMenuService pmS, IPlatoService plS,
                                IVersionRecetaService vrS, IIngredientePlatoService ipS,
                                IRestriccionAlimentariaService raS, IAtencionRestriccionService arS) {
        this.msS = msS;
        this.pmS = pmS;
        this.plS = plS;
        this.vrS = vrS;
        this.ipS = ipS;
        this.raS = raS;
        this.arS = arS;
    }

    @Transactional
    public MenuSemanal generar(LocalDate dia, boolean regenerar, Users solicitante) {
        LocalDate lunes = dia.with(DayOfWeek.MONDAY);
        LocalDate domingo = lunes.plusDays(6);

        // CA-HU034-09: no se duplica la semana; solo se regenera una propuesta que aún no fue aprobada
        MenuSemanal menu = msS.list().stream()
                .filter(m -> !m.getFechaInicio().isAfter(domingo) && !m.getFechaFin().isBefore(lunes))
                .findFirst()
                .orElse(null);
        if (menu != null) {
            String estado = menu.getEstado();
            if (!estado.equals("BORRADOR") && !estado.equals("PROPUESTO")) {
                throw new BusinessException("El menú de la semana del " + lunes + " ya está " + estado
                        + ". Para cambiarlo, primero debe ser DEVUELTO en /api/aprobaciones-menu.");
            }
            if (!regenerar) {
                throw new BusinessException("Ya existe un menú (" + estado + ") para la semana del " + lunes
                        + ". Revísalo en /api/menus-semanales/" + menu.getIdMenuSemanal()
                        + " o vuelve a generar con regenerar=true.");
            }
            for (PlatoMenu pm : pmS.listarPorMenu(menu.getIdMenuSemanal())) {
                if (!arS.listarPorPlatoMenu(pm.getIdPlatoMenu()).isEmpty()) {
                    throw new BusinessException("El plato del " + pm.getFecha()
                            + " ya tiene alternativas por restricción registradas. Modifica los platos uno por uno.");
                }
                pmS.delete(pm.getIdPlatoMenu());
            }
            menu.setVersion(menu.getVersion() == null ? 2 : menu.getVersion() + 1);
        } else {
            menu = new MenuSemanal();
            menu.setFechaInicio(lunes);
            menu.setFechaFin(domingo);
            menu.setVersion(1);
            menu.setPublicadoAutomatico(false);
        }
        menu.setEstado("PROPUESTO");
        menu.setGeneradoPor(solicitante);

        // Platos que se pueden usar: activos y con receta VIGENTE completa
        Map<Plato, VersionReceta> disponibles = new LinkedHashMap<>();
        for (Plato p : plS.listarActivos()) {
            vrS.obtenerVigente(p.getIdPlato())
                    .filter(v -> !ipS.listarPorVersion(v.getIdVersion()).isEmpty())
                    .ifPresent(v -> disponibles.put(p, v));
        }
        if (disponibles.isEmpty()) {
            throw new BusinessException("No se puede generar el menú: no hay platos activos con receta vigente e ingredientes.");
        }

        // Última fecha en que se programó cada plato (para no repetir dentro del período)
        Map<Long, LocalDate> ultimaVez = new HashMap<>();
        for (PlatoMenu pm : pmS.listarPorRangoFechas(lunes.minusDays(diasSinRepetir), lunes.minusDays(1))) {
            ultimaVez.merge(pm.getVersionReceta().getPlato().getIdPlato(), pm.getFecha(),
                    (a, b) -> a.isAfter(b) ? a : b);
        }

        msS.insert(menu);
        Set<Long> usadosSemana = new HashSet<>();
        Map<String, Integer> proteinasSemana = new HashMap<>();
        String proteinaAnterior = null;

        for (int i = 0; i < diasPreparacion; i++) {
            LocalDate fecha = lunes.plusDays(i);

            List<Plato> candidatos = disponibles.keySet().stream()
                    .filter(p -> !usadosSemana.contains(p.getIdPlato()))
                    .filter(p -> !ultimaVez.containsKey(p.getIdPlato()))
                    .toList();
            if (candidatos.isEmpty()) {
                // No alcanzan los platos para respetar el período: se usa el que hace más tiempo no se prepara (se ve en /api/menus-semanales/repetidos)
                candidatos = disponibles.keySet().stream()
                        .filter(p -> !usadosSemana.contains(p.getIdPlato()))
                        .sorted(Comparator.comparing((Plato p) -> ultimaVez.getOrDefault(p.getIdPlato(), LocalDate.MIN)))
                        .limit(1)
                        .toList();
                if (candidatos.isEmpty()) {
                    throw new BusinessException("No se puede completar el menú: hay " + disponibles.size()
                            + " platos disponibles y se necesitan " + diasPreparacion + " distintos en la semana.");
                }
            }

            // Preferir platos sin conflictos con restricciones alimentarias (RN-56)
            List<Plato> sinConflicto = candidatos.stream()
                    .filter(p -> raS.listarConflictosPorVersion(disponibles.get(p).getIdVersion()).isEmpty())
                    .toList();
            List<Plato> grupo = sinConflicto.isEmpty() ? candidatos : sinConflicto;

            // Variedad de proteína (RN-57): distinta a la del día anterior y la menos usada en la semana
            String anterior = proteinaAnterior;
            List<Plato> otraProteina = grupo.stream()
                    .filter(p -> anterior == null || !Objects.equals(p.getTipoProteina(), anterior))
                    .toList();
            if (!otraProteina.isEmpty()) {
                grupo = otraProteina;
            }
            int menosUsada = grupo.stream().mapToInt(p -> proteinasSemana.getOrDefault(p.getTipoProteina(), 0)).min().orElse(0);
            List<Plato> finalistas = grupo.stream()
                    .filter(p -> proteinasSemana.getOrDefault(p.getTipoProteina(), 0) == menosUsada)
                    .toList();
            Plato elegido = finalistas.get(azar.nextInt(finalistas.size()));
            VersionReceta version = disponibles.get(elegido);

            PlatoMenu pm = new PlatoMenu();
            pm.setFecha(fecha);
            pm.setMenu(menu);
            pm.setVersionReceta(version);
            pm.setCambiadoPorDelegada(false);
            pmS.insert(pm);

            usadosSemana.add(elegido.getIdPlato());
            proteinasSemana.merge(elegido.getTipoProteina(), 1, Integer::sum);
            proteinaAnterior = elegido.getTipoProteina();
        }
        return menu;
    }
}
