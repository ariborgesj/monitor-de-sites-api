package io.github.ariborgesj.monitor.dto;

import jakarta.validation.constraints.*;

public record CriarMonitorRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 2048) @Pattern(regexp = "^https?://\\S+$", message = "URL inválida") String url,
        @Min(30) @Max(3600) Integer intervaloSegundos,
        @Min(1) @Max(30) Integer timeoutSegundos,
        @Min(1) @Max(10) Integer limiteFalhas,
        Boolean ativo){}
