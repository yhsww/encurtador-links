package yhsww.encurtador.controller;

import org.springframework.context.annotation.Import;
import yhsww.encurtador.config.SegurancaConfig;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import yhsww.encurtador.service.LimiteService;
import yhsww.encurtador.service.UsuarioService;
import java.util.Optional;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SegurancaConfig.class)
@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UsuarioService service;

    @MockitoBean
    LimiteService limiteService;

    private static final String VALIDO =
            "{\"email\":\"teste@example.com\",\"senha\":\"senha-de-teste-123\"}";

    @Test
    void deveResponder429QuandoPassarDoLimite() throws Exception {
        when(limiteService.passouDoLimite("limite:/login:127.0.0.1", 10)).thenReturn(true);

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO))
                .andExpect(status().isTooManyRequests());

        verifyNoInteractions(service);
    }

    @Test
    void deveResponder200ComTokenNoLogin() throws Exception {
        when(service.autenticar("teste@example.com", "senha-de-teste-123"))
                .thenReturn(Optional.of("token-falso"));

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-falso"));
    }

    @Test
    void deveResponder401QuandoCredenciaisErradas() throws Exception {
        when(service.autenticar("teste@example.com", "senha-de-teste-123"))
                .thenReturn(Optional.empty());

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveResponder201AoCadastrar() throws Exception {
        when(service.cadastrar("teste@example.com", "senha-de-teste-123")).thenReturn(true);

        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO))
                .andExpect(status().isCreated());
    }

    @Test
    void deveResponder409QuandoEmailJaExiste() throws Exception {
        when(service.cadastrar("teste@example.com", "senha-de-teste-123")).thenReturn(false);

        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void deveResponder400QuandoSenhaForCurta() throws Exception {
        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"teste@example.com\",\"senha\":\"123\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
