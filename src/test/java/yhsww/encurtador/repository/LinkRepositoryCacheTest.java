package yhsww.encurtador.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import yhsww.encurtador.model.Link;

@ExtendWith(MockitoExtension.class)
class LinkRepositoryCacheTest {

    @Mock LinkRepositoryPostgres banco;
    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> valores;
    @InjectMocks LinkRepositoryCache cache;

    @Test
    void atualizarMudaNoBancoEApagaNoCache() {

        when(banco.atualizar("abc", "https://a.com", 1L)).thenReturn(true);

        assertThat(cache.atualizar("abc", "https://a.com", 1L)).isTrue();
        verify(redis).delete("link:abc");
    }

    @Test
    void excluirApagaDoCacheEDoBanco() {

        when(banco.excluir("abc", 1L)).thenReturn(true);

        boolean apagado = cache.excluir("abc", 1L);

        assertThat(apagado).isTrue();
        verify(redis).delete("link:abc");
    }

    @Test
    void codigoInexistenteFicaGuardadoPorPoucoTempo() {//guardar codigo inexistente evita cache miss quando não deve

        when(redis.opsForValue()).thenReturn(valores);

        when(banco.buscarPorCodigo("nada"))
                .thenReturn(Optional.empty());

        cache.buscarPorCodigo("nada");

        verify(valores).set("link:nada", "", Duration.ofMinutes(1));

    }

    @Test
    void codigoInexistenteNoCacheNaoConsultaBanco() {

        when(redis.opsForValue()).thenReturn(valores);
        when(valores.get("link:nada")).thenReturn("");

        Optional<Link> link = cache.buscarPorCodigo("nada");

        assertThat(link).isEmpty();
        verifyNoInteractions(banco);

    }


    @Test
    void cacheHitNaoConsultaOBanco() {

        when(redis.opsForValue()).thenReturn(valores);
        when(valores.get("link:abc")).thenReturn("https://example.com");

        Optional<Link> link = cache.buscarPorCodigo("abc");

        assertThat(link).isPresent();
        verifyNoInteractions(banco);
    }

    @Test
    void cacheMissBuscaNoBancoEGuarda() {
        when(redis.opsForValue()).thenReturn(valores);
        when(banco.buscarPorCodigo("abc"))
                .thenReturn(Optional.of(new Link("abc", "https://example.com")));

        cache.buscarPorCodigo("abc");

        verify(valores).set("link:abc", "https://example.com", Duration.ofHours(1));
    }

    @Test
    void redisForaDoArUsaOBanco() {
        when(redis.opsForValue()).thenThrow(new RedisConnectionFailureException("fora do ar"));
        when(banco.buscarPorCodigo("abc"))
                .thenReturn(Optional.of(new Link("abc", "https://example.com")));

        Optional<Link> link = cache.buscarPorCodigo("abc");

        assertThat(link).isPresent();
    }

}