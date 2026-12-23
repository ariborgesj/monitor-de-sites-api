package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.model.Monitor;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MonitorService{
    private final Map<Long, Monitor> monitores = new ConcurrentHashMap<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    public MonitorResponse criar(CriarMonitorRequest request){
        Monitor monitor = new Monitor();

        monitor.setId(geradorId.getAndIncrement());
        monitor.setNome(request.nome());
        monitor.setUrl(request.url());
        monitor.setIntervaloSegundos(request.intervaloSegundos() == null ? 60 : request.intervaloSegundos());
        monitor.setTimeoutSegundos(request.timeoutSegundos() == null ? 5 : request.timeoutSegundos());
        monitor.setLimiteFalhas(request.limiteFalhas() == null ? 3 : request.limiteFalhas());

        if(request.ativo() != null){
            monitor.setAtivo(request.ativo());
        }

        monitores.put(monitor.getId(), monitor);

        return toResponse(monitor);
    }

    public List<MonitorResponse> listarTodos(){
        return monitores.values().stream()
                .sorted(Comparator.comparing(Monitor::getId))
                .map(this::toResponse)
                .toList();
    }

    public MonitorResponse buscarPorId(Long id){
        if(id == null){
            throw new IllegalArgumentException("O ID passado é nulo");
        }

        Monitor monitor = monitores.get(id);
        if(monitor == null){
            throw new RuntimeException("Monitor #" + id + " não encontrado");
        }

        return toResponse(monitor);
    }

    public MonitorResponse atualizar(Long id, AtualizarMonitorRequest request){
        if(id == null){
            throw new IllegalArgumentException("O ID passado é nulo");
        }

        Monitor monitor = monitores.get(id);
        if(monitor == null){
            throw new RuntimeException("Monitor #" + id + " não encontrado");
        }

        monitor.setNome(request.nome());
        monitor.setUrl(request.url());
        monitor.setIntervaloSegundos(request.intervaloSegundos());
        monitor.setTimeoutSegundos(request.timeoutSegundos());
        monitor.setLimiteFalhas(request.limiteFalhas());
        monitor.setAtivo(request.ativo());

        return toResponse(monitor);
    }

    public void deletar(Long id){
        if(id == null){
            throw new IllegalArgumentException("O ID passado é nulo");
        }

        Monitor monitor = monitores.get(id);
        if(monitor == null){
            throw new RuntimeException("Monitor #" + id + " não encontrado");
        }

        monitores.remove(id);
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
                monitor.isAtivo(),
                monitor.getEstado(),
                monitor.getFalhasConsecutivas(),
                monitor.getCriadoEm(),
                monitor.getUltimaVerificacaoEm());
    }
}
