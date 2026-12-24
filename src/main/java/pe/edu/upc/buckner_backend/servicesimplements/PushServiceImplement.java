package pe.edu.upc.buckner_backend.servicesimplements;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ClavePush;
import pe.edu.upc.buckner_backend.entities.SuscripcionPush;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.IClavePushRepository;
import pe.edu.upc.buckner_backend.repositories.ISuscripcionPushRepository;
import pe.edu.upc.buckner_backend.securities.CifradoPush;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPushService;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class PushServiceImplement implements IPushService {

    private static final Logger log = LoggerFactory.getLogger(PushServiceImplement.class);

    private final IClavePushRepository cR;
    private final ISuscripcionPushRepository sR;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    // Los envíos salen aparte: quien registra algo no espera a que lleguen los avisos
    private final ExecutorService cola = Executors.newFixedThreadPool(2);
    private ClavePush clave;

    // Dirección de contacto que piden Google y Apple: la página de RedBeca (no un correo personal)
    @Value("${redbeca.push.contacto:https://buckner-frontend.vercel.app}")
    private String contacto;

    public PushServiceImplement(IClavePushRepository cR, ISuscripcionPushRepository sR) {
        this.cR = cR;
        this.sR = sR;
    }

    @PreDestroy
    public void cerrar() {
        cola.shutdown();
    }

    // Las claves se crean solas la primera vez y se reutilizan siempre (si cambiaran, habría que volver a activar los avisos)
    private synchronized ClavePush clave() {
        if (clave == null) {
            clave = cR.findFirstByOrderByIdClaveAsc().orElseGet(() -> {
                try {
                    KeyPair par = CifradoPush.nuevoPar();
                    ClavePush c = new ClavePush();
                    c.setPublica(CifradoPush.publicaATexto(par.getPublic()));
                    c.setPrivada(CifradoPush.privadaATexto(par.getPrivate()));
                    c.setFecha(LocalDateTime.now());
                    return cR.save(c);
                } catch (GeneralSecurityException ex) {
                    throw new IllegalStateException("No se pudieron crear las claves de los avisos.", ex);
                }
            });
        }
        return clave;
    }

    @Override
    public String clavePublica() {
        return clave().getPublica();
    }

    @Override
    public void suscribir(Users usuario, String endpoint, String p256dh, String auth) {
        if (!esServicioConocido(endpoint)) {
            throw new BusinessException("Este navegador no usa un servicio de avisos conocido. Prueba con Chrome, Edge, Firefox, Samsung Internet o Safari.");
        }
        try {
            CifradoPush.cifrar("prueba", p256dh, auth);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new BusinessException("El navegador envió una clave que no es válida. Vuelve a activar los avisos.");
        }
        // Si otra usuaria activó los avisos en este mismo equipo, pasan a la que lo usa ahora
        SuscripcionPush s = sR.findByEndpoint(endpoint).orElseGet(SuscripcionPush::new);
        s.setUsuario(usuario);
        s.setEndpoint(endpoint);
        s.setP256dh(p256dh);
        s.setAuth(auth);
        s.setFecha(LocalDateTime.now());
        sR.save(s);
    }

    @Override
    public void darDeBaja(Users usuario, String endpoint) {
        sR.findByEndpoint(endpoint)
                .filter(s -> s.getUsuario().getId().equals(usuario.getId()))
                .ifPresent(sR::delete);
    }

    @Override
    public List<SuscripcionPush> list() {
        return sR.findAll();
    }

    @Override
    public void enviar(Users usuario, String titulo, String mensaje, String ruta, String etiqueta) {
        if (usuario == null || usuario.getId() == null || !Boolean.TRUE.equals(usuario.getEnabled())) {
            return;
        }
        List<SuscripcionPush> equipos = sR.findByUsuario_Id(usuario.getId());
        if (equipos.isEmpty()) {
            return;
        }
        // Formato que entiende el service worker de Angular (ngsw)
        String cuerpo = json.writeValueAsString(Map.of("notification", Map.of(
                "title", titulo,
                "body", mensaje.length() > 300 ? mensaje.substring(0, 297) + "..." : mensaje,
                "icon", "/icons/icono-192.png",
                "tag", etiqueta,
                "renotify", true,
                "requireInteraction", true, // se queda en pantalla hasta que la toquen
                "vibrate", List.of(300, 120, 300, 120, 300),
                "data", Map.of("onActionClick", Map.of("default", Map.of("operation", "navigateLastFocusedOrOpen", "url", ruta))))));
        ClavePush c = clave();
        for (SuscripcionPush s : equipos) {
            cola.execute(() -> entregar(s, cuerpo, c));
        }
    }

    private void entregar(SuscripcionPush s, String cuerpo, ClavePush c) {
        try {
            URI destino = URI.create(s.getEndpoint());
            HttpRequest pedido = HttpRequest.newBuilder(destino)
                    .timeout(Duration.ofSeconds(15))
                    .header("TTL", "86400")           // si el celular está apagado, lo guardan 1 día
                    .header("Urgency", "high")        // suena aunque el celular esté en reposo
                    .header("Content-Encoding", "aes128gcm")
                    .header("Content-Type", "application/octet-stream")
                    .header("Authorization", CifradoPush.autorizacion(destino.getScheme() + "://" + destino.getHost(), contacto,
                            Instant.now().plus(Duration.ofHours(12)).getEpochSecond(), c.getPublica(), c.getPrivada()))
                    .POST(HttpRequest.BodyPublishers.ofByteArray(CifradoPush.cifrar(cuerpo, s.getP256dh(), s.getAuth())))
                    .build();
            int estado = http.send(pedido, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (estado == 404 || estado == 410) {
                // Desinstaló la app o quitó el permiso: ese equipo ya no existe
                sR.deleteById(s.getIdSuscripcion());
                log.info("Se retiró un equipo sin avisos de la usuaria {}", s.getUsuario().getId());
            } else if (estado >= 300) {
                log.warn("El servicio de avisos respondió {} para la suscripción {}", estado, s.getIdSuscripcion());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            log.warn("No se pudo entregar un aviso a la suscripción {}: {}", s.getIdSuscripcion(), ex.getMessage());
        }
    }

    // Solo se envía a los servicios de los navegadores: así nadie usa RedBeca para llamar a otra dirección
    static boolean esServicioConocido(String endpoint) {
        try {
            URI u = URI.create(endpoint);
            if (!"https".equalsIgnoreCase(u.getScheme()) || u.getHost() == null || u.getUserInfo() != null || u.getPort() != -1) {
                return false;
            }
            String h = u.getHost().toLowerCase(Locale.ROOT);
            return h.equals("fcm.googleapis.com") || h.endsWith(".push.services.mozilla.com")
                    || h.endsWith(".push.apple.com") || h.endsWith(".notify.windows.com");
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
