package io.github.ariborgesj.monitor.dto;

import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import java.time.Instant;

public record VerificacaoResponse(
        Long id,
        ResultadoVerificacao resultado,
        Integer statusHttp,
        long latenciaMs,
        String erro,
        Instant verificadoEm
){}
