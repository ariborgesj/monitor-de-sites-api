package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.model.StatusEnvio;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

@Service
public class AgendadorVerificacoes{
    private final MonitorRepository monitorRepository;
    private final VerificadorHttp verificadorHttp;
    private final ProcessadorTransacaoService processadorTransacaoService;
    private final Executor executorVerificacoes;
    private final Set<Long> emExecucao = ConcurrentHashMap.newKeySet();
    private final NotificadorWebhook notificadorWebhook;
    private final AlertaRepository alertaRepository;
    private static final Logger log = LoggerFactory.getLogger(AgendadorVerificacoes.class);

    public AgendadorVerificacoes(
            MonitorRepository monitorRepository,
            VerificadorHttp verificadorHttp,
            ProcessadorTransacaoService processadorTransacaoService,
            Executor executorVerificacoes,
            NotificadorWebhook notificadorWebhook,
            AlertaRepository alertaRepository){
        this.monitorRepository = monitorRepository;
        this.verificadorHttp = verificadorHttp;
        this.processadorTransacaoService = processadorTransacaoService;
        this.executorVerificacoes = executorVerificacoes;
        this.notificadorWebhook = notificadorWebhook;
        this.alertaRepository = alertaRepository;
    }

    @Scheduled(fixedDelay = 5000)
    public void executarCiclo(){
        List<Monitor> monitores = monitorRepository.findAll();

        monitores.stream()
                .filter(monitor -> Boolean.TRUE.equals(monitor.getAtivo()))
                .filter(monitor -> prontoParaVerificar(monitor, Instant.now()))
                .forEach(this::iniciarVerificacao);
    }

    private boolean prontoParaVerificar(Monitor m, Instant agora){
        if(m.getUltimaVerificacaoEm() == null) return true;

        long segundosDecorridos = Duration.between(m.getUltimaVerificacaoEm(), agora).getSeconds();
        return segundosDecorridos >= m.getIntervaloSegundos();
    }

    private void iniciarVerificacao(Monitor m){
        if(!emExecucao.add(m.getId())) return;

        executorVerificacoes.execute(() -> {
            try{
                executarVerificacao(m);
            } finally {
                emExecucao.remove(m.getId());
            }
        });
    }

    private void executarVerificacao(Monitor m){
        Long monitorId = m.getId();
        String url = m.getUrl();
        int timeoutSegundos = m.getTimeoutSegundos();
        Long geracaoInicial = m.getGeracao();

        ResultadoCheck resultado = verificadorHttp.verificar(url, timeoutSegundos);

        Optional<Alerta> alerta = processadorTransacaoService.processarResultado(monitorId, resultado, geracaoInicial);

        alerta.ifPresent(this::enviarWebhook);
    }

    private void enviarWebhook(Alerta alerta){
        StatusEnvio status = notificadorWebhook.enviar(alerta);

        alerta.setStatusEnvio(status);
        alertaRepository.save(alerta);

        log.info("Alerta {} ({}) gerado para o monitor {} - status webhook: {}",
                alerta.getId(), alerta.getTipo(), alerta.getNomeMonitor(), status);
    }
}
