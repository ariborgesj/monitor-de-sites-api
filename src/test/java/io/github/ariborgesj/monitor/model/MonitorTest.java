package io.github.ariborgesj.monitor.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MonitorTest{
    private Monitor monitor;

    @BeforeEach
    void setUp(){
        monitor = new Monitor();
    }

    @Test
    void deveMudarParaOnlineEZerarFalhaAoRegistrarSucesso(){
        monitor.setEstado(EstadoMonitor.DESCONHECIDO);
        monitor.setFalhasConsecutivas(3);

        monitor.registrarSucesso();

        assertEquals(EstadoMonitor.ONLINE, monitor.getEstado());
        assertEquals(0, monitor.getFalhasConsecutivas());
    }

    @Test
    void deveIncrementarFalhasEManterOnlineQuandoAbaixoDoLimite(){
        monitor.setEstado(EstadoMonitor.ONLINE);
        monitor.setFalhasConsecutivas(0);
        monitor.setLimiteFalhas(3);

        monitor.registrarFalha();
        monitor.registrarFalha();

        assertEquals(EstadoMonitor.ONLINE, monitor.getEstado());
        assertEquals(2, monitor.getFalhasConsecutivas());
    }

    @Test
    void deveFicarOfflineApos3Falhas(){

    }

   // @Test
}
