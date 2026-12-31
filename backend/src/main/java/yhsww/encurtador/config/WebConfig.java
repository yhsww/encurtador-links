package yhsww.encurtador.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {//camada que intercepta as requisições em cada rota da api

    private final LimiteInterceptor limiteInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(limiteInterceptor)
                .addPathPatterns("/login", "/usuarios", "/links");
    }
}
