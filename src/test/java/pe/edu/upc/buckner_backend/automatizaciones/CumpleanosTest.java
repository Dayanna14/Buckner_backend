package pe.edu.upc.buckner_backend.automatizaciones;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPushService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CumpleanosTest {

    @Test
    @DisplayName("Reconoce el día, y el 29 de febrero se celebra el 28 si el año no es bisiesto")
    void reconoceElDia() {
        assertTrue(RecordatoriosCelular.cumpleHoy("12-24", LocalDate.of(2026, 12, 24)));
        assertFalse(RecordatoriosCelular.cumpleHoy("12-24", LocalDate.of(2026, 12, 25)));
        assertFalse(RecordatoriosCelular.cumpleHoy(null, LocalDate.of(2026, 12, 24)));
        assertTrue(RecordatoriosCelular.cumpleHoy("02-29", LocalDate.of(2027, 2, 28)));
        assertFalse(RecordatoriosCelular.cumpleHoy("02-29", LocalDate.of(2028, 2, 28)));
    }

    @Test
    @DisplayName("Saluda a la cumpleañera y avisa a las demás")
    void saluda() {
        IPushService pushS = mock(IPushService.class);
        IUsersService uS = mock(IUsersService.class);
        Users luna = usuaria(1L, "Luna", "12-24");
        Users sofia = usuaria(2L, "Sofía", null);
        when(uS.listarActivas()).thenReturn(List.of(luna, sofia));
        new RecordatoriosCelular(null, pushS, null, null, null, null, null, uS, null, null).saludarCumpleanos(LocalDate.of(2026, 12, 24));
        verify(pushS).enviar(eq(luna), startsWith("¡Feliz cumpleaños, Luna!"), anyString(), anyString(), anyString());
        verify(pushS).enviar(eq(sofia), startsWith("Hoy cumple años Luna"), anyString(), anyString(), anyString());
        verifyNoMoreInteractions(pushS);
    }

    private Users usuaria(Long id, String apodo, String cumple) {
        Users u = new Users();
        u.setId(id);
        u.setApodo(apodo);
        u.setCumpleanos(cumple);
        return u;
    }
}
