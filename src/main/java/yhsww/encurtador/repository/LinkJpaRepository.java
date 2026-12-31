package yhsww.encurtador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import yhsww.encurtador.model.Link;

import java.util.List;

public interface LinkJpaRepository extends JpaRepository<Link, String> {//permite a comunicação entre a aplicação e o banco; tradutor

    @Modifying //sinaliza que altera a tabela
    @Transactional //grava tudo de uma vez ou não grava nada
    @Query(value = "INSERT INTO link (codigo, url_original, usuario_id) VALUES (:codigo, :url, :usuario_id) " //sql puro
            + "ON CONFLICT (codigo) DO NOTHING", nativeQuery = true)
    int inserirSeNovo(@Param("codigo") String codigo, @Param("url") String url, @Param("usuario_id") Long usuarioId); //1 == salvou novo, 0 == já existia

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM link WHERE codigo = :codigo AND usuario_id = :usuarioId", nativeQuery = true)
    int apagar(@Param("codigo") String codigo, @Param("usuarioId") Long usuarioId); // 1 == apagou, 0 == não existia

    @Modifying(clearAutomatically = true) //ignora as cópias antigas
    @Transactional
    @Query(value = "UPDATE link SET url_original = :url WHERE codigo = :codigo AND usuario_id = :usuarioId", nativeQuery = true)
    int atualizarUrl(@Param("codigo") String codigo, @Param("url") String url, @Param("usuarioId") Long usuarioId);

    boolean existsByCodigoAndUsuarioId(String codigo, Long usuarioId);

    @Query(value = "SELECT * FROM link WHERE usuario_id = :usuarioId ORDER BY criado_em DESC LIMIT 100", nativeQuery = true)
    List<Link> listarDoUsuario(@Param("usuarioId") Long usuarioId);


}