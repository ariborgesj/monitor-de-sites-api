package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.*;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import io.github.ariborgesj.monitor.repository.MonitorRepository;
import io.github.ariborgesj.monitor.repository.VerificacaoRepository;
import io.github.ariborgesj.monitor.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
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
        Monitor monitor = criarMonitorOnline();
        //resultado qualquer
        ResultadoCheck resultado = criarResultadoCheckQualquer(ResultadoVerificacao.TIMEOUT);

        processadorTransacaoService.processarResultado(monitor.getId(), resultado);
        processadorTransacaoService.processarResultado(monitor.getId(), resultado);
        processadorTransacaoService.processarResultado(monitor.getId(), resultado);

        assertEquals(1, alertaRepository.count());
        assertEquals(3, verificacaoRepository.count());
    }

    @Test
    void deveGerarAlertaDeRecuperacaoQuandoMonitorOfflineVoltarAoAr(){
        Monitor monitor = criarMonitorOffline();
        ResultadoCheck resultado = criarResultadoCheckQualquer(ResultadoVerificacao.SUCESSO);

        processadorTransacaoService.processarResultado(monitor.getId(), resultado);

        List<Alerta> alertas = alertaRepository.findAll();
        Monitor atualizado = monitorRepository.findById(monitor.getId()).orElseThrow();

        assertEquals(1, alertas.size());
        assertEquals(TipoAlerta.RECUPERACAO, alertas.getFirst().getTipo());
        assertEquals(EstadoMonitor.ONLINE, atualizado.getEstado());
    }

    private Monitor criarMonitorOnline(){
        Monitor monitor = new Monitor();

        monitor.setNome("Monitor Teste");
        monitor.setUrl("https://example.com");
        monitor.setIntervaloSegundos(10);
        monitor.setTimeoutSegundos(5);
        monitor.setEstado(EstadoMonitor.ONLINE);
        monitor.setLimiteFalhas(2);

        return monitorRepository.save(monitor);
    }

    private Monitor criarMonitorOffline(){
        Monitor monitor = new Monitor();

        monitor.setNome("Monitor Teste");
        monitor.setUrl("https://example.com");
        monitor.setIntervaloSegundos(10);
        monitor.setTimeoutSegundos(5);
        monitor.setEstado(EstadoMonitor.OFFLINE);
        monitor.setLimiteFalhas(3);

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
