package yhsww.encurtador.controller;

import org.springframework.context.annotation.Import;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import yhsww.encurtador.config.SegurancaConfig;
import java.util.List;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.http.MediaType;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.lang.Exception;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.service.LimiteService;
import yhsww.encurtador.service.LinkService;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import java.util.Optional;

@Import(SegurancaConfig.class)
@WebMvcTest(LinkController.class) //aciona a camada web sem mexer no banco
public class LinkControllerTest {

    @Autowired
    MockMvc mvc; //simular requests

    @MockitoBean
    LinkService service; //injetar serviços falsos dentro do spring

    @MockitoBean
    LimiteService limiteService;

    @Test
    void deveLiberarPreflightDaOrigemDoFront() throws Exception {
        mvc.perform(options("/links")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void deveRecusarPreflightDeOutraOrigem() throws Exception {
        mvc.perform(options("/links")
                        .header("Origin", "http://site-estranho.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarSomenteOsLinksDeQuemEstaLogado() throws Exception {

        when(service.listar(1L))
                .thenReturn(List.of(new Link("abc123", "https://example.com", 1L)));

        mvc.perform(get("/links").with(usuario1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("abc123"))
                .andExpect(jsonPath("$[0].urlOriginal").value("https://example.com"));
    }

    @Test
    void deveResponder401AoCriarLinkSemToken() throws Exception {
        mvc.perform(post("/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void deveResponder400QuandoURLNaoForHttp() throws Exception {

        mvc.perform(post("/links").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"ftp://example.com/arquivo\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);

    }

    @Test
    void deveResponder204AoEditarLink() throws Exception {

        when(service.atualizar("abc123", "https://github.com", 1L)).thenReturn(true);

        mvc.perform(put("/links/abc123").with(usuario1())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"https://github.com\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveResponder404AoEditarCodigoInexistente() throws Exception {

        when(service.atualizar("xyz", "https://github.com", 1L)).thenReturn(false);

        mvc.perform(put("/links/xyz").with(usuario1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://github.com\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveResponder204AoExcluirLink() throws Exception {

        when(service.excluir("abc123", 1L)).thenReturn(true);

        mvc.perform(delete("/links/abc123").with(usuario1()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveResponder404AoExcluirCodigoQueNaoExiste() throws Exception {

        when(service.excluir("xyz", 1L)).thenReturn(false);

        mvc.perform(delete("/links/xyz").with(usuario1()))
                .andExpect(status().isNotFound());
    }

    @Test //404
    void deveResponder404QuandoCodigoNaoExiste() throws Exception {

        when(service.acessar("xyz")).thenReturn(Optional.empty());

        mvc.perform(get("/xyz"))
                .andExpect(status().isNotFound());

    }

    @Test //302
    void deveRedirecionarQuandoCodigoExiste() throws Exception {

        Link link = new Link("abc123", "https://example.com");

        when(service.acessar("abc123")).thenReturn(Optional.of(link));

        mvc.perform(get("/abc123"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));

    }

    @Test //201
    void deveResponder201AoCriarLink() throws Exception {

        when(service.encurtar("https://example.com", 1L))
                .thenReturn(new Link("abc123", "https://example.com"));

        mvc.perform(post("/links").with(jwt().jwt(token -> token.subject("1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"url\":\"https://example.com\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.codigo").value("abc123"));
    }

    @Test //400
    void deveResponder400QuandoURLForInvalida() throws Exception {

        mvc.perform(post("/links").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"banana\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service); //verifica se o @Valid barra caminhos invalidos sem mexer com service e banco

    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor usuario1() {
        return jwt().jwt(token -> token.subject("1"));
    }


}
