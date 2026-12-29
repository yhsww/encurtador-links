package yhsww.encurtador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import yhsww.encurtador.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
