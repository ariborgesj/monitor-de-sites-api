package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.model.Monitor;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MonitorService{
    private Map<Long, Monitor> monitores = new ConcurrentHashMap<>();
    private AtomicLong geradorId = new AtomicLong(1);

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
