package yhsww.encurtador.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.data.redis.core.StringRedisTemplate;
import yhsww.encurtador.model.Link;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Slf4j
@Primary
@Repository
@RequiredArgsConstructor
public class LinkRepositoryCache implements LinkRepository {

    private final LinkRepositoryPostgres banco;
    private final StringRedisTemplate redis; //objeto pronto do spring pra conversar com o redis

    @Override
    public List<Link> listarDoUsuario(Long usuarioId) {
        return banco.listarDoUsuario(usuarioId);
    }

    @Override
    public boolean salvar(Link link) {
        return banco.salvar(link);
    }

    @Override
    public Optional<Link> buscarPorCodigo(String codigo) {

        String chave = "link:" + codigo;

        String url = lerDoCache(chave);
        if (url != null) {
            if (url.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(new Link(codigo, url)); //cache hit -> pega primeiro do cache
        }

        Optional<Link> link = banco.buscarPorCodigo(codigo); //cache miss -> cache expirou? corre pro postgres

        //atualiza o cache por mais uma hora dps de expirar

        if (link.isPresent()) {
            guardarNoCache(chave, link.get().getUrlOriginal(), Duration.ofHours(1));
        } else {
            guardarNoCache(chave, "", Duration.ofMinutes(1));
        }

        return link;

    }

    @Override
    public boolean pertence(String codigo, Long usuarioId) {

        return banco.pertence(codigo, usuarioId);
    }

    @Override
    public boolean atualizar(String codigo, String url, Long usuarioId) {

        boolean atualizado = banco.atualizar(codigo, url, usuarioId);
        apagarDoCache("link:" + codigo); //melhor apagar do cache e fazer a busca direto no banco -> evita duplicação
        return atualizado;
    }

    @Override
    public boolean excluir(String codigo, Long usuarioId) {

        boolean apagado = banco.excluir(codigo, usuarioId);
        apagarDoCache("link:" + codigo);
        return apagado;
    }

    private void apagarDoCache(String chave) {

        try {
            redis.delete(chave);

        } catch(DataAccessException e) {

            log.warn("Redis fora do ar na exclusão: {}", e.getMessage());

        }
    }

    private String lerDoCache(String chave) {

        try {

            return redis.opsForValue().get(chave);

        } catch (DataAccessException e) {

            log.warn("Redis fora do ar na leitura: {}", e.getMessage());
            return null;

        }
    }

    private void guardarNoCache(String chave, String url, Duration validade) {

        try {

            redis.opsForValue().set(chave, url, validade);

        } catch (DataAccessException e) {

             log.warn("Redis fora do ar na gravação: {}", e.getMessage());

        }
    }
}





