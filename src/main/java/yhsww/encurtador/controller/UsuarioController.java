package yhsww.encurtador.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import yhsww.encurtador.dto.NovoUsuarioRequest;
import yhsww.encurtador.service.UsuarioService;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @PostMapping("/usuarios")
    public ResponseEntity<Void> cadastrar(@Valid @RequestBody NovoUsuarioRequest dados) {
        if (service.cadastrar(dados.email(), dados.senha())) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}


