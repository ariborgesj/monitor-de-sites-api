package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.*;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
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
    public Optional<Alerta> processarResultado(Long monitorId, ResultadoCheck resultado, Long geracaoInicial){
        Monitor monitor = monitorRepository.findByIdForUpdate(monitorId).orElse(null);
        if(monitor == null
                || !Boolean.TRUE.equals(monitor.getAtivo())
                || !Objects.equals(monitor.getGeracao(), geracaoInicial)){
            return Optional.empty();
        }

        registrarVerificacao(monitor, resultado);

        EstadoMonitor estadoAnterior = monitor.getEstado();
        monitor.setUltimaVerificacaoEm(resultado.verificadoEm());

        if(resultado.resultado() == ResultadoVerificacao.SUCESSO){
            monitor.registrarSucesso();
        }
        else monitor.registrarFalha();

        Optional<TipoAlerta> tipoAlerta = detectarMudancaEstado(estadoAnterior, monitor.getEstado());

        monitorRepository.save(monitor);
        return tipoAlerta.map(tipo -> emitirAlerta(monitor, tipo, resultado.verificadoEm()));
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

    private Optional<TipoAlerta> detectarMudancaEstado(EstadoMonitor anterior, EstadoMonitor atual){
        if(anterior == EstadoMonitor.OFFLINE && atual != EstadoMonitor.OFFLINE){
            return Optional.of(TipoAlerta.RECUPERACAO);
        }
        if(anterior != EstadoMonitor.OFFLINE && atual == EstadoMonitor.OFFLINE){
            return Optional.of(TipoAlerta.QUEDA);
        }
        return Optional.empty();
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
