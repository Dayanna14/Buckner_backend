package pe.edu.upc.buckner_backend.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Un campo nuevo en una entidad puede confundir a ModelMapper en otra pantalla (error 500 al registrar).
// Aquí se prueba cada pareja DTO ↔ entidad con las mismas reglas de la app.
class ModelMapperReglasTest {
    private static final String BASE = "pe.edu.upc.buckner_backend.";

    // Estas no pasan por ModelMapper: el servicio arma el objeto
    private static final List<String> SIN_USO = List.of("CompraProducto", "RespuestaPendienteDTO");

    @Test
    @DisplayName("Todas las parejas DTO y entidad se pueden convertir, de ida y de vuelta")
    void parejas() throws Exception {
        List<String> fallas = new ArrayList<>();
        int parejas = 0;
        for (File f : new File("src/main/java/pe/edu/upc/buckner_backend/dtos").listFiles()) {
            String dto = f.getName().replace(".java", "");
            String entidad = dto.replaceFirst("DTO$", "");
            if (!new File("src/main/java/pe/edu/upc/buckner_backend/entities/" + entidad + ".java").exists()) {
                continue;
            }
            Class<?> d = Class.forName(BASE + "dtos." + dto), e = Class.forName(BASE + "entities." + entidad);
            parejas++;
            for (Class<?>[] par : new Class<?>[][]{{d, e}, {e, d}}) {
                if (SIN_USO.contains(par[0].getSimpleName())) {
                    continue;
                }
                try {
                    mapper().map(par[0].getDeclaredConstructor().newInstance(), par[1]);
                } catch (Exception x) {
                    fallas.add(par[0].getSimpleName() + " → " + par[1].getSimpleName() + ": " + x.getMessage().lines().filter(l -> l.startsWith("1)")).findFirst().orElse(x.toString()));
                }
            }
        }
        assertTrue(parejas > 30, "parejas revisadas: " + parejas);
        assertEquals(List.of(), fallas);
    }

    private ModelMapper mapper() {
        ModelMapper m = new ModelMapper();
        new ModelMapperReglas(m);
        return m;
    }
}
