package yhsww.encurtador.config;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import yhsww.encurtador.service.LimiteService;

@Component
@RequiredArgsConstructor
public class LimiteInterceptor implements HandlerInterceptor {

    private final LimiteService limiteService;

    @Value("${app.limite.por-minuto:10}")
    private int porMinuto;

    @Override
    public boolean preHandle(//roda antes dos controllers
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) {

        //qualquer request diferente de post passa direto
        if(!"POST".equals(request.getMethod())) {
            return true;
        }

        String chave = "limite:" + request.getRequestURI() + ":" +request.getRemoteAddr();

        if (limiteService.passouDoLimite(chave, porMinuto)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value()); //429
            response.setHeader("Retry-After", "60");
            return false;
        }
        return true;
    }

}
