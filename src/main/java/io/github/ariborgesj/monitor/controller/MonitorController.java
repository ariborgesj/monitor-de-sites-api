package io.github.ariborgesj.monitor.controller;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.dto.VerificacaoResponse;
import io.github.ariborgesj.monitor.service.MonitorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Validated
@RequestMapping("/monitores")
public class MonitorController{
    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService){
        this.monitorService = monitorService;
    }

    @PostMapping
    public ResponseEntity<MonitorResponse> criar(@Valid @RequestBody CriarMonitorRequest request){
        MonitorResponse response = monitorService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<MonitorResponse> listarTodos(){
        return monitorService.listarTodos();
    }

    @GetMapping("/{id}/verificacoes")
    public List<VerificacaoResponse> listarVerificados(
            @PathVariable Long id,
            @RequestParam(defaultValue = "20")@Min(1) @Max(100) int limite){
        return monitorService.listarVerificados(id, limite);
    }

    @GetMapping("/{id}")
    public MonitorResponse buscarPorId(@PathVariable Long id){
        return monitorService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public MonitorResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarMonitorRequest request){
        return monitorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        monitorService.deletar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
