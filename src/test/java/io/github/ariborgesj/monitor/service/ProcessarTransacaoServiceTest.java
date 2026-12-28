package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.model.EstadoMonitor;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class ProcessarTransacaoServiceTest{
    @Autowired
    private final ProcessadorTransacaoService processadorTransacaoService;
    @Autowired
    private final MonitorRepository monitorRepository;
    @Autowired
    private final VerificacaoRepository verificacaoRepository;
    @Autowired
    private final AlertaRepository alertaRepository;

    @BeforeEach
    void setUp(){
        alertaRepository.deleteAll();
        verificacaoRepository.deleteAll();
        monitorRepository.deleteAll();
    }

    private void criarMonitorOnline(String nome, int limiteFalhas){
        Monitor monitor = new Monitor();

        monitor.setNome(nome);
        monitor.setEstado(EstadoMonitor.ONLINE);
        monitor.setLimiteFalhas(limiteFalhas);

        monitorRepository.save(monitor);
    }
}
