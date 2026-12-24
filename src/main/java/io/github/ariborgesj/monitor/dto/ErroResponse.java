package io.github.ariborgesj.monitor.dto;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        List<CampoErro> campos
){}
