package io.github.ariborgesj.monitor.exception;

import io.github.ariborgesj.monitor.dto.ErroResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler{
    @ExceptionHandler(MonitorNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> monitorNaoEncontrado(MonitorNaoEncontradoException ex){
        ErroResponse erro = new ErroResponse(
                Instant.now(),
                404,
                "Not Found",
                ex.getMessage(),
                List.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> monitorJaExiste(ConflitoException ex){
        ErroResponse erro = new ErroResponse(
                Instant.now(),
                409,
                "Conflict",
                ex.getMessage(),
                List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @
}
