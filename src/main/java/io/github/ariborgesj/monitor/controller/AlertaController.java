package io.github.ariborgesj.monitor.controller;

import io.github.ariborgesj.monitor.dto.AlertaResponse;
import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/alertas")
public class AlertaController{
    private final AlertaRepository alertaRepository;

    public AlertaController(AlertaRepository alertaRepository){
        this.alertaRepository = alertaRepository;
    }

    @GetMapping
    public List<AlertaResponse> listarAlertas(@RequestParam(defaultValue = "50") int limite){
        return alertaRepository.findAllByOrderByCriadoEmDesc(PageRequest.of(0, limite)).stream()
                .map(this::alertaToResponse)
                .toList();
    }

    private AlertaResponse alertaToResponse(Alerta alerta){
        return new AlertaResponse(
                alerta.getId(),
                alerta.getMonitorId(),
                alerta.getNomeMonitor(),
                alerta.getUrl(),
                alerta.getTipo(),
                alerta.getCriadoEm(),
                alerta.getStatusEnvio()
        );
    }
}
