package pe.edu.upc.buckner_backend.servicesimplements;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.entities.Proveedor;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.IProveedorRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// La tienda se reconoce por su RUC y su nombre se escribe una sola vez
class ProveedorServiceTest {
    private final IProveedorRepository pR = mock(IProveedorRepository.class);
    private final ProveedorServiceImplement pS = new ProveedorServiceImplement(pR);

    @Test
    @DisplayName("Reconoce un RUC bien escrito y detecta un número mal leído")
    void rucValido() {
        assertTrue(ProveedorServiceImplement.rucValido("20608300393"));
        assertTrue(ProveedorServiceImplement.rucValido("20513860511"));
        assertTrue(ProveedorServiceImplement.rucValido("20612177032"));
        assertFalse(ProveedorServiceImplement.rucValido("20608710393"));
        assertFalse(ProveedorServiceImplement.rucValido("2060830039"));
        assertFalse(ProveedorServiceImplement.rucValido("30608300393"));
        assertFalse(ProveedorServiceImplement.rucValido(null));
    }

    @Test
    @DisplayName("Una tienda nueva se guarda; una conocida conserva su nombre")
    void obtenerOCrear() {
        when(pR.findByRuc("20608300393")).thenReturn(Optional.empty());
        when(pR.save(any())).thenAnswer(i -> i.getArgument(0));
        Proveedor nueva = pS.obtenerOCrear("20608300393", " Plaza Vea ");
        assertEquals("Plaza Vea", nueva.getRazonSocial());

        when(pR.findByRuc("20608300393")).thenReturn(Optional.of(nueva));
        assertEquals("Plaza Vea", pS.obtenerOCrear("20608300393", "Otro nombre").getRazonSocial());
        verify(pR, times(1)).save(any());
    }

    @Test
    @DisplayName("Con un RUC inválido no se crea la tienda")
    void rucInvalido() {
        assertThrows(BusinessException.class, () -> pS.obtenerOCrear("20608710393", "Plaza Vea"));
        verify(pR, never()).save(any());
    }
}
