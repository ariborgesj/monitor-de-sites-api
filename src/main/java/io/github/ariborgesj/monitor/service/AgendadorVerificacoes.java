package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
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

    public AgendadorVerificacoes(
            MonitorRepository monitorRepository,
            VerificadorHttp verificadorHttp,
            ProcessadorTransacaoService processadorTransacaoService,
            Executor executorVerificacoes){
        this.monitorRepository = monitorRepository;
        this.verificadorHttp = verificadorHttp;
        this.processadorTransacaoService = processadorTransacaoService;
        this.executorVerificacoes = executorVerificacoes;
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
        ResultadoCheck resultado = verificadorHttp.verificar(m.getUrl(), m.getTimeoutSegundos());
        processadorTransacaoService.processarResultado(m.getId(), resultado);
    }
}
