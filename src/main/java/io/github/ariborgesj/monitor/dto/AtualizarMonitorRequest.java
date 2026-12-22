package io.github.ariborgesj.monitor.dto;

public record AtualizarMonitorRequest(
        String nome,
        String url,
        Integer intervaloSegundos,
        Integer timeoutSegundos,
        Integer limiteFalhas,
        Boolean ativo){}
