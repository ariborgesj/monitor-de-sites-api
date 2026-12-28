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
    void deveMudarParaOnlineEZerarFalhaAoRegistrarSucessoQuandoDesconhecido(){
        monitor.setEstado(EstadoMonitor.DESCONHECIDO);
        monitor.setFalhasConsecutivas(3);

        monitor.registrarSucesso();

        assertEquals(EstadoMonitor.ONLINE, monitor.getEstado());
        assertEquals(0, monitor.getFalhasConsecutivas());
    }

    @Test
    void deveMudarParaOnlineEZerarFalhaAoRegistrarSucessoQuandoOffline(){
        monitor.setEstado(EstadoMonitor.OFFLINE);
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
    void deveMudarParaOfflineAoAtingirLimiteDeFalhas(){
        monitor.setEstado(EstadoMonitor.ONLINE);
        monitor.setFalhasConsecutivas(0);
        monitor.setLimiteFalhas(3);

        monitor.registrarFalha();
        monitor.registrarFalha();
        monitor.registrarFalha();

        assertEquals(EstadoMonitor.OFFLINE, monitor.getEstado());
        assertEquals(3, monitor.getFalhasConsecutivas());
    }
}
