package yhsww.encurtador.repository;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import yhsww.encurtador.model.Click;
import yhsww.encurtador.model.Link;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatReflectiveOperationException;

import org.springframework.context.annotation.Import;
import yhsww.encurtador.TestcontainersConfig;

@SpringBootTest
@Transactional
@Import(TestcontainersConfig.class)
public class LinkRepositoryPostgresTest {

    @Autowired
    LinkRepository repository;

    @Autowired
    StringRedisTemplate redis;

    @Autowired
    ClickRepository clickRepository;

    @Test
    void deveDevolverUrlNovaDepoisDeEditar() {
        repository.salvar(new Link("edita01", "https://a.com"));
        repository.buscarPorCodigo("edita01"); //guarda no cache

        assertThat(repository.atualizar("edita01", "https://b.com")).isTrue();

        assertThat(repository.buscarPorCodigo("edita01"))
                .get()
                .extracting(Link::getUrlOriginal)
                .isEqualTo("https://b.com");
    }

    @Test
    void deveExcluirLinkQueJaTemClique() {

        repository.salvar(new Link("apaga01", "https://example.com"));
        clickRepository.save(new Click("apaga01"));

        boolean apagado = repository.excluir("apaga01");

        assertThat(apagado).isTrue();
        assertThat(repository.buscarPorCodigo("apaga01")).isEmpty();
        assertThat(clickRepository.countByCodigo("apaga01")).isZero();

    }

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

    @Test
    void deveGuardarNoRedisDepoisDaPrimeiraBusca() {

        repository.salvar(new Link("cache01", "https://example.com"));

        assertThat(redis.hasKey("link:cache01")).isFalse();

        repository.buscarPorCodigo("cache01");

        assertThat(redis.opsForValue().get("link:cache01"))
                .isEqualTo("https://example.com");

    }



}
