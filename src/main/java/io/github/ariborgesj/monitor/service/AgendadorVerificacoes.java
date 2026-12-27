package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import io.github.ariborgesj.monitor.model.Verificacao;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AgendadorVerificacoes{
    private final MonitorRepository monitorRepository;
    private final VerificacaoRepository verificacaoRepository;
    private final AlertaRepository alertaRepository;
    private final VerificadorHttp verificadorHttp;

    public AgendadorVerificacoes(MonitorRepository monitorRepository, VerificacaoRepository verificacaoRepository,
                                 AlertaRepository alertaRepository, VerificadorHttp verificadorHttp){
        this.monitorRepository = monitorRepository;
        this.verificacaoRepository = verificacaoRepository;
        this.alertaRepository = alertaRepository;
        this.verificadorHttp = verificadorHttp;
    }

    @Scheduled(fixedDelay = 5000)
    public void executarCiclo(){
        List<Monitor> monitores = monitorRepository.findAll();

        monitores.stream()
                .filter(monitor -> Boolean.TRUE.equals(monitor.getAtivo()))
                .filter(monitor -> monitor.getUltimaVerificacaoEm() == null
                        || Duration.between(monitor.getUltimaVerificacaoEm(), Instant.now()).getSeconds() >= monitor.getIntervaloSegundos())
                .forEach(this::verificarEAtualizar);
    }

    private void verificarEAtualizar(Monitor m){
        ResultadoCheck resultado = verificadorHttp.verificar(m.getUrl(), m.getTimeoutSegundos());

        Verificacao verificacao = new Verificacao(
                m,
                resultado.resultado(),
                resultado.statusHttp(),
                resultado.latenciaMs(),
                resultado.erro(),
                resultado.verificadoEm()
        );

        verificacaoRepository.save(verificacao);

        if(resultado.resultado() == ResultadoVerificacao.SUCESSO){
            m.registrarSucesso(resultado.verificadoEm());
        }
        else m.registrarFalha(resultado.verificadoEm());

        monitorRepository.save(m);
    }
}
