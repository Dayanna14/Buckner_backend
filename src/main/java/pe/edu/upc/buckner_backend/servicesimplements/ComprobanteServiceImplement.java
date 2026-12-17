package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IComprobanteRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ComprobanteServiceImplement implements IComprobanteService {
    private final IComprobanteRepository cR;

    public ComprobanteServiceImplement(IComprobanteRepository cR) {
        this.cR = cR;
    }

    @Override
    public void insert(Comprobante c) {
        cR.save(c);
    }

    @Override
    public List<Comprobante> list() {
        return cR.findAll();
    }

    @Override
    public void delete(Long id) {
        cR.deleteById(id);
    }

    @Override
    public Optional<Comprobante> listId(Long id) {
        return cR.findById(id);
    }

    @Override
    public void update(Comprobante c) {
        cR.save(c);
    }

    @Override
    public List<Comprobante> listarPorLista(Long idLista) {
        return cR.findByListaCompra_IdLista(idLista);
    }
}
