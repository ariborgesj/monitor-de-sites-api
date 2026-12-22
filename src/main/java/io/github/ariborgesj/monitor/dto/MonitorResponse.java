package io.github.ariborgesj.monitor.dto;

import io.github.ariborgesj.monitor.model.EstadoMonitor;

import java.time.Instant;

public record MonitorResponse(
        Long id,
        String nome,
        String url,
        Integer intervaloSegundos,
        Integer timeoutSegundos,
        Integer limiteFalhas,
        Boolean ativo,
        EstadoMonitor estado,
        Integer falhasConsecutivas,
        Instant criadoEm,
        Instant ultimaVerificacaoEm){}
