package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.dto.VerificacaoResponse;
import io.github.ariborgesj.monitor.exception.MonitorNaoEncontradoException;
import io.github.ariborgesj.monitor.model.EstadoMonitor;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.model.Verificacao;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MonitorService{
    private final MonitorRepository monitorRepository;
    private final VerificacaoRepository verificacaoRepository;

    public MonitorService(MonitorRepository monitorRepository, VerificacaoRepository verificacaoRepository){
        this.monitorRepository = monitorRepository;
        this.verificacaoRepository = verificacaoRepository;
    }

    public MonitorResponse criar(CriarMonitorRequest request){
        Monitor monitor = new Monitor();

        monitor.setNome(request.nome().trim());
        monitor.setUrl(request.url().trim());
        monitor.setIntervaloSegundos(request.intervaloSegundos() == null ? 60 : request.intervaloSegundos());
        monitor.setTimeoutSegundos(request.timeoutSegundos() == null ? 5 : request.timeoutSegundos());
        monitor.setLimiteFalhas(request.limiteFalhas() == null ? 3 : request.limiteFalhas());

        if(request.ativo() != null){
            monitor.setAtivo(request.ativo());
        }

        Monitor monitorSalvo = monitorRepository.save(monitor);
        return monitorToResponse(monitorSalvo);
    }

    public List<MonitorResponse> listarTodos(){
        return monitorRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::monitorToResponse)
                .toList();
    }

    public List<VerificacaoResponse> listarVerificados(Long monitorId, int limite){
        if(!monitorRepository.existsById(monitorId)){
            throw new MonitorNaoEncontradoException("Monitor #" + monitorId + " não encontrado");
        }

        return verificacaoRepository.findByMonitorIdOrderByVerificadoEmDesc(monitorId, PageRequest.of(0, limite))
                .stream()
                .map(this::verificacaoToResponse)
                .toList();
    }

    public MonitorResponse buscarPorId(Long monitorId){
        Monitor monitor = monitorRepository.findById(monitorId)
                .orElseThrow(() -> new MonitorNaoEncontradoException("Monitor #" + monitorId + " não encontrado"));
        return monitorToResponse(monitor);
    }

    @Transactional
    public MonitorResponse atualizar(Long monitorId, AtualizarMonitorRequest request){
        Monitor monitor = monitorRepository.findByIdForUpdate(monitorId)
                .orElseThrow(() -> new MonitorNaoEncontradoException("Monitor #" + monitorId + " não encontrado"));

        String novaUrl = request.url().trim();
        boolean urlMudou = !monitor.getUrl().equals(novaUrl);
        boolean ativoAnterior = Boolean.TRUE.equals(monitor.getAtivo());
        boolean novoAtivo = request.ativo();

        boolean foiPausado = ativoAnterior && !novoAtivo;
        boolean foiReativado = !ativoAnterior && novoAtivo;

        monitor.setNome(request.nome().trim());
        monitor.setUrl(novaUrl);
        monitor.setIntervaloSegundos(request.intervaloSegundos());
        monitor.setTimeoutSegundos(request.timeoutSegundos());
        monitor.setLimiteFalhas(request.limiteFalhas());
        monitor.setAtivo(request.ativo());

        if(urlMudou){
            verificacaoRepository.deleteByMonitorId(monitorId);

            monitor.setEstado(EstadoMonitor.DESCONHECIDO);
            monitor.setFalhasConsecutivas(0);
            monitor.setUltimaVerificacaoEm(null);
            monitor.setGeracao(monitor.getGeracao() + 1);
        }
        else if(foiPausado){
            monitor.setGeracao(monitor.getGeracao() + 1);
        }
        else if(foiReativado){
            monitor.setEstado(EstadoMonitor.DESCONHECIDO);
            monitor.setFalhasConsecutivas(0);
            monitor.setUltimaVerificacaoEm(null);
            monitor.setGeracao(monitor.getGeracao() + 1);
        }

        Monitor monitorSalvo = monitorRepository.save(monitor);
        return monitorToResponse(monitorSalvo);
    }

    public void deletar(Long monitorId){
        if(!monitorRepository.existsById(monitorId)){
            throw new MonitorNaoEncontradoException("Monitor #" + monitorId + " não encontrado");
        }

        monitorRepository.deleteById(monitorId);
    }

    private MonitorResponse monitorToResponse(Monitor monitor){
        return new MonitorResponse(
                monitor.getId(),
                monitor.getNome(),
                monitor.getUrl(),
                monitor.getIntervaloSegundos(),
                monitor.getTimeoutSegundos(),
                monitor.getLimiteFalhas(),
                monitor.getAtivo(),
                monitor.getEstado(),
                monitor.getFalhasConsecutivas(),
                monitor.getCriadoEm(),
                monitor.getUltimaVerificacaoEm()
        );
    }

    private VerificacaoResponse verificacaoToResponse(Verificacao verificacao){
        return new VerificacaoResponse(
                verificacao.getId(),
                verificacao.getResultado(),
                verificacao.getStatusHttp(),
                verificacao.getLatenciaMs(),
                verificacao.getErro(),
                verificacao.getVerificadoEm()
        );
    }
}
