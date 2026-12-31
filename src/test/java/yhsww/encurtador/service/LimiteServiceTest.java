package yhsww.encurtador.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import yhsww.encurtador.TestcontainersConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfig.class)
class LimiteServiceTest {

    @Autowired
    LimiteService service;

    @Test
    void deveBarrarDepoisDoLimite() {

        assertFalse(service.passouDoLimite("teste:limite", 2));
        assertFalse(service.passouDoLimite("teste:limite", 2));
        assertTrue(service.passouDoLimite("teste:limite", 2));
    }
}