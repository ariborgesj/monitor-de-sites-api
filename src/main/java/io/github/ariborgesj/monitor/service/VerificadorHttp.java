package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;

@Component
public class VerificadorHttp{
    private final HttpClient clienteHttp;

    public VerificadorHttp(){
        clienteHttp = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public ResultadoCheck verificar(String url, int timeoutSegundos){
        Instant inicio = Instant.now();
        long inicioNano = System.nanoTime();

        try{
            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(timeoutSegundos))
                    .build();

            HttpResponse<Void> response = clienteHttp.send(
                    requisicao, 
                    HttpResponse.BodyHandlers.discarding());
            
            int status = response.statusCode();
            if(status >= 200 && status <= 299){
                return new ResultadoCheck(
                        ResultadoVerificacao.SUCESSO, 
                        status, 
                        calcularLatencia(inicioNano),
                        null, 
                        inicio); 
            }else{
                return new ResultadoCheck(
                        ResultadoVerificacao.STATUS_INVALIDO, 
                        status,
                        calcularLatencia(inicioNano),
                        "Status HTTP inesperado: " + status, 
                        inicio);
            }
        }catch(HttpTimeoutException e){
            return new ResultadoCheck(
                    ResultadoVerificacao.TIMEOUT,
                    null,
                    calcularLatencia(inicioNano),
                    "Tempo limite excedido após " + timeoutSegundos + "s",
                    inicio
            );
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            return new ResultadoCheck(
                    ResultadoVerificacao.ERRO_CONEXAO,
                    null,
                    calcularLatencia(inicioNano),
                    "Verificação interrompida",
                    inicio
            );
        }catch(IllegalArgumentException e){
            return new ResultadoCheck(
                    ResultadoVerificacao.ERRO_CONEXAO,
                    null,
                    calcularLatencia(inicioNano),
                    "URL inválida: " + url,
                    inicio
            );
        }catch(IOException e){
            return new ResultadoCheck(
                    ResultadoVerificacao.ERRO_CONEXAO,
                    null,
                    calcularLatencia(inicioNano),
                    "Erro de conexão: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()),
                    inicio
            );
        }
    }

    private long calcularLatencia(long inicioNano){
        return Duration.ofNanos(System.nanoTime() - inicioNano).toMillis();
    }
}
