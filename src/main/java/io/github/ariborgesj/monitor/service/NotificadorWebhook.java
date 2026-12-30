package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.model.StatusEnvio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class NotificadorWebhook{
    private final String webhookUrl;
    private final HttpClient clienteHttp;
    private static final Logger log = LoggerFactory.getLogger(NotificadorWebhook.class);

    public NotificadorWebhook(@Value("${monitor.webhook.url:}") String webhookUrl){
        this.webhookUrl = webhookUrl;
        this.clienteHttp = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public StatusEnvio enviar(Alerta alerta){
        if(webhookUrl == null || webhookUrl.isBlank()){
            return StatusEnvio.NAO_CONFIGURADO;
        }

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(criarJson(alerta)))
                .build();

        try{
            HttpResponse<Void> resposta = clienteHttp.send(
                    requisicao,
                    HttpResponse.BodyHandlers.discarding()
            );

            int status = resposta.statusCode();

            if(status >= 200 && status <= 299){
                log.info("Webhook enviado para o alerta {} ({})", alerta.getId(), alerta.getTipo());
                return StatusEnvio.ENVIADO;
            } else {
                log.warn("Envio de webhook falhou para o alerta {} ({}) - status HTTP: {}",
                        alerta.getId(), alerta.getTipo(), status);
                return StatusEnvio.FALHOU;
            }
        }catch(Exception e){
            log.warn("Envio de webhook falhou para o alerta {} ({}) - motivo: {}",
                    alerta.getId(), alerta.getTipo(), e.getMessage());
            return StatusEnvio.FALHOU;
        }
    }

    private String criarJson(Alerta alerta){
        return """
                {
                    "id": %d,
                    "monitorId": %d,
                    "nomeMonitor": "%s",
                    "url": "%s",
                    "tipo": "%s",
                    "criadoEm": "%s"
                }
                """.formatted(
                        alerta.getId(),
                        alerta.getMonitorId(),
                        alerta.getNomeMonitor(),
                        alerta.getUrl(),
                        alerta.getTipo(),
                        alerta.getCriadoEm()
                );
    }
}
