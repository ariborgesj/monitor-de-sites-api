package io.github.ariborgesj.monitor.dto;

public record CriarMonitorRequest(
        String nome,
        String url,
        Integer intervaloSegundos,
        Integer timeoutSegundos,
        Integer limiteFalhas,
        Boolean ativo){}
