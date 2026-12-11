package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IComprobanteRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;

import java.time.LocalDate;
import java.util.List;

@Service
public class ComprobanteServiceImplement implements IComprobanteService {
    private final IComprobanteRepository repo;

    public ComprobanteServiceImplement(IComprobanteRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Comprobante> list() {
        return repo.findAll();
    }

    @Override
    public Comprobante listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado: " + id));
    }

    @Override
    public Comprobante insert(Comprobante comprobante) {
        return repo.save(comprobante);
    }

    @Override
    public Comprobante update(Comprobante comprobante) {
        listId(comprobante.getIdComprobante());
        return repo.save(comprobante);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public boolean existeFactura(String serie, String numero) {
        return repo.existsBySerieAndNumero(serie, numero);
    }

    @Override
    public List<Comprobante> vueltosPorRecibir() {
        return repo.findByVueltoRecibidoFalse();
    }

    @Override
    public List< Object[]> gastoPorMes(LocalDate inicio, LocalDate fin) {
        return repo.gastoPorMes(inicio, fin);
    }
}
