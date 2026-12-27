package io.github.ariborgesj.monitor.dto;

import io.github.ariborgesj.monitor.model.StatusEnvio;
import io.github.ariborgesj.monitor.model.TipoAlerta;
import java.time.Instant;

public record AlertaResponse(
        Long id,
        Long monitorId,
        String nomeMonitor,
        String url,
        TipoAlerta tipo,
        Instant criadoEm,
        StatusEnvio statusEnvio
){}
