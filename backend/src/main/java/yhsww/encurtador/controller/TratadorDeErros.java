package yhsww.encurtador.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    // dados que não passaram na validação: diz qual campo está errado
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException erro, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail corpo = ProblemDetail.forStatusAndDetail(status, "Dados inválidos");
        corpo.setProperty("campos", erro.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (a, b) -> a)));

        return handleExceptionInternal(erro, corpo, headers, status, request);
    }

    // qualquer erro não previsto: registra o detalhe no log e não o mostra a quem chamou
    @ExceptionHandler(Exception.class)
    public ProblemDetail inesperado(Exception erro) {
        log.error("Erro inesperado", erro);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Algo deu errado. Tente novamente.");
    }
}