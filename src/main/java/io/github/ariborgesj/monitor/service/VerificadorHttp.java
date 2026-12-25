package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import org.springframework.stereotype.Component;
import java.net.http.HttpClient;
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
    }
}
