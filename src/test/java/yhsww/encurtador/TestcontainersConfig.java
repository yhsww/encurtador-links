package yhsww.encurtador;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false) //não intercepta as chamadas de outros métodos
public class TestcontainersConfig {

    @Bean
    @ServiceConnection//liga a aplicação ao banco do contâiner diretamente
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17");//define a imagem docker do contâiner
    }

    @Bean
    @ServiceConnection(name="redis") //cria containers redis falsos pra testes
    GenericContainer<?> redis() {
        return new GenericContainer<>
                ("redis:8")
                .withExposedPorts(6379);
    }
}
