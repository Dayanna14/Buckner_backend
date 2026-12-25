package pe.edu.upc.buckner_backend.automatizaciones;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Sin menú no hay lista de compras: se recuerda a quien le toca
class MenuPendienteTest {
    private final IPushService pushS = mock(IPushService.class);
    private final IUsersService uS = mock(IUsersService.class);
    private final IMenuSemanalService msS = mock(IMenuSemanalService.class);
    private final RecordatoriosCelular r = new RecordatoriosCelular(null, pushS, null, null, null, null, null, uS, null, msS);
    private final Users delegada = new Users(), rocio = new Users();
    private final LocalDate jueves = LocalDate.of(2026, 12, 24);

    private void menu(String estado) {
        MenuSemanal m = new MenuSemanal();
        m.setFechaInicio(LocalDate.of(2026, 12, 28));
        m.setFechaFin(LocalDate.of(2027, 1, 3));
        m.setEstado(estado);
        when(msS.list()).thenReturn(List.of(m));
    }

    @Test
    @DisplayName("Falta el menú: a la delegada; por aprobar: a la administración; listo: a nadie")
    void aQuien() {
        delegada.setId(1L);
        rocio.setId(2L);
        when(uS.buscarPorRolYEstado("DELEGADA", true)).thenReturn(List.of(delegada));
        when(uS.buscarPorRolYEstado("ADMIN", true)).thenReturn(List.of(rocio));
        r.recordarMenu(jueves);
        menu("BORRADOR");
        r.recordarMenu(jueves);
        verify(pushS, times(2)).enviar(eq(delegada), eq("Falta el menú"), any(), eq("/cocina/armar"), any());
        menu("PROPUESTO");
        r.recordarMenu(jueves);
        verify(pushS).enviar(eq(rocio), eq("Menú por aprobar"), any(), eq("/cocina/aprobar"), any());
        menu("PUBLICADO");
        r.recordarMenu(jueves);
        verifyNoMoreInteractions(pushS);
    }
}
