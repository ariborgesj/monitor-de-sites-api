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
    public void run(ApplicationArguments args){

    }

    private List<Alerta> findByStatusEnvio(StatusEnvio status){
        AlertaRepository alertaRepository.;
    }
}
