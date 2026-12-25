package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Proveedor;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.IProveedorRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProveedorService;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorServiceImplement implements IProveedorService {
    private static final int[] PESOS = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private final IProveedorRepository pR;

    public ProveedorServiceImplement(IProveedorRepository pR) {
        this.pR = pR;
    }

    @Override
    public void insert(Proveedor proveedor) {
        pR.save(proveedor);
    }

    @Override
    public List<Proveedor> list() {
        return pR.findAll();
    }

    @Override
    public void update(Proveedor proveedor) {
        pR.save(proveedor);
    }

    @Override
    public Optional<Proveedor> listId(Long id) {
        return pR.findById(id);
    }

    @Override
    public Optional<Proveedor> buscarPorRuc(String ruc) {
        return pR.findByRuc(ruc);
    }

    @Override
    public Proveedor obtenerOCrear(String ruc, String razonSocial) {
        if (!rucValido(ruc)) {
            throw new BusinessException("El RUC " + ruc + " no es válido. Revísalo en el comprobante.");
        }
        String nombre = razonSocial == null || razonSocial.isBlank() ? null : razonSocial.trim();
        Proveedor p = pR.findByRuc(ruc).orElse(null);
        if (p == null) {
            p = new Proveedor();
            p.setRuc(ruc);
            p.setRazonSocial(nombre);
            return pR.save(p);
        }
        if (p.getRazonSocial() == null && nombre != null) {
            p.setRazonSocial(nombre);
            return pR.save(p);
        }
        return p;
    }

    // El último número del RUC se calcula con los otros diez (módulo 11): así se detecta uno mal leído
    public static boolean rucValido(String ruc) {
        if (ruc == null || !ruc.matches("^(10|15|16|17|20)[0-9]{9}$")) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += (ruc.charAt(i) - '0') * PESOS[i];
        }
        return (11 - suma % 11) % 10 == ruc.charAt(10) - '0';
    }
}
