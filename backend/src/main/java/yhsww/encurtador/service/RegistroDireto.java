package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import yhsww.encurtador.model.Click;
import yhsww.encurtador.repository.ClickRepository;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class RegistroDireto implements RegistroDeCliques { //só é usado quando o kafka n tiver ligado

    private final ClickRepository clickRepository;

    @Override
    public void registrar(String codigo) {
        clickRepository.save(new Click(codigo));
    }
}