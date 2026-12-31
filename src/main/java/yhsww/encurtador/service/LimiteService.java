package yhsww.encurtador.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class LimiteService {

    private final StringRedisTemplate redis;

    public boolean passouDoLimite(String chave, int limite) {

        try {
            Long total = redis.opsForValue().increment(chave);

            if(redis.getExpire(chave) == -1) {
                redis.expire(chave, Duration.ofMinutes(1));
            }

            return total > limite;

        } catch (DataAccessException e) {

            log.warn("Redis fora do ar no limite: {}", e.getMessage());
            return false;
        }
    }




}
