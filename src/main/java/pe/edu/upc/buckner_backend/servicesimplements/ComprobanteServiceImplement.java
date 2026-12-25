package pe.edu.upc.buckner_backend.servicesimplements;

import java.math.BigDecimal;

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

    @Override
    public List<Object[]> gastoPorMesYTipo(LocalDate inicio, LocalDate fin) {
        return cR.gastoPorMesYTipo(inicio, fin);
    }

    @Override
    public boolean existeDocumento(Long idProveedor, String tipo, String serie, String numero, Long idExcluido) {
        return cR.existeDocumento(idProveedor, tipo, serie, numero, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public BigDecimal sumarPorLista(Long idLista) {
        return cR.sumarPorLista(idLista);
    }

    @Override
    public boolean existenSinConfirmar(Long idLista) {
        return cR.existsByListaCompra_IdListaAndConfirmadoPorIsNull(idLista);
    }

    @Override
    public Optional<Comprobante> buscarDocumento(String ruc, String tipo, String serie, String numero) {
        return cR.buscarDocumento(ruc, tipo, serie, numero);
    }

    @Override
    public List<Comprobante> ultimosDe(Long idUsuario) {
        return cR.findTop20ByUsuario_IdOrderByFechaDescIdComprobanteDesc(idUsuario);
    }

    @Override
    public String siguienteRecibo() {
        Long ultimo = cR.ultimoRecibo();
        return ultimo == null ? "" : String.format("%06d", ultimo + 1);
    }

    @Override
    public List<Object[]> recibosRegistrados() {
        return cR.recibosRegistrados();
    }
}
