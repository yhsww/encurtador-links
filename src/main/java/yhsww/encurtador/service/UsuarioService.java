package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import yhsww.encurtador.model.Usuario;
import yhsww.encurtador.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public boolean cadastrar(String email, String senha) {

        String normalizado = email.toLowerCase();

        if(repository.existsByEmail(normalizado)) {
            return false;
        }

        repository.save(new Usuario(normalizado, encoder.encode(senha)));
        return true;
    }


}
