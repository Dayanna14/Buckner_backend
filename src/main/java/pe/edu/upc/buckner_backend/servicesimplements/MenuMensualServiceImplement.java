package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MenuMensual;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IMenuMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuMensualService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MenuMensualServiceImplement implements IMenuMensualService {
    private final IMenuMensualRepository mmR;

    public MenuMensualServiceImplement(IMenuMensualRepository mmR) {
        this.mmR = mmR;
    }

    @Override
    public void insert(MenuMensual menu) {
        mmR.save(menu);
    }

    @Override
    public List<MenuMensual> list() {
        return mmR.findAll();
    }

    @Override
    public void delete(Long id) {
        mmR.deleteById(id);
    }

    @Override
    public Optional<MenuMensual> listId(Long id) {
        return mmR.findById(id);
    }

    @Override
    public void update(MenuMensual menu) {
        mmR.save(menu);
    }

    @Override
    public List<MenuMensual> obtenerPorMes(String mes) {
        return mmR.findByMesIgnoreCase(mes);
    }
}

