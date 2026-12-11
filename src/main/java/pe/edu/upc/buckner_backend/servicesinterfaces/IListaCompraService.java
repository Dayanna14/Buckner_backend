package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ListaCompra;

import java.util.List;

public interface IListaCompraService {
    // CRUD
    List<ListaCompra> list();
    ListaCompra listId(int id);
    ListaCompra insert(ListaCompra listaCompra);
    ListaCompra update(ListaCompra listaCompra);
    void delete(int id);

    // Consultas propias
    List<ListaCompra> listarPorTipo(String tipo);

}
