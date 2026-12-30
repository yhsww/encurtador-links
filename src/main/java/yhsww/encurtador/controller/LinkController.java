package yhsww.encurtador.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import yhsww.encurtador.dto.EstatisticaResponse;
import yhsww.encurtador.dto.LinkResponse;
import yhsww.encurtador.dto.MeuLinkResponse;
import yhsww.encurtador.dto.NovoLinkRequest;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.service.LinkService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class LinkController {

    private final LinkService service;

    @GetMapping("/links")
    public List<MeuLinkResponse> listar(@AuthenticationPrincipal Jwt token) {

        String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();

        return service.listar(Long.valueOf(token.getSubject())).stream()
                .map(link -> new MeuLinkResponse(
                        link.getCodigo(), base + "/" + link.getCodigo(), link.getUrlOriginal()))
                .toList();
    }

    @PutMapping("/links/{codigo}")
    public ResponseEntity<Void> atualizar(@PathVariable String codigo, @Valid @RequestBody NovoLinkRequest dados,
                                          @AuthenticationPrincipal Jwt token) {

        if (service.atualizar(codigo, dados.url(),
            Long.valueOf(token.getSubject()))) {
            return ResponseEntity.noContent().build(); //204
        }

        return ResponseEntity.notFound().build(); //404
    }

    @DeleteMapping("/links/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable String codigo, @AuthenticationPrincipal Jwt token) {

        if (service.excluir(codigo, Long.valueOf(token.getSubject()))) {
            return ResponseEntity.noContent().build(); //204
        }

        return ResponseEntity.notFound().build(); //404
    }

    @PostMapping("/links")
    public ResponseEntity<LinkResponse> criar(@Valid @RequestBody NovoLinkRequest dados,
                                              @AuthenticationPrincipal Jwt token) {

        Long usuarioId = Long.valueOf(token.getSubject());
        Link link = service.encurtar(dados.url(), usuarioId);

        URI urlCurta = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("{codigo}")
                .buildAndExpand(link.getCodigo())
                .toUri();

        return ResponseEntity.created(urlCurta)
                .body(new LinkResponse(link.getCodigo(), urlCurta.toString()));
    }

    @GetMapping("/links/{codigo}/stats")
    public ResponseEntity<EstatisticaResponse> estatisticas(@PathVariable String codigo,
                                                            @AuthenticationPrincipal Jwt token) {

        return service.contarCliques(codigo, Long.valueOf(token.getSubject()))
                .map(total -> ResponseEntity.ok(new EstatisticaResponse(codigo, total)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Void> redirecionar(@PathVariable String codigo) {
        return service.acessar(codigo)
                .map(link -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(link.getUrlOriginal()))
                        .<Void>build())
                .orElse(ResponseEntity.notFound().build());
    }

}
