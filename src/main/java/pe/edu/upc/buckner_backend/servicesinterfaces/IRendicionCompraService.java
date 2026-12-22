package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;

import java.util.List;
import java.util.Optional;

public interface IRendicionCompraService {
    public void insert(RendicionCompra rendicionCompra);
    public List<RendicionCompra> list();
    public void update(RendicionCompra rendicionCompra);
    public void delete(Long id);
    public Optional<RendicionCompra> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<RendicionCompra> listarPorEstado(String estado);

    public boolean existePorLista(Long idLista);

    public List<Object[]> listarPendientesODiferencias();
}
