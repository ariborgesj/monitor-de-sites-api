package io.github.ariborgesj.monitor.exception;

import io.github.ariborgesj.monitor.dto.CampoErro;
import io.github.ariborgesj.monitor.dto.ErroResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler{
    @ExceptionHandler(MonitorNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(MonitorNaoEncontradoException ex){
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
    public ResponseEntity<ErroResponse> tratarConflito(ConflitoException ex){
        ErroResponse erro = new ErroResponse(
                Instant.now(),
                409,
                "Conflict",
                ex.getMessage(),
                List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarViolacaoIntegridade(DataIntegrityViolationException ex){
        ErroResponse erro = new ErroResponse(
                Instant.now(),
                409,
                "Conflict",
                "Já existe um monitor com este nome",
                List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex){
        List<CampoErro> campos = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new CampoErro(
                        fieldError.getField(),
                        fieldError.getDefaultMessage()
                ))
                .toList();

        ErroResponse erro = new ErroResponse(
                Instant.now(),
                400,
                "Bad Request",
                "Dados inválidos",
                campos
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponse> tratarValidacaoDeLimite(HandlerMethodValidationException ex){
        List<CampoErro> campos = ex.getParameterValidationResults().stream()
                .map(resultado -> new CampoErro(
                        resultado.getMethodParameter().getParameterName(),
                        resultado.getResolvableErrors().getFirst().getDefaultMessage()
                ))
                .toList();

        ErroResponse erro = new ErroResponse(
                Instant.now(),
                400,
                "Bad Request",
                "Dados inválidos",
                campos
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
