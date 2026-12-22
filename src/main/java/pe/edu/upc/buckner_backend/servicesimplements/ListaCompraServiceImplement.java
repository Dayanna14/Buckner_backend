package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IListaCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

import java.util.List;
import java.util.Optional;

@Service
public class ListaCompraServiceImplement implements IListaCompraService {
    private final IListaCompraRepository lcR;

    public ListaCompraServiceImplement(IListaCompraRepository lcR) {
        this.lcR = lcR;
    }

    @Override
    public void insert(ListaCompra lc) {
        lcR.save(lc);
    }

    @Override
    public List<ListaCompra> list() {
        return lcR.findAll();
    }

    @Override
    public void delete(Long id) {
        lcR.deleteById(id);
    }

    @Override
    public Optional<ListaCompra> listId(Long id) {
        return lcR.findById(id);
    }

    @Override
    public void update(ListaCompra lc) {
        lcR.save(lc);
    }

    @Override
    public List<ListaCompra> listarPorEstado(Boolean cerrada) {
        return lcR.findByCerrada(cerrada);
    }

    @Override
    public List<Object[]> calcularCompra(Long idMenu, int personas) {
        return lcR.calcularCompra(idMenu, personas);
    }

    @Override
    public List<ListaCompra> buscar(LocalDate inicio, LocalDate fin, Long idUsuario, Boolean cerrada) {
        return lcR.buscar(inicio, fin, idUsuario, cerrada);
    }
}
