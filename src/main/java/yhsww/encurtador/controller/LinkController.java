package yhsww.encurtador.controller;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.Request;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import yhsww.encurtador.dto.EstatisticaResponse;
import yhsww.encurtador.dto.LinkResponse;
import yhsww.encurtador.dto.NovoLinkRequest;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.service.LinkService;
import jakarta.validation.Valid;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class LinkController {

    private final LinkService service;

    @PostMapping("/links")
    public ResponseEntity<LinkResponse> criar(@Valid @RequestBody NovoLinkRequest dados) {

        Link link = service.encurtar(dados.url());

        URI urlCurta = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("{codigo}")
                .buildAndExpand(link.getCodigo())
                .toUri();

        return ResponseEntity.created(urlCurta)
                .body(new LinkResponse(link.getCodigo(), urlCurta.toString()));
    }

    @GetMapping("/links/{codigo}/stats")
    public ResponseEntity<EstatisticaResponse> estatisticas(@PathVariable String codigo) {
        return service.contarCliques(codigo)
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
