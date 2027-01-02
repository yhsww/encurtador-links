package yhsww.encurtador.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import yhsww.encurtador.TestcontainersConfig;
import yhsww.encurtador.model.Link;
import yhsww.encurtador.repository.ClickRepository;
import yhsww.encurtador.repository.LinkRepository;

@SpringBootTest(properties = {"app.kafka.enabled=true",
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.jwt.segredo=segredo-somente-de-teste-com-mais-de-32-caracteres"})
@EmbeddedKafka(topics = "cliques")
@Import(TestcontainersConfig.class)
class CliqueKafkaTest {

    @Autowired RegistroDeCliques registro;
    @Autowired ClickRepository clickRepository;
    @Autowired LinkRepository links;
    @Autowired JdbcTemplate jdbc;

    @Test
    void cliqueEnviadoAoKafkaChegaNoBanco() throws Exception {
        assertThat(registro).isInstanceOf(RegistroKafka.class);
        Long usuario = jdbc.queryForObject(
                "insert into usuario (email, senha_hash) values ('k@teste.com','x') returning id", Long.class);
        links.salvar(new Link("aaaaaa", "https://example.com", usuario));

        registro.registrar("aaaaaa");

        for (int i = 0; i < 100 && clickRepository.countByCodigo("aaaaaa") == 0; i++) Thread.sleep(100);
        assertThat(clickRepository.countByCodigo("aaaaaa")).isEqualTo(1);
    }
}