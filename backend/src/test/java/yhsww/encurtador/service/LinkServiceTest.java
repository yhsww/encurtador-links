package yhsww.encurtador.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import yhsww.encurtador.model.Click;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.repository.ClickRepository;
import yhsww.encurtador.repository.LinkRepository;

@ExtendWith(MockitoExtension.class)
public class LinkServiceTest {

    //ciclo básico de testes: preparar -> executar -> conferir

    @Mock
    RegistroDeCliques registro;

    @Mock
    LinkRepository repository;

    @Mock
    ClickRepository clickRepository;

    @InjectMocks
    LinkService service;

    @Test
    void deveRegistrarClickQuandoLinkExiste() {

        when(repository.buscarPorCodigo("abc123")).thenReturn(Optional.of(new Link("abc123", "https://example.com")));

        service.acessar("abc123");

        verify(registro).registrar("abc123");
    }

    @Test
    void deveContarCliquesDoProprioLink() {

        when(repository.pertence("abc123", 1L)).thenReturn(true);

        when(clickRepository.countByCodigo("abc123")).thenReturn(3L);

        assertThat(service.contarCliques("abc123", 1L)).contains(3L);
    }

    @Test
    void naoDeveContarCliquesDeLinkDeOutraPessoa() {

        when(repository.pertence("abc", 1L)).thenReturn(false);

        assertThat(service.contarCliques("abc", 1L)).isEmpty();

        verifyNoInteractions(clickRepository);
    }

    @Test
    void naoDeveRegistrarClickQuandoLinkNaoExiste() {

        when(repository.buscarPorCodigo("nada")).thenReturn(Optional.empty());

        service.acessar("nada");

        verify(clickRepository, never()).save(any(Click.class));
    }

    @Test
    void deveGerarCodigoDeSeisCaracteres() {

        when(repository.salvar(any())).thenReturn(true);

        Link link = service.encurtar("https://example.com", 1L);
        assertThat(link.getCodigo()).hasSize(6);

        assertThat(link.getUrlOriginal()).isEqualTo("https://example.com");
        assertThat(link.getUsuarioId()).isEqualTo(1L);
    }

    @Test
    void deveTentarDeNovoQuandoCodigoJaExiste() {

        when(repository.salvar(any())).thenReturn(false, true);

        service.encurtar("https://example.com", 1L);

        verify(repository, times(2)).salvar(any()); //2 tentativas -> 1ª = false -> loop até dar true (2ª)

    }

    @Test
    void deveDevolverVazioQuandoCodigoNaoExiste() {

        when(repository.buscarPorCodigo("xyz")).thenReturn(Optional.empty());

        Optional<Link> resultado = service.acessar("xyz");

        assertThat(resultado).isEmpty();

    }

    @Test
    void deveDevolverLinkQuandoCodigoExiste() {

        Link link = new Link("abc123", "https://example.com");
        when(repository.buscarPorCodigo("abc123")).thenReturn(Optional.of(link));

        assertThat(service.acessar("abc123")).contains(link);

    }



}
