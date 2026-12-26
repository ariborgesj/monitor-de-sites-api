package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgendadorVerificacoes{
    private final MonitorRepository monitorRepository;
    private final VerificacaoRepository verificacaoRepository;
    private final VerificadorHttp verificadorHttp;

    public AgendadorVerificacoes(MonitorRepository monitorRepository, VerificacaoRepository verificacaoRepository, VerificadorHttp verificadorHttp){
        this.monitorRepository = monitorRepository;
        this.verificacaoRepository = verificacaoRepository;
        this.verificadorHttp = verificadorHttp;
    }

    @Scheduled(fixedDelay = 5000)
    public void executarCiclo(){
        List<Monitor> monitores = monitorRepository.findAll();

        List<Monitor> monitoresAtivos = Boolean.TRUE.equals(monitores.getAtivo())
    }
}
