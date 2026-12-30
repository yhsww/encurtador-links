package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import yhsww.encurtador.model.Click;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.repository.ClickRepository;
import yhsww.encurtador.repository.LinkRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final ClickRepository clickRepository;
    private final LinkRepository repository;

    public List<Link> listar(Long usuarioId) {
        return repository.listarDoUsuario(usuarioId);
    }

    public boolean excluir(String codigo, Long usuarioId) {
        return repository.excluir(codigo, usuarioId);
    }

    public boolean atualizar(String codigo, String url, Long usuarioId) {
        return repository.atualizar(codigo, url, usuarioId);
    }

    public Link encurtar(String urlOriginal, Long usuarioId) {

        Link link;

        do {
            link = new Link(gerarCodigo(), urlOriginal, usuarioId);
        } while(!repository.salvar(link));

            return link;
    }

    public Optional<Link> acessar(String codigo) {
        Optional<Link> link = repository.buscarPorCodigo(codigo);
        link.ifPresent(l -> clickRepository.save(new Click(codigo)));
        return link;
    }

    public Optional<Long> contarCliques(String codigo, Long usuarioId) {

        if(!repository.pertence(codigo, usuarioId)) {
            return Optional.empty();
        }

        return Optional.of(clickRepository.countByCodigo(codigo));
    }

    public Optional<Link> buscar(String codigo) {
        return repository.buscarPorCodigo(codigo);
    }

    private String gerarCodigo() {
        return UUID.randomUUID().toString().substring(0, 6);
    }

}
