package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class RegistroKafka implements RegistroDeCliques {//envia os cliques ao kafka

    private final KafkaTemplate<String, String> kafka;

    @Override
    public void registrar(String codigo) {
        try {
            kafka.send("cliques", codigo, codigo);
        } catch (RuntimeException e) {
            log.warn("Clique não enviado: codigo={}", codigo, e);
        }
    }
}