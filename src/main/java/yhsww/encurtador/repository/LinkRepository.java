package yhsww.encurtador.repository;

import yhsww.encurtador.model.Link;
import java.util.Optional;

public interface LinkRepository {//define a interface que conversa com service

    boolean atualizar(String codigo, String url);

    boolean salvar(Link link);

    Optional<Link> buscarPorCodigo(String codigo);

    boolean excluir(String codigo);
}
