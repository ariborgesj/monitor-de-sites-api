package io.github.ariborgesj.monitor.controller;

import io.github.ariborgesj.monitor.dto.AtualizarMonitorRequest;
import io.github.ariborgesj.monitor.dto.CriarMonitorRequest;
import io.github.ariborgesj.monitor.dto.MonitorResponse;
import io.github.ariborgesj.monitor.service.MonitorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monitores")
public class MonitorController{
    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService){
        this.monitorService = monitorService;
    }

    @PostMapping
    public ResponseEntity<MonitorResponse> criar(@RequestBody CriarMonitorRequest request){

    }

    @GetMapping
    public List<MonitorResponse> listarTodos(){

    }

    @GetMapping("/{id}")
    public MonitorResponse buscarPorId(@PathVariable Long id){

    }

    @PutMapping("/{id}")
    public MonitorResponse atualizar(@PathVariable Long id, @RequestBody AtualizarMonitorRequest request){

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MonitorResponse> deletar(@PathVariable Long id){

    }
}
