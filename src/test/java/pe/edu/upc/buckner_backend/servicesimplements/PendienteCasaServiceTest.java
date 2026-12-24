package pe.edu.upc.buckner_backend.servicesimplements;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Nadie puede ignorar un pendiente: se insiste hasta que responda
class PendienteCasaServiceTest {

    private final IPendienteCasaRepository pR = mock(IPendienteCasaRepository.class);
    private final IRespuestaPendienteRepository rR = mock(IRespuestaPendienteRepository.class);
    private final IUsersService uS = mock(IUsersService.class);
    private final INotificacionService nS = mock(INotificacionService.class);
    private final IPushService push = mock(IPushService.class);
    private final PendienteCasaServiceImplement s = new PendienteCasaServiceImplement(pR, rR, uS, nS, push);
    private final List<RespuestaPendiente> filas = new ArrayList<>();
    private final Users ana = u(1L, "Ana"), eva = u(2L, "Eva"), mila = u(3L, "Mila"), rocio = u(9L, "Rocío");

    @BeforeEach
    void preparar() {
        when(uS.listarBeneficiariasActivas()).thenReturn(List.of(ana, eva, mila));
        when(uS.buscarPorRolYEstado("ADMIN", true)).thenReturn(List.of(rocio));
        when(rR.save(any())).thenAnswer(i -> { if (!filas.contains(i.getArgument(0))) filas.add(i.getArgument(0)); return i.getArgument(0); });
        when(rR.findByPendiente_IdPendienteOrderByUsuario_Apodo(any())).thenAnswer(i -> List.copyOf(filas));
        when(rR.findByPendiente_IdPendienteAndUsuario_Id(any(), any())).thenAnswer(i -> filas.stream().filter(r -> r.getUsuario().getId().equals(i.getArgument(1))).findFirst());
    }

    @Test
    @DisplayName("Se pregunta a todas menos a quien reportó, y se insiste cada hora solo a quien falta")
    void insiste() {
        PendienteCasa p = platos();
        verify(push, never()).enviar(eq(ana), any(), any(), any(), any());
        s.responder(p, eva, "NO_ES_MIO");
        clearInvocations(push);
        LocalDateTime t = p.getFecha();
        assertEquals(0, s.recordar(t.plusMinutes(30)));
        assertEquals(1, s.recordar(t.plusMinutes(65)));
        verify(push).enviar(eq(mila), any(), startsWith("Falta tu respuesta"), any(), any());
        verify(push, never()).enviar(eq(eva), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Al decir «es mío» se deja en paz a las demás y se le recuerda a ella hasta que lo resuelva")
    void esMio() {
        PendienteCasa p = platos();
        s.responder(p, mila, "ES_MIO");
        assertEquals(mila, p.getResponsable());
        verify(nS).notificar(eq(ana), eq("PENDIENTE"), contains("Mila dijo que es suyo"), any());
        clearInvocations(push);
        s.recordar(p.getUltimoAviso().plusMinutes(125));
        verify(push).enviar(eq(mila), eq("Te falta resolver esto"), any(), any(), any());
        verify(push, never()).enviar(eq(eva), any(), any(), any(), any());
        s.resolver(p, mila);
        assertEquals("RESUELTO", p.getEstado());
    }

    @Test
    @DisplayName("Si todas dicen que no es suyo, se entera la administración una sola vez")
    void nadieReconoce() {
        PendienteCasa p = platos();
        s.responder(p, eva, "NO_ES_MIO");
        verify(nS, never()).notificar(eq(rocio), any(), any(), any());
        s.responder(p, mila, "NO_ES_MIO");
        s.recordar(p.getFecha().plusDays(2));
        verify(nS, times(1)).notificar(eq(rocio), eq("PENDIENTE"), contains("no es suyo"), any());
    }

    @Test
    @DisplayName("Al día sin resolver, la administración sabe quién no respondió")
    void unDia() {
        PendienteCasa p = platos();
        s.responder(p, eva, "NO_ES_MIO");
        s.recordar(p.getFecha().plusHours(25));
        verify(nS).notificar(eq(rocio), eq("PENDIENTE"), contains("No respondieron: Mila"), any());
    }

    @Test
    @DisplayName("Si iba dirigido a una y dice que no es suyo, se pregunta al resto")
    void dirigido() {
        PendienteCasa p = nuevo("PLATOS_SUCIOS");
        p.setResponsable(eva);
        s.insert(p);
        assertEquals(1, filas.size());
        s.responder(p, eva, "NO_ES_MIO");
        assertNull(p.getResponsable());
        assertEquals(2, filas.size());
        verify(push).enviar(eq(mila), any(), any(), any(), any());
    }

    @Test
    @DisplayName("«No tocar» vence a los 2 días y solo acepta «entendido»")
    void noTocar() {
        PendienteCasa p = nuevo("NO_TOCAR");
        s.insert(p);
        when(pR.findByEstadoOrderByFechaDesc("ABIERTO")).thenReturn(List.of(p));
        assertThrows(BusinessException.class, () -> s.responder(p, eva, "ES_MIO"));
        s.responder(p, eva, "ENTERADA");
        s.recordar(p.getFecha().plusDays(2).plusMinutes(1));
        assertEquals("RESUELTO", p.getEstado());
        verify(nS).notificar(eq(ana), any(), contains("2 días"), any());
    }

    @Test
    @DisplayName("Solo se aceptan los servicios de avisos de los navegadores")
    void destinos() {
        assertTrue(PushServiceImplement.esServicioConocido("https://fcm.googleapis.com/fcm/send/abc"));
        assertTrue(PushServiceImplement.esServicioConocido("https://web.push.apple.com/abc"));
        for (String malo : List.of("http://fcm.googleapis.com/x", "https://localhost/x", "https://fcm.googleapis.com.otro.com/x", "https://a@fcm.googleapis.com/x", "https://fcm.googleapis.com:8080/x", "hola mundo")) {
            assertFalse(PushServiceImplement.esServicioConocido(malo), malo);
        }
    }

    private PendienteCasa platos() {
        PendienteCasa p = nuevo("PLATOS_SUCIOS");
        s.insert(p);
        when(pR.findByEstadoOrderByFechaDesc("ABIERTO")).thenReturn(List.of(p));
        return p;
    }

    private PendienteCasa nuevo(String tipo) {
        PendienteCasa p = new PendienteCasa();
        p.setIdPendiente(5L);
        p.setTipo(tipo);
        p.setLugar("Cocina");
        p.setMensaje("la olla grande");
        p.setReportadoPor(ana);
        return p;
    }

    private static Users u(Long id, String apodo) {
        Users u = new Users();
        u.setId(id);
        u.setApodo(apodo);
        u.setEnabled(true);
        return u;
    }
}
