package io.github.ariborgesj.monitor.config;

import io.github.ariborgesj.monitor.model.Alerta;
import io.github.ariborgesj.monitor.model.StatusEnvio;
import io.github.ariborgesj.monitor.repository.AlertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class RecuperacaoAlertas implements ApplicationRunner{
    private final AlertaRepository alertaRepository;
    private static final Logger log = LoggerFactory.getLogger(RecuperacaoAlertas.class);

    public RecuperacaoAlertas(AlertaRepository alertaRepository){
        this.alertaRepository = alertaRepository;
    }

    public void run(ApplicationArguments args){
        List<Alerta> pendentes = alertaRepository.findByStatusEnvio(StatusEnvio.PENDENTE);

        pendentes.forEach(a -> a.setStatusEnvio(StatusEnvio.FALHOU));

        alertaRepository.saveAll(pendentes);

        if(!pendentes.isEmpty()){
            log.info("{} Alertas estavam 'PENDENTE' e foram marcados com 'FALHOU'", pendentes.size());
        }
    }
}
