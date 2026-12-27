package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.EstadoMonitor;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import io.github.ariborgesj.monitor.model.Verificacao;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ProcessadorTransacaoService{
    private final MonitorRepository monitorRepository;
    private final VerificacaoRepository verificacaoRepository;
    private final AlertaRepository alertaRepository;

    public ProcessadorTransacaoService(MonitorRepository monitorRepository, VerificacaoRepository verificacaoRepository,
                                       AlertaRepository alertaRepository){
        this.monitorRepository = monitorRepository;
        this.verificacaoRepository = verificacaoRepository;
        this.alertaRepository = alertaRepository;
    }

    @Transactional
    public void processarResultado(Long monitorId, ResultadoCheck resultado){
        Monitor monitor = monitorRepository.findById(monitorId).orElse(null);

        verificacaoRepository.save(new Verificacao(
                monitor,
                resultado.resultado(),
                resultado.statusHttp(),
                resultado.latenciaMs(),
                resultado.erro(),
                resultado.verificadoEm()
        ));


    }
}
