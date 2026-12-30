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
import yhsww.encurtador.model.Usuario;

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

    @Autowired
    UsuarioRepository usuarios;

    private Long criarUsuario(String email) {
        return usuarios.save(new Usuario(email, "hash")).getId();
    }

    @Test
    void naoDeveEditarNemExcluirLinkDeOutraPessoa() {
        Long dono = criarUsuario("dono@example.com");
        Long outra = criarUsuario("outro@example.com");

        repository.salvar(new Link("alheio1", "https://a.com", dono));

        assertThat(repository.atualizar("alheio1", "https://b.com", outra)).isFalse();
        assertThat(repository.excluir("alheio1", outra)).isFalse();
        assertThat(repository.buscarPorCodigo("alheio1"))
                .get()
                .extracting(Link::getUrlOriginal)
                .isEqualTo("https://a.com");
    }

    @Test
    void deveListarApenasOsLinksDoDono() {
        Long dono = criarUsuario("dono-lista@example.com");
        Long outra = criarUsuario("outra-lista@example.com");
        repository.salvar(new Link("meu0001", "https://a.com", dono));
        repository.salvar(new Link("alheio2", "https://b.com", outra));

        assertThat(repository.listarDoUsuario(dono))
                .extracting(Link::getCodigo)
                .containsExactly("meu0001");
    }

    @Test
    void deveDevolverUrlNovaDepoisDeEditar() {
        Long dono = criarUsuario("dono-edita@example.com");
        repository.salvar(new Link("edita01", "https://a.com", dono));
        repository.buscarPorCodigo("edita01"); //guarda no cache

        assertThat(repository.atualizar("edita01", "https://b.com", dono)).isTrue();

        assertThat(repository.buscarPorCodigo("edita01"))
                .get()
                .extracting(Link::getUrlOriginal)
                .isEqualTo("https://b.com");
    }

    @Test
    void deveExcluirLinkQueJaTemClique() {
        Long dono = criarUsuario("dono-apaga@example.com");
        repository.salvar(new Link("apaga01", "https://example.com", dono));
        clickRepository.save(new Click("apaga01"));

        boolean apagado = repository.excluir("apaga01", dono);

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
