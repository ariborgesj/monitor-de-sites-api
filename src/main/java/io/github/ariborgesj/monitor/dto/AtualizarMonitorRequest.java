package io.github.ariborgesj.monitor.dto;

import jakarta.validation.constraints.*;

public record AtualizarMonitorRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 2048) @Pattern(regexp = "^https?://\\S+$", message = "URL inválida") String url,
        @NotNull @Min(30) @Max(3600) Integer intervaloSegundos,
        @NotNull @Min(1) @Max(30) Integer timeoutSegundos,
        @NotNull @Min(1) @Max(10) Integer limiteFalhas,
        @NotNull Boolean ativo){}
