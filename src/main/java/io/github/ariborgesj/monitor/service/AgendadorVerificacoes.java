package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AgendadorVerificacoes{
    private final MonitorRepository monitorRepository;
    private final VerificadorHttp verificadorHttp;
    private final ProcessadorTransacaoService processadorTransacaoService;

    public AgendadorVerificacoes(MonitorRepository monitorRepository, VerificadorHttp verificadorHttp,
                                 ProcessadorTransacaoService processadorTransacaoService){
        this.monitorRepository = monitorRepository;
        this.verificadorHttp = verificadorHttp;
        this.processadorTransacaoService = processadorTransacaoService;
    }

    @Scheduled(fixedDelay = 5000)
    public void executarCiclo(){
        List<Monitor> monitores = monitorRepository.findAll();

        monitores.stream()
                .filter(monitor -> Boolean.TRUE.equals(monitor.getAtivo()))
                .filter(monitor -> monitor.getUltimaVerificacaoEm() == null
                        || Duration.between(monitor.getUltimaVerificacaoEm(), Instant.now()).getSeconds() >= monitor.getIntervaloSegundos())
                .forEach(this::verificarEProcessar);
    }

    private void verificarEProcessar(Monitor m){
        ResultadoCheck resultado = verificadorHttp.verificar(m.getUrl(), m.getTimeoutSegundos());
        processadorTransacaoService.processarResultado(m.getId(), resultado);
    }
}
