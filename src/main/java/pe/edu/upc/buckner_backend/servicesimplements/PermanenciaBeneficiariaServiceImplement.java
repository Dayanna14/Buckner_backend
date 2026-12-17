package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PermanenciaBeneficiaria;
import pe.edu.upc.buckner_backend.repositories.IPermanenciaBeneficiariaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPermanenciaBeneficiariaService;

import java.util.List;
import java.util.Optional;

@Service
public class PermanenciaBeneficiariaServiceImplement implements IPermanenciaBeneficiariaService {

    private final IPermanenciaBeneficiariaRepository rR;

    public PermanenciaBeneficiariaServiceImplement(IPermanenciaBeneficiariaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(PermanenciaBeneficiaria permanenciaBeneficiaria) {
        rR.save(permanenciaBeneficiaria);
    }

    @Override
    public List<PermanenciaBeneficiaria> list() {
        return rR.findAll();
    }

    @Override
    public void update(PermanenciaBeneficiaria permanenciaBeneficiaria) {
        rR.save(permanenciaBeneficiaria);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<PermanenciaBeneficiaria> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<PermanenciaBeneficiaria> listarPorUsuario(Long idUsuario) {
        return rR.findByUsuario_IdOrderByFechaIngresoDesc(idUsuario);
    }
}
