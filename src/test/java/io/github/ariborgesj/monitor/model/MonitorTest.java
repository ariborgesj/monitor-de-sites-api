package io.github.ariborgesj.monitor.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MonitorTest{
    @Test
    void deveMudarEstadoEZerarFalhas(){
        Monitor monitor = new Monitor();

        monitor.setEstado(EstadoMonitor.DESCONHECIDO);
        monitor.setFalhasConsecutivas(3);

        monitor.registrarSucesso();

        assertEquals(EstadoMonitor.ONLINE, monitor.getEstado());
        assertEquals(0, monitor.getFalhasConsecutivas());
    }

    //@Test


    //@Test


   // @Test
}
