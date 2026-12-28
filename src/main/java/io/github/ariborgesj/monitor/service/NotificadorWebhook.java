package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.model.StatusEnvio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Duration;

@Service
public class NotificadorWebhook{
    private final String webhookUrl;
    private final HttpClient clienteHttp;

    public NotificadorWebhook(@Value("${monitor.webhook.url:}") String webhookUrl){
        this.webhookUrl = webhookUrl;
        this.clienteHttp = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }


}
