package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.ListaCompra;

import java.util.List;
import java.util.Optional;

public interface IListaCompraService {
    // CRUD
    public void insert(ListaCompra lc);
    public List<ListaCompra> list();
    public void delete(Long id);
    public Optional<ListaCompra> listId(Long id);
    public void update(ListaCompra lc);
    public List<ListaCompra> listarPorEstado(Boolean cerrada);

    public List<Object[]> calcularCompra(Long idMenu, int personas);

    public List<ListaCompra> buscar(LocalDate inicio, LocalDate fin, Long idUsuario, Boolean cerrada);
}
