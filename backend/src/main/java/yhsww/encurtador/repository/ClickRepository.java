package yhsww.encurtador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import yhsww.encurtador.model.Click;

public interface ClickRepository extends JpaRepository<Click, Long> {

    long countByCodigo(String codigo);
}
