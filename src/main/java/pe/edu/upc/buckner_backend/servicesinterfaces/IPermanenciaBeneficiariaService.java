package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PermanenciaBeneficiaria;

import java.util.List;
import java.util.Optional;

public interface IPermanenciaBeneficiariaService {
    public void insert(PermanenciaBeneficiaria permanenciaBeneficiaria);
    public List<PermanenciaBeneficiaria> list();
    public void update(PermanenciaBeneficiaria permanenciaBeneficiaria);
    public void delete(Long id);
    public Optional<PermanenciaBeneficiaria> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<PermanenciaBeneficiaria> listarPorUsuario(Long idUsuario);
}
