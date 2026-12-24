package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.PendienteCasa;
import pe.edu.upc.buckner_backend.entities.RespuestaPendiente;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.IPendienteCasaRepository;
import pe.edu.upc.buckner_backend.repositories.IRespuestaPendienteRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPendienteCasaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPushService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pendientes de la casa. Cada chica tiene que responder («es mío», «no es mío» o «entendido»):
 * mientras no responda, RedBeca le insiste; si nadie lo resuelve en un día, se enteran la delegada y la administración.
 */
@Service
public class PendienteCasaServiceImplement implements IPendienteCasaService {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final Map<String, String> TITULOS = Map.of(
            "PLATOS_SUCIOS", "Hay platos sucios",
            "SIN_GUARDAR", "Hay cosas sin guardar",
            "DE_QUIEN_ES", "¿De quién es esto?",
            "ROPA", "Hay ropa por recoger",
            "BASURA", "Hay basura por sacar",
            "OTRO", "Pendiente de la casa",
            "NO_TOCAR", "No tocar, tiene dueña",
            "PARA_TODAS", "Hay para todas");

    private final IPendienteCasaRepository pR;
    private final IRespuestaPendienteRepository rR;
    private final IUsersService uS;
    private final INotificacionService nS;
    private final IPushService pushS;

    public PendienteCasaServiceImplement(IPendienteCasaRepository pR, IRespuestaPendienteRepository rR, IUsersService uS,
                                         INotificacionService nS, IPushService pushS) {
        this.pR = pR;
        this.rR = rR;
        this.uS = uS;
        this.nS = nS;
        this.pushS = pushS;
    }

    @Override
    @Transactional
    public void insert(PendienteCasa p) {
        if (!TITULOS.containsKey(p.getTipo())) {
            throw new BusinessException("El tipo de pendiente no es válido.");
        }
        if (p.getUrlFoto() != null && !p.getUrlFoto().startsWith("https://")) {
            throw new BusinessException("El enlace de la foto no es válido.");
        }
        if (p.getUrlFoto() == null && p.getMensaje() == null) {
            throw new BusinessException("Agrega una foto o escribe qué pasa.");
        }
        if (soloInforma(p)) {
            p.setResponsable(null);
        }
        p.setEstado("ABIERTO");
        p.setEscalado(false);
        p.setFecha(LocalDateTime.now(LIMA));
        pR.save(p);
        if (p.getResponsable() != null) {
            pedirRespuesta(p, List.of(p.getResponsable()));
        } else {
            pedirRespuesta(p, uS.listarBeneficiariasActivas());
        }
    }

    @Override
    public List<PendienteCasa> list() {
        return pR.findTop100ByOrderByFechaDesc();
    }

    @Override
    public Optional<PendienteCasa> listId(Long id) {
        return pR.findById(id);
    }

    @Override
    public List<PendienteCasa> listarAbiertos() {
        return pR.findByEstadoOrderByFechaDesc("ABIERTO");
    }

    @Override
    public List<PendienteCasa> listarPorResponder(Long idUsuario) {
        return rR.findByUsuario_IdAndRespuestaIsNullAndPendiente_EstadoOrderByPendiente_FechaAsc(idUsuario, "ABIERTO").stream()
                .map(RespuestaPendiente::getPendiente)
                // Si otra ya dijo «es mío», a las demás no se les pregunta más
                .filter(p -> p.getResponsable() == null || p.getResponsable().getId().equals(idUsuario))
                .toList();
    }

    @Override
    public List<RespuestaPendiente> listarRespuestas(Long idPendiente) {
        return rR.findByPendiente_IdPendienteOrderByUsuario_Apodo(idPendiente);
    }

    @Override
    @Transactional
    public void marcarVisto(PendienteCasa p, Users usuaria) {
        rR.findByPendiente_IdPendienteAndUsuario_Id(p.getIdPendiente(), usuaria.getId())
                .filter(r -> r.getFechaVisto() == null)
                .ifPresent(r -> {
                    r.setFechaVisto(LocalDateTime.now(LIMA));
                    rR.save(r);
                });
    }

    @Override
    @Transactional
    public void responder(PendienteCasa p, Users usuaria, String respuesta) {
        if (!"ABIERTO".equals(p.getEstado())) {
            throw new BusinessException("Este pendiente ya está resuelto.");
        }
        Set<String> validas = "NO_TOCAR".equals(p.getTipo()) ? Set.of("ENTERADA") : Set.of("ES_MIO", "NO_ES_MIO");
        if (!validas.contains(respuesta)) {
            throw new BusinessException("La respuesta no es válida.");
        }
        RespuestaPendiente r = rR.findByPendiente_IdPendienteAndUsuario_Id(p.getIdPendiente(), usuaria.getId())
                .orElseThrow(() -> new BusinessException("Este pendiente no te pide una respuesta."));
        LocalDateTime ahora = LocalDateTime.now(LIMA);
        if (r.getFechaVisto() == null) {
            r.setFechaVisto(ahora);
        }
        r.setRespuesta(respuesta);
        r.setFechaRespuesta(ahora);
        rR.save(r);

        boolean esLaResponsable = p.getResponsable() != null && p.getResponsable().getId().equals(usuaria.getId());
        if ("ES_MIO".equals(respuesta) && (p.getResponsable() == null || esLaResponsable)) {
            p.setResponsable(usuaria);
            p.setUltimoAviso(ahora);
            pR.save(p);
            avisarAlReportar(p, usuaria.getApodo() + " dijo que es suyo y ya va: " + describir(p));
        } else if ("NO_ES_MIO".equals(respuesta)) {
            if (esLaResponsable) {
                // Iba dirigido a ella, o antes dijo que era suyo: ahora se le pregunta al resto
                p.setResponsable(null);
                pR.save(p);
                pedirRespuesta(p, uS.listarBeneficiariasActivas());
            }
            List<RespuestaPendiente> todas = listarRespuestas(p.getIdPendiente());
            if (p.getResponsable() == null && todas.stream().allMatch(x -> "NO_ES_MIO".equals(x.getRespuesta()))) {
                escalar(p, "Todas respondieron que no es suyo.");
            }
        }
    }

    @Override
    @Transactional
    public void resolver(PendienteCasa p, Users usuaria) {
        if (!"ABIERTO".equals(p.getEstado())) {
            return;
        }
        p.setEstado("RESUELTO");
        p.setResueltoPor(usuaria);
        p.setFechaResuelto(LocalDateTime.now(LIMA));
        pR.save(p);
        if (!usuaria.getId().equals(p.getReportadoPor().getId())) {
            avisarAlReportar(p, "Resuelto por " + usuaria.getApodo() + ": " + describir(p));
        }
    }

    @Override
    @Transactional
    public int recordar(LocalDateTime ahora) {
        int enviados = 0;
        for (PendienteCasa p : listarAbiertos()) {
            if (vencio(p, ahora)) {
                continue;
            }
            // Después de avisar a la delegada y a la administración se insiste menos seguido
            int minutos = Boolean.TRUE.equals(p.getEscalado()) ? 180 : 60;
            List<RespuestaPendiente> todas = listarRespuestas(p.getIdPendiente());
            for (RespuestaPendiente r : todas) {
                boolean leToca = p.getResponsable() == null || p.getResponsable().getId().equals(r.getUsuario().getId());
                if (r.getRespuesta() == null && leToca && paso(r.getUltimoAviso(), minutos, ahora)) {
                    avisar(p, r, "Falta tu respuesta: ", ahora);
                    enviados++;
                }
            }
            boolean acepto = p.getResponsable() != null && todas.stream()
                    .anyMatch(r -> r.getUsuario().getId().equals(p.getResponsable().getId()) && "ES_MIO".equals(r.getRespuesta()));
            if (acepto && paso(p.getUltimoAviso(), 120, ahora)) {
                pushS.enviar(p.getResponsable(), "Te falta resolver esto", describir(p) + ". Cuando termines, marca «Ya está».", "/pendientes", "pendiente-" + p.getIdPendiente());
                p.setUltimoAviso(ahora);
                pR.save(p);
                enviados++;
            }
            if (!soloInforma(p) && !Boolean.TRUE.equals(p.getEscalado()) && p.getFecha().isBefore(ahora.minusDays(1))) {
                String faltan = todas.stream().filter(r -> r.getRespuesta() == null).map(r -> r.getUsuario().getApodo()).collect(Collectors.joining(", "));
                escalar(p, "Lleva un día sin resolverse. " + (acepto ? "Dijo que es suyo: " + p.getResponsable().getApodo() + "."
                        : faltan.isEmpty() ? "Nadie dijo que es suyo." : "No respondieron: " + faltan + "."));
            }
        }
        return enviados;
    }

    // «No tocar» dura 2 días (regla de la casa para la comida) y «para todas», uno
    private boolean vencio(PendienteCasa p, LocalDateTime ahora) {
        int dias = "NO_TOCAR".equals(p.getTipo()) ? 2 : 1;
        if (!soloInforma(p) || p.getFecha().isAfter(ahora.minusDays(dias))) {
            return false;
        }
        p.setEstado("RESUELTO");
        p.setFechaResuelto(ahora);
        pR.save(p);
        if ("NO_TOCAR".equals(p.getTipo())) {
            avisarAlReportar(p, "Tu aviso de «no tocar» ya cumplió 2 días. Consúmelo o guárdalo: la comida de 2 días se bota. " + describir(p));
        }
        return true;
    }

    private boolean soloInforma(PendienteCasa p) {
        return "NO_TOCAR".equals(p.getTipo()) || "PARA_TODAS".equals(p.getTipo());
    }

    private boolean paso(LocalDateTime ultimo, int minutos, LocalDateTime ahora) {
        return ultimo == null || !ultimo.isAfter(ahora.minusMinutes(minutos));
    }

    private void pedirRespuesta(PendienteCasa p, List<Users> usuarias) {
        for (Users u : usuarias) {
            if (u.getId().equals(p.getReportadoPor().getId())) {
                continue;
            }
            if ("PARA_TODAS".equals(p.getTipo())) {
                pushS.enviar(u, TITULOS.get(p.getTipo()), detalle(p) + ". Avisa " + p.getReportadoPor().getApodo() + ".", "/pendientes", "pendiente-" + p.getIdPendiente());
                continue;
            }
            if (rR.findByPendiente_IdPendienteAndUsuario_Id(p.getIdPendiente(), u.getId()).isPresent()) {
                continue;
            }
            RespuestaPendiente r = new RespuestaPendiente();
            r.setPendiente(p);
            r.setUsuario(u);
            r.setVecesAvisada(0);
            avisar(p, r, "", LocalDateTime.now(LIMA));
        }
    }

    private void avisar(PendienteCasa p, RespuestaPendiente r, String antes, LocalDateTime ahora) {
        String pide = "NO_TOCAR".equals(p.getTipo()) ? ". Es de " + p.getReportadoPor().getApodo() + "." : ". Responde si es tuyo o no.";
        pushS.enviar(r.getUsuario(), TITULOS.get(p.getTipo()), antes + detalle(p) + pide, "/pendientes", "pendiente-" + p.getIdPendiente());
        r.setUltimoAviso(ahora);
        r.setVecesAvisada(r.getVecesAvisada() + 1);
        rR.save(r);
    }

    private void avisarAlReportar(PendienteCasa p, String mensaje) {
        nS.notificar(p.getReportadoPor(), "PENDIENTE", mensaje, p.getIdPendiente());
    }

    private void escalar(PendienteCasa p, String motivo) {
        if (Boolean.TRUE.equals(p.getEscalado())) {
            return;
        }
        p.setEscalado(true);
        pR.save(p);
        Map<Long, Users> destino = new LinkedHashMap<>();
        for (String rol : List.of("DELEGADA", "ADMIN")) {
            uS.buscarPorRolYEstado(rol, true).forEach(u -> destino.put(u.getId(), u));
        }
        destino.values().forEach(u -> nS.notificar(u, "PENDIENTE", describir(p) + ". " + motivo, p.getIdPendiente()));
    }

    // Para el celular, donde el título ya dice qué pasa. Ej.: «Cocina: la olla grande»
    private String detalle(PendienteCasa p) {
        String foto = p.getMensaje() == null ? "mira la foto" : p.getMensaje();
        return p.getLugar() == null ? foto : p.getLugar() + ": " + foto;
    }

    // Ej.: «Hay platos sucios (Cocina): la olla grande»
    private String describir(PendienteCasa p) {
        String s = TITULOS.get(p.getTipo());
        if (p.getLugar() != null) {
            s += " (" + p.getLugar() + ")";
        }
        return p.getMensaje() == null ? s : s + ": " + p.getMensaje();
    }
}
