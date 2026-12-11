package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Users;


import java.util.Optional;

@Repository
public interface IUsersRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String username);
}
