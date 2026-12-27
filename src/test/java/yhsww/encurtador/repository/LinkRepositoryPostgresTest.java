package yhsww.encurtador.repository;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.repository.LinkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.context.annotation.Import;
import yhsww.encurtador.TestcontainersConfig;

@SpringBootTest
@Transactional
@Import(TestcontainersConfig.class)
public class LinkRepositoryPostgresTest {

    @Autowired
    LinkRepository repository;
    @Test
    void deveSalvarEBuscarUmLink() {

        repository.salvar(new Link("teste01", "https://example.com"));

        assertThat(repository.buscarPorCodigo("teste01"))
                .get()
                .extracting(Link::getUrlOriginal)
                .isEqualTo("https://example.com");
    }

    @Test
    void naoDeveSobrescreverCodigoRepetido() {

        boolean primeiro = repository.salvar(new Link("teste02", "https://a.com"));
        boolean segundo = repository.salvar(new Link("teste02", "https://b.com"));

        assertThat(primeiro).isTrue();
        assertThat(segundo).isFalse();

    }

}
