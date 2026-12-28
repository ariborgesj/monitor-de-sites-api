package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.EstadoMonitor;
import io.github.ariborgesj.monitor.model.Monitor;
import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class ProcessarTransacaoServiceTest{
    @Autowired
    private ProcessadorTransacaoService processadorTransacaoService;
    @Autowired
    private MonitorRepository monitorRepository;
    @Autowired
    private VerificacaoRepository verificacaoRepository;
    @Autowired
    private AlertaRepository alertaRepository;

    @BeforeEach
    void setUp(){
        alertaRepository.deleteAll();
        verificacaoRepository.deleteAll();
        monitorRepository.deleteAll();
    }

    @Test
    void deveGerarAlertaDeQuedaApenasUmaVezAoAtingirLimiteDeFalhas(){
        Monitor monitor = criarMonitorOnline("monitor teste", 2);
        ResultadoCheck resultado = criarResultadoCheckQualquer(ResultadoVerificacao.TIMEOUT);

        processadorTransacaoService.processarResultado(monitor.getId(), resultado);
        processadorTransacaoService.processarResultado(monitor.getId(), resultado);
        processadorTransacaoService.processarResultado(monitor.getId(), resultado);

        assertEquals(1, alertaRepository.count());
        assertEquals(3, verificacaoRepository.count());
    }

    //@Test

    private Monitor criarMonitorOnline(String nome, int limiteFalhas){
        Monitor monitor = new Monitor();

        monitor.setNome(nome);
        monitor.setUrl("https://example.com");
        monitor.setIntervaloSegundos(10);
        monitor.setTimeoutSegundos(5);
        monitor.setEstado(EstadoMonitor.ONLINE);
        monitor.setLimiteFalhas(limiteFalhas);

        return monitorRepository.save(monitor);
    }

    private ResultadoCheck criarResultadoCheckQualquer(ResultadoVerificacao resultado){
        return new ResultadoCheck(
                resultado,
                null,
                5000L,
                null,
                Instant.now()
        );
    }
}
