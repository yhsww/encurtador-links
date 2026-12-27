package yhsww.encurtador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import yhsww.encurtador.model.Link;

public interface LinkJpaRepository extends JpaRepository<Link, String> {//permite a comunicação entre a aplicação e o banco; tradutor

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO link (codigo, url_original) VALUES (:codigo, :url) "
            + "ON CONFLICT (codigo) DO NOTHING", nativeQuery = true)

    int inserirSeNovo(@Param("codigo") String codigo, @Param("url") String url);
}