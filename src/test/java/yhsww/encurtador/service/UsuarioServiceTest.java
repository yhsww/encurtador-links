package yhsww.encurtador.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import yhsww.encurtador.model.Usuario;
import yhsww.encurtador.repository.UsuarioRepository;
import org.mockito.verification.VerificationMode;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    UsuarioRepository repository;

    @Mock
    PasswordEncoder encoder;

    @InjectMocks
    UsuarioService service;

    @Test
    void deveSalvarEmailESenhaComHash() {

        when(encoder.encode("senha123")).thenReturn("hash");

        assertTrue(service.cadastrar("Test@Example.com", "senha123"));

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);

        verify(repository).save(salvo.capture());
        assertEquals("test@example.com", salvo.getValue().getEmail());
        assertEquals("hash", salvo.getValue().getSenhaHash());

    }

    @Test
    void naoDeveCadastrarEmailRepetido() {

        when(repository.existsByEmail("test@example.com")).thenReturn(true);

        assertFalse(service.cadastrar("test@example.com", "senha123"));

        verify(repository, never()).save(any());
    }


}
