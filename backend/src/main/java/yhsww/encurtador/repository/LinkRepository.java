package yhsww.encurtador.repository;

import yhsww.encurtador.model.Link;
import java.util.Optional;
import java.util.List;

public interface LinkRepository {//define a interface que conversa com service

    List<Link> listarDoUsuario(Long usuarioId);

    boolean atualizar(String codigo, String url, Long usuarioId);

    boolean salvar(Link link);

    Optional<Link> buscarPorCodigo(String codigo);

    boolean excluir(String codigo, Long usuarioId);

    boolean pertence(String codigo, Long usuarioId);

}
