package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import yhsww.encurtador.model.Click;
import yhsww.encurtador.repository.ClickRepository;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class ConsumidorDeCliques { //grava os cliques em fila

    private final ClickRepository clickRepository;

    @KafkaListener(topics = "cliques", groupId = "encurtador")
    public void consumir(String codigo) {
        clickRepository.save(new Click(codigo));
    }
}