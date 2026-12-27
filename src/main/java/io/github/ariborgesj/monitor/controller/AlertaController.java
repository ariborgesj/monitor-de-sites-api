package io.github.ariborgesj.monitor.controller;

import io.github.ariborgesj.monitor.repository.AlertaRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alertas")
public class AlertaController{
    private final AlertaRepository alertaRepository;

    public AlertaController(AlertaRepository alertaRepository){
        this.alertaRepository = alertaRepository;
    }
}
