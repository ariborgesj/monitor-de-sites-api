package io.github.ariborgesj.monitor.config;

import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.model.StatusEnvio;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecuperacaoAlertas implements ApplicationRunner{
    private final AlertaRepository alertaRepository;

    public RecuperacaoAlertas(AlertaRepository alertaRepository){
        this.alertaRepository = alertaRepository;
    }

    public void run(ApplicationArguments args){
        List<Alerta> pendentes = alertaRepository.findByStatusEnvio(StatusEnvio.PENDENTE);

        pendentes.forEach(a -> a.setStatusEnvio(StatusEnvio.FALHOU));

        alertaRepository.saveAll(pendentes);
    }
}
