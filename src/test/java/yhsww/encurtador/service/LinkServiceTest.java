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
import yhsww.encurtador.model.Link;
import yhsww.encurtador.repository.LinkRepository;

@ExtendWith(MockitoExtension.class)
public class LinkServiceTest {

    //ciclo básico de testes: preparar -> executar -> conferir

    @Mock
    LinkRepository repository;

    @InjectMocks
    LinkService service;

    @Test
    void deveGerarCodigoDeSeisCaracteres() {

        when(repository.salvar(any())).thenReturn(true);

        Link link = service.encurtar("https://example.com");
        assertThat(link.getCodigo()).hasSize(6);

        assertThat(link.getUrlOriginal()).isEqualTo("https://example.com");
    }

    @Test
    void deveTentarDeNovoQuandoCodigoJaExiste() {

        when(repository.salvar(any())).thenReturn(false, true);

        service.encurtar("https://example.com");

        verify(repository, times(2)).salvar(any()); //2 tentativas -> 1ª = false -> loop até dar true (2ª)

    }

    @Test
    void deveDevolverVazioQuandoCodigoNaoExiste() {

        when(repository.buscarPorCodigo("xyz")).thenReturn(Optional.empty());

        Optional<Link> resultado = service.buscar("xyz");

        assertThat(resultado).isEmpty();

    }

    @Test
    void deveDevolverLinkQuandoCodigoExiste() {

        Link link = new Link("abc123", "https://example.com");
        when(repository.buscarPorCodigo("abc123")).thenReturn(Optional.of(link));

        assertThat(service.buscar("abc123")).contains(link);

    }



}
