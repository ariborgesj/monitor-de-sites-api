package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.dto.VerificacaoResponse;
import io.github.ariborgesj.monitor.exception.MonitorNaoEncontradoException;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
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
        return toResponse(monitorSalvo);
    }

    public List<MonitorResponse> listarTodos(){
        return monitorRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    //TODO
    public List<VerificacaoResponse> listarVerificacoes(Long monitorId, int limite){

    }

    public MonitorResponse buscarPorId(Long id){
        Monitor monitor = monitorRepository.findById(id)
                .orElseThrow(() -> new MonitorNaoEncontradoException("Monitor #" + id + " não encontrado"));
        return toResponse(monitor);
    }

    public MonitorResponse atualizar(Long id, AtualizarMonitorRequest request){
        Monitor monitor = monitorRepository.findById(id)
                .orElseThrow(() -> new MonitorNaoEncontradoException("Monitor #" + id + " não encontrado"));

        monitor.setNome(request.nome().trim());
        monitor.setUrl(request.url().trim());
        monitor.setIntervaloSegundos(request.intervaloSegundos());
        monitor.setTimeoutSegundos(request.timeoutSegundos());
        monitor.setLimiteFalhas(request.limiteFalhas());
        monitor.setAtivo(request.ativo());

        Monitor monitorSalvo = monitorRepository.save(monitor);
        return toResponse(monitorSalvo);
    }

    public void deletar(Long id){
        if(!monitorRepository.existsById(id)){
            throw new MonitorNaoEncontradoException("Monitor #" + id + " não encontrado");
        }

        monitorRepository.deleteById(id);
    }

    //metodo auxiliar
    private MonitorResponse toResponse(Monitor monitor){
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
                monitor.getUltimaVerificacaoEm());
    }
}
