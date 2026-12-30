package yhsww.encurtador.repository;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import yhsww.encurtador.model.Link;

@Repository
@RequiredArgsConstructor
public class LinkRepositoryPostgres implements LinkRepository {

    private final LinkJpaRepository jpa;

    @Override
    public boolean atualizar(String codigo, String url) {
        return jpa.atualizarUrl(codigo, url) == 1;
    }

    @Override
    public boolean salvar(Link link) {
        return jpa.inserirSeNovo(
                link.getCodigo(), link.getUrlOriginal(), link.getUsuarioId()) == 1;
    }

    @Override
    public Optional<Link> buscarPorCodigo(String codigo) {
        return jpa.findById(codigo);
    }

    @Override
    public boolean excluir(String codigo) {
        return jpa.apagar(codigo) == 1;
    }


}