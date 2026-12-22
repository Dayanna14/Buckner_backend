package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Role;

import java.util.List;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {
    // Roles de una usuaria
    public List<Role> findByUser_Id(Long userId);

    // Todas las que tienen un rol (por ejemplo, las DELEGADA)
    public List<Role> findByRol(String rol);

    public boolean existsByUser_IdAndRol(Long userId, String rol);

    // Verifica si ya existe alguna usuaria activa con el rol especificado (ej. DELEGADA)
    public boolean existsByRolAndUser_EnabledTrue(String rol);

    // Cuenta cuántas usuarias activas tienen un rol específico
    public long countByRolAndUser_EnabledTrue(String rol);
}
