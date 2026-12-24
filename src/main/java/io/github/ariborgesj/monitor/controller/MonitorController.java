package io.github.ariborgesj.monitor.controller;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.service.MonitorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
//ETAPA 1 CONCLUIDA!!!
@RestController
@RequestMapping("/monitores")
public class MonitorController{
    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService){
        this.monitorService = monitorService;
    }

    @PostMapping
    public ResponseEntity<MonitorResponse> criar(@RequestBody CriarMonitorRequest request){
        MonitorResponse response = monitorService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<MonitorResponse> listarTodos(){
        return monitorService.listarTodos();
    }

    @GetMapping("/{id}")
    public MonitorResponse buscarPorId(@PathVariable Long id){
        return monitorService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public MonitorResponse atualizar(@PathVariable Long id, @RequestBody AtualizarMonitorRequest request){
        return monitorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id){
        monitorService.deletar(id);
        ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
