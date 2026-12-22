package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.repositories.IGrupoLimpiezaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;

import java.util.List;
import java.util.Optional;

@Service
public class GrupoLimpiezaServiceImplement implements IGrupoLimpiezaService {

    private final IGrupoLimpiezaRepository glR;

    public GrupoLimpiezaServiceImplement(IGrupoLimpiezaRepository glR) {
        this.glR = glR;
    }

    @Override
    public void insert(GrupoLimpieza grupoLimpieza) {
        glR.save(grupoLimpieza);
    }

    @Override
    public List<GrupoLimpieza> list() {
        return glR.findAll();
    }

    @Override
    public void update(GrupoLimpieza grupoLimpieza) {
        glR.save(grupoLimpieza);
    }

    @Override
    public void delete(Long id) {
        glR.deleteById(id);
    }

    @Override
    public Optional<GrupoLimpieza> listId(Long id) {
        return glR.findById(id);
    }

    @Override
    public List<GrupoLimpieza> listarVigentes() {
        return glR.findByFechaFinIsNullOrderByNombreAsc();
    }

    @Override
    public List<GrupoLimpieza> vigentesEn(LocalDate fecha) {
        return glR.vigentesEn(fecha);
    }
}
