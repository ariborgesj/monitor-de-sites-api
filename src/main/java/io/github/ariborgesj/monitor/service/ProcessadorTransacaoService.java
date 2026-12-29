package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.*;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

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
    public Optional<Alerta> processarResultado(Long monitorId, ResultadoCheck resultado){
        Monitor monitor = monitorRepository.findById(monitorId).orElse(null);
        if(monitor == null) return Optional.empty();

        Alerta alertaSalvo = null;

        registrarVerificacao(monitor, resultado);

        EstadoMonitor estadoAnterior = monitor.getEstado();

        monitor.setUltimaVerificacaoEm(resultado.verificadoEm());

        if(resultado.resultado() == ResultadoVerificacao.SUCESSO){
            monitor.registrarSucesso();
            if(estadoAnterior == EstadoMonitor.OFFLINE){
                alertaSalvo = emitirAlerta(monitor, TipoAlerta.RECUPERACAO, resultado.verificadoEm());
            }
        } else {
            monitor.registrarFalha();
            if(estadoAnterior != EstadoMonitor.OFFLINE && monitor.getEstado() == EstadoMonitor.OFFLINE){
                alertaSalvo = emitirAlerta(monitor, TipoAlerta.QUEDA, resultado.verificadoEm());
            }
        }

        monitorRepository.save(monitor);
        return Optional.ofNullable(alertaSalvo);
    }

    private void registrarVerificacao(Monitor monitor, ResultadoCheck resultado){
        Verificacao verificacao = new Verificacao(
                monitor,
                resultado.resultado(),
                resultado.statusHttp(),
                resultado.latenciaMs(),
                resultado.erro(),
                resultado.verificadoEm()
        );
        verificacaoRepository.save(verificacao);
    }

    private Alerta emitirAlerta(Monitor monitor, TipoAlerta tipo, Instant verificadoEm){
        Alerta alerta = new Alerta(
                monitor.getId(),
                monitor.getNome(),
                monitor.getUrl(),
                tipo,
                verificadoEm,
                StatusEnvio.NAO_CONFIGURADO
        );
        return alertaRepository.save(alerta);
    }
}
