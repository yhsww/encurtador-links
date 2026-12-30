package yhsww.encurtador.repository;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.model.Usuario;

@Repository
@RequiredArgsConstructor
public class LinkRepositoryPostgres implements LinkRepository {

    private final LinkJpaRepository jpa;

    @Override
    public List<Link> listarDoUsuario(Long usuarioId) {
        return jpa.listarDoUsuario(usuarioId);
    }

    @Override
    public boolean pertence(String codigo, Long usuarioId) {
        return jpa.existsByCodigoAndUsuarioId(codigo, usuarioId);
    }

    @Override
    public boolean atualizar(String codigo, String url, Long usuarioId) {
        return jpa.atualizarUrl(codigo, url, usuarioId) == 1;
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
    public boolean excluir(String codigo, Long usuarioId) {
        return jpa.apagar(codigo, usuarioId) == 1;
    }


}